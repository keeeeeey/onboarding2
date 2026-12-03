package onboarding.handler;

import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;

/**
 * 요청 하나를 받아 응답 하나를 돌려주는 처리 단위.
 * 단계 2에서는 DispatcherServlet이 이 인터페이스를 구현해 서버에 들어간다.
 * 정적 파일 핸들러처럼 애노테이션이 없는 처리기도 계속 이 인터페이스를 쓴다.
 *
 * @FunctionalInterface: 추상 메서드가 하나뿐인 인터페이스라는 표시.
 * 그래서 클래스를 따로 만들지 않고 람다로 구현할 수 있다.
 * 예: Handler hello = request -> HttpResponse.text(HttpStatus.OK, "hello");
 */
@FunctionalInterface
public interface Handler {
    // 구현하는 클래스가 반드시 채워야 하는 메서드
    HttpResponse handle(HttpRequest request);
}
