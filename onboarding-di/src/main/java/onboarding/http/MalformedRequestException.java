package onboarding.http;

/**
 * 형식이 잘못된 요청을 뜻하는 예외. ConnectionHandler에서 400 응답으로 바뀐다.
 *
 * RuntimeException을 상속하면 언체크 예외가 되어
 * 메서드마다 throws를 적지 않아도 된다.
 */
public class MalformedRequestException extends RuntimeException {
    // 예외 메시지를 받아 부모 클래스(RuntimeException)에 넘긴다.
    // 나중에 e.getMessage()로 이 메시지를 꺼낼 수 있다
    public MalformedRequestException(String message) {
        super(message);
    }
}
