package onboarding.http;

/**
 * HTTP 메서드 목록.
 * enum은 정해진 값만 가질 수 있는 타입이라 오타나 잘못된 값이 들어오는 것을 막아준다.
 */
public enum HttpMethod {
    // 각 값은 HttpMethod 타입의 상수 객체다
    GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS;

    // 요청 라인에서 읽은 문자열(예: "GET")을 enum 값으로 바꾼다
    public static HttpMethod from(String value) {
        try {
            // valueOf: 이름이 정확히 같은 enum 상수를 찾아준다 (대소문자 구분)
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            // 목록에 없는 메서드면 valueOf가 예외를 던진다.
            // 이를 "잘못된 요청" 예외로 바꿔 400 응답이 나가도록 한다
            throw new MalformedRequestException("지원하지 않는 메서드: " + value);
        }
    }
}
