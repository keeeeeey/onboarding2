package onboarding.http;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

/**
 * 파싱이 끝난 HTTP 요청 하나.
 *
 * record는 값을 담기만 하는 불변 클래스를 짧게 쓰는 문법이다.
 * 아래 괄호 안의 필드, 생성자, 접근 메서드(method(), path() 등)가 자동으로 만들어진다.
 *
 * 예: "GET /users?name=kim HTTP/1.1" 이라면
 *     method=GET, path=/users, queryParams={name=kim}, version=HTTP/1.1
 */
public record HttpRequest(
        HttpMethod method,                  // 요청 메서드 (GET, POST 등)
        String path,                        // ? 앞의 경로 부분
        Map<String, String> queryParams,    // ? 뒤의 쿼리스트링을 이름 → 값으로 나눈 것
        String version,                     // HTTP 버전 (보통 HTTP/1.1)
        HttpHeaders headers,                // 헤더 모음
        byte[] body                         // 바디 원본 바이트 (없으면 길이 0)
) {

    // 헤더 값 조회를 짧게 쓰기 위한 편의 메서드
    public Optional<String> header(String name) {
        return headers.get(name);
    }

    // 쿼리 파라미터 하나를 조회한다. 없으면 빈 Optional
    public Optional<String> queryParam(String name) {
        return Optional.ofNullable(queryParams.get(name));
    }

    // 바디 바이트를 UTF-8 문자열로 바꿔 돌려준다
    public String bodyAsString() {
        return new String(body, StandardCharsets.UTF_8);
    }

    // TODO: application/x-www-form-urlencoded 바디를 Map으로 읽는 메서드
    // TODO: Cookie 헤더를 읽는 메서드 (세션 구현에 필요)
}
