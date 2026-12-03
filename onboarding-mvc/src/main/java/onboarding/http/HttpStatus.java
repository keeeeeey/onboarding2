package onboarding.http;

/**
 * 응답 상태 코드와 그 설명 문구.
 * 응답 첫 줄 "HTTP/1.1 200 OK"의 "200 OK" 부분을 만드는 데 쓴다.
 */
public enum HttpStatus {
    // 상수(코드, 설명) 형태로, 아래 생성자를 호출해 만들어진다
    OK(200, "OK"),                                        // 성공
    CREATED(201, "Created"),                              // 새 자원 생성 성공
    FOUND(302, "Found"),                                  // 다른 주소로 이동하라는 리다이렉트
    BAD_REQUEST(400, "Bad Request"),                      // 요청 형식이 잘못됨
    UNAUTHORIZED(401, "Unauthorized"),                    // 로그인이 필요함
    NOT_FOUND(404, "Not Found"),                          // 요청한 자원이 없음
    METHOD_NOT_ALLOWED(405, "Method Not Allowed"),        // 경로는 있지만 그 메서드는 허용 안 됨
    INTERNAL_SERVER_ERROR(500, "Internal Server Error");  // 서버 내부 오류

    // 각 상수가 가지는 값
    private final int code;
    private final String reason;

    // enum 생성자는 위 상수를 만들 때만 쓰이며 외부에서는 호출할 수 없다
    HttpStatus(int code, String reason) {
        this.code = code;
        this.reason = reason;
    }

    // 숫자 코드를 돌려준다 (예: 404)
    public int code() {
        return code;
    }

    // 설명 문구를 돌려준다 (예: "Not Found")
    public String reason() {
        return reason;
    }
}
