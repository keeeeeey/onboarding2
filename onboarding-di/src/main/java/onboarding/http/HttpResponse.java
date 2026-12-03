package onboarding.http;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 클라이언트에게 보낼 응답 하나.
 *
 * writeTo()가 아래 모양의 바이트를 만들어 보낸다 (각 줄 끝은 \r\n):
 *
 *   HTTP/1.1 200 OK                     ← 상태 라인
 *   Content-Type: text/html             ← 헤더
 *   Content-Length: 238
 *                                       ← 빈 줄 = 헤더 끝
 *   <!DOCTYPE html>...                  ← 바디
 */
public class HttpResponse {

    private final HttpStatus status;                                 // 상태 코드
    private final Map<String, String> headers = new LinkedHashMap<>(); // 응답 헤더
    private final byte[] body;                                       // 응답 바디

    public HttpResponse(HttpStatus status, byte[] body) {
        this.status = status;
        this.body = body;
    }

    // 일반 텍스트 응답을 만드는 정적 팩토리 메서드
    // new 대신 이름 있는 메서드를 쓰면 어떤 응답인지 읽기 쉬워진다
    public static HttpResponse text(HttpStatus status, String text) {
        // 문자열을 UTF-8 바이트로 바꾸고, 브라우저가 한글을 제대로 보이도록 charset을 알려준다
        return new HttpResponse(status, text.getBytes(StandardCharsets.UTF_8))
                .header("Content-Type", "text/plain; charset=utf-8");
    }

    // 다른 주소로 이동시키는 응답. 브라우저는 302와 Location 헤더를 보고 그 주소로 다시 요청한다
    public static HttpResponse redirect(String location) {
        return new HttpResponse(HttpStatus.FOUND, new byte[0]).header("Location", location);
    }

    // 헤더를 추가하고 자기 자신을 돌려준다.
    // 그래서 response.header(...).header(...)처럼 이어서 호출할 수 있다 (메서드 체이닝)
    public HttpResponse header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    // TODO: Set-Cookie 헤더를 편하게 추가하는 메서드 (세션 구현 시)

    // 응답을 HTTP 형식의 바이트로 만들어 OutputStream(소켓)에 쓴다
    public void writeTo(OutputStream out) throws IOException {
        // 문자열을 여러 번 이어 붙일 때는 StringBuilder가 효율적이다
        StringBuilder head = new StringBuilder();

        // 상태 라인. 예: "HTTP/1.1 404 Not Found"
        head.append("HTTP/1.1 ").append(status.code()).append(' ').append(status.reason()).append("\r\n");

        // 등록된 헤더를 "이름: 값" 형식으로 한 줄씩 쓴다
        headers.forEach((name, value) -> head.append(name).append(": ").append(value).append("\r\n"));

        // 바디의 바이트 수. 클라이언트는 이 값을 보고 바디를 어디까지 읽을지 안다
        head.append("Content-Length: ").append(body.length).append("\r\n");

        // 응답을 보낸 뒤 연결을 닫겠다고 알린다 (keep-alive를 아직 지원하지 않으므로)
        head.append("Connection: close\r\n");

        // 빈 줄: 헤더가 끝나고 바디가 시작된다는 표시
        head.append("\r\n");

        // 헤더 부분은 ASCII 문자만 쓰므로 US_ASCII로 바이트 변환
        out.write(head.toString().getBytes(StandardCharsets.US_ASCII));
        // 바디는 이미 바이트이므로 그대로 쓴다
        out.write(body);
        // 버퍼에 남은 데이터를 실제로 내보낸다
        out.flush();
    }

    // 테스트에서 결과를 확인할 수 있도록 상태와 바디를 꺼내는 메서드
    public HttpStatus status() {
        return status;
    }

    public byte[] body() {
        return body;
    }
}
