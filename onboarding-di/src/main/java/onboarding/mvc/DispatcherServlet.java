package onboarding.mvc;

import onboarding.handler.Handler;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * 모든 요청이 가장 먼저 도착하는 곳(프론트 컨트롤러).
 * 1. 매핑에서 처리할 컨트롤러 메서드를 찾고
 * 2. 실행한 뒤
 * 3. 반환값을 HttpResponse로 바꾼다.
 *
 * Handler를 구현했으므로 단계 1의 HttpServer에 그대로 넣을 수 있다.
 * Spring의 DispatcherServlet.doDispatch()에 해당한다.
 */
public class DispatcherServlet implements Handler {

    // 요청 → 컨트롤러 메서드를 찾아주는 매핑
    private final AnnotationHandlerMapping handlerMapping;
    // 매핑에 없는 요청을 대신 처리할 핸들러 (정적 파일)
    private final Handler fallback;

    public DispatcherServlet(AnnotationHandlerMapping handlerMapping, Handler fallback) {
        this.handlerMapping = handlerMapping;
        this.fallback = fallback;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        // 1. 처리할 컨트롤러 메서드를 찾는다
        HandlerExecution execution = handlerMapping.getHandler(request);
        if (execution == null) {
            // 매핑에 없으면 정적 파일로 넘긴다 (정적 파일도 없으면 거기서 404)
            return fallback.handle(request);
        }

        // TODO: 인터셉터 (컨트롤러 실행 전에 공통으로 검사할 것이 있으면 여기서)

        // 2. 컨트롤러 메서드를 실행한다
        // TODO: 컨트롤러 예외를 상태 코드로 바꾸는 규칙 (지금은 ConnectionHandler에서 모두 500)
        Object result = execution.handle(request);

        // 3. 반환값을 응답으로 바꾼다
        return toResponse(result);
    }

    // 컨트롤러가 돌려준 값을 HttpResponse로 바꾼다
    // TODO: 반환 타입이 늘어나면 View / ViewResolver로 분리하기
    private HttpResponse toResponse(Object result) {
        // 이미 응답 객체면 그대로 쓴다
        if (result instanceof HttpResponse response) {
            return response;
        }
        // 문자열이 "redirect:"로 시작하면 그 뒤 주소로 이동시킨다. 예: "redirect:/"
        if (result instanceof String text && text.startsWith("redirect:")) {
            return HttpResponse.redirect(text.substring("redirect:".length()));
        }
        // 그 밖의 문자열은 우선 텍스트로 응답한다
        // TODO: 문자열을 뷰 이름으로 보고 템플릿(HTML)을 찾아 응답하기
        if (result instanceof String text) {
            return HttpResponse.text(HttpStatus.OK, text);
        }
        // 반환값이 없으면(void) 200에 빈 바디
        if (result == null) {
            return new HttpResponse(HttpStatus.OK, new byte[0]);
        }
        // TODO: 객체를 JSON으로 바꿔 응답하기 (@ResponseBody)
        // 지금은 toString() 결과를 텍스트로 보낸다
        return HttpResponse.text(HttpStatus.OK, String.valueOf(result));
    }
}
