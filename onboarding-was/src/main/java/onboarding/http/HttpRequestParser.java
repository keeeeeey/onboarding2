package onboarding.http;

import java.io.ByteArrayOutputStream;   // 바이트를 차곡차곡 모아두는 메모리 버퍼
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;             // %ED%82%A4 같은 URL 인코딩을 원래 문자로 되돌린다
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * InputStream에서 HTTP 요청 하나를 읽어 HttpRequest로 만든다.
 *
 * 들어오는 요청은 이런 모양이다 (각 줄 끝은 \r\n):
 *
 *   POST /users?debug=true HTTP/1.1     ← 요청 라인
 *   Host: localhost:8080                ← 헤더 (빈 줄이 나올 때까지)
 *   Content-Length: 13
 *                                       ← 빈 줄 = 헤더 끝
 *   userId=kim&a=1                      ← 바디 (Content-Length 바이트만큼)
 *
 * 바디 길이(Content-Length)는 글자 수가 아니라 바이트 수이므로
 * Reader(글자 단위)가 아니라 바이트 스트림에서 직접 줄을 읽는다.
 */
public class HttpRequestParser {

    // 한 줄의 최대 길이(8KB). 끝없이 긴 줄을 보내 메모리를 고갈시키는 공격을 막는다
    private static final int MAX_LINE_LENGTH = 8 * 1024;

    // 요청 하나를 읽어 HttpRequest 객체로 돌려준다
    public HttpRequest parse(InputStream in) throws IOException {
        // 1. 첫 줄(요청 라인)을 읽는다
        String requestLine = readLine(in);
        if (requestLine == null || requestLine.isBlank()) {
            // 아무것도 오지 않았거나 빈 줄이면 잘못된 요청
            throw new MalformedRequestException("요청 라인이 비어 있습니다");
        }

        // 예: GET /users?name=kim HTTP/1.1 → 공백으로 나누면 [GET, /users?name=kim, HTTP/1.1]
        String[] parts = requestLine.split(" ");
        if (parts.length != 3) {
            // 세 부분이 아니면 형식이 틀린 것
            throw new MalformedRequestException("요청 라인 형식 오류: " + requestLine);
        }
        HttpMethod method = HttpMethod.from(parts[0]);  // "GET" → HttpMethod.GET
        String target = parts[1];                       // 경로 + 쿼리스트링
        String version = parts[2];                      // "HTTP/1.1"

        // 2. target을 경로와 쿼리스트링으로 나눈다
        String path = target;                 // ?가 없으면 target 전체가 경로
        Map<String, String> queryParams = Map.of();  // 기본값은 빈 Map
        int queryStart = target.indexOf('?'); // ?의 위치. 없으면 -1
        if (queryStart >= 0) {
            path = target.substring(0, queryStart);                      // ? 앞
            queryParams = parseQuery(target.substring(queryStart + 1));  // ? 뒤
        }

        // 3. 빈 줄이 나올 때까지 헤더를 읽는다
        HttpHeaders headers = readHeaders(in);

        // 4. Content-Length 바이트만큼 바디를 읽는다 (헤더가 없으면 0바이트)
        // readNBytes: 정확히 n바이트를 읽을 때까지 기다린다
        byte[] body = in.readNBytes(headers.contentLength());
        // TODO: Transfer-Encoding: chunked 바디 처리 (선택)

        // 5. 읽은 값을 모두 담아 요청 객체를 만든다
        return new HttpRequest(method, path, queryParams, version, headers, body);
    }

    // "이름: 값" 형식의 헤더 줄을 빈 줄이 나올 때까지 읽는다
    private HttpHeaders readHeaders(InputStream in) throws IOException {
        HttpHeaders headers = new HttpHeaders();
        String line;
        // 줄을 읽어 line에 넣고, 스트림 끝(null)이나 빈 줄("")이면 반복을 멈춘다
        while ((line = readLine(in)) != null && !line.isEmpty()) {
            int colon = line.indexOf(':');  // 이름과 값을 나누는 첫 번째 콜론 위치
            if (colon <= 0) {
                // 콜론이 없거나(-1) 맨 앞에 있으면(0) 이름이 없는 것이므로 잘못된 헤더
                throw new MalformedRequestException("헤더 형식 오류: " + line);
            }
            // 콜론 앞은 이름, 뒤는 값. trim()으로 앞뒤 공백 제거
            // 값에 콜론이 또 있어도(예: Host: localhost:8080) 첫 콜론만 기준으로 나눈다
            headers.add(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
        }
        return headers;
    }

    // "name=kim&age=30" → {name=kim, age=30}
    // static이고 접근 제한자가 없으면(package-private) 같은 패키지의 테스트에서 직접 호출할 수 있다
    static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new LinkedHashMap<>();
        // &로 나누면 "name=kim", "age=30" 같은 조각이 나온다
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) {
                continue;  // "a=1&&b=2"처럼 빈 조각은 건너뛴다
            }
            int eq = pair.indexOf('=');
            // =가 있으면 앞은 이름, 뒤는 값. 없으면("flag") 이름만 있고 값은 빈 문자열
            String key = eq >= 0 ? pair.substring(0, eq) : pair;
            String value = eq >= 0 ? pair.substring(eq + 1) : "";
            // URL 인코딩된 문자를 원래대로 되돌려 저장한다 (%ED%82%A4 → 키, + → 공백)
            params.put(decode(key), decode(value));
        }
        return params;
    }

    // URL 디코딩을 UTF-8 기준으로 수행한다
    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    /** CRLF(또는 LF)로 끝나는 한 줄을 읽는다. 스트림이 끝났으면 null. */
    private String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int b;
        // read()는 1바이트를 0~255로 돌려주고, 스트림이 끝나면 -1을 돌려준다
        while ((b = in.read()) != -1) {
            if (b == '\n') {
                break;              // 줄바꿈을 만나면 한 줄 끝
            }
            if (b != '\r') {
                buffer.write(b);    // \r은 버리고 나머지 바이트만 모은다
            }
            if (buffer.size() > MAX_LINE_LENGTH) {
                throw new MalformedRequestException("한 줄이 너무 깁니다");
            }
        }
        // 한 바이트도 읽지 못하고 스트림이 끝났다면 더 읽을 줄이 없다는 뜻
        if (b == -1 && buffer.size() == 0) {
            return null;
        }
        // 모은 바이트를 UTF-8 문자열로 바꿔 돌려준다
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
