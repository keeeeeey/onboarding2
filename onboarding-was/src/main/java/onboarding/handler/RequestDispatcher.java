package onboarding.handler;

import java.util.HashMap;
import java.util.Map;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;

/**
 * (메서드, 경로)로 핸들러를 찾는다. 등록되지 않은 경로는 정적 파일로 넘긴다.
 * 단계 2의 DispatcherServlet + HandlerMapping으로 발전할 클래스다.
 */
public class RequestDispatcher {

    // (메서드, 경로) → 핸들러. 예: (POST, /users) → SignUpHandler
    private final Map<RouteKey, Handler> routes = new HashMap<>();
    // 등록된 경로가 없을 때 대신 처리할 핸들러 (지금은 정적 파일 핸들러)
    private final Handler fallback;

    public RequestDispatcher(Handler fallback) {
        this.fallback = fallback;
    }

    // 메서드와 경로에 핸들러를 연결해 둔다. 서버 시작 전에 Application에서 호출한다
    public void register(HttpMethod method, String path, Handler handler) {
        routes.put(new RouteKey(method, path), handler);
    }

    // 요청에 맞는 핸들러를 찾아 실행하고 그 응답을 돌려준다
    public HttpResponse dispatch(HttpRequest request) {
        // 요청의 메서드와 경로로 키를 만들어 등록된 핸들러를 찾는다. 없으면 null
        Handler handler = routes.get(new RouteKey(request.method(), request.path()));
        // TODO: 경로는 있는데 메서드가 다르면 405 응답

        // 찾았으면 그 핸들러로, 못 찾았으면 fallback으로 처리한다
        return handler != null ? handler.handle(request) : fallback.handle(request);
    }

    // Map의 키로 쓸 (메서드, 경로) 쌍.
    // record는 equals()와 hashCode()를 값 기준으로 자동 생성하므로,
    // 같은 메서드와 경로로 새로 만든 키도 같은 키로 인식된다
    private record RouteKey(HttpMethod method, String path) {
    }
}
