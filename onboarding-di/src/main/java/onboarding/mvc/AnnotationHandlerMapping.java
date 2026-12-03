package onboarding.mvc;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;

/**
 * 컨트롤러 객체들의 @RequestMapping 메서드를 읽어 (메서드, 경로) → HandlerExecution 표를 만든다.
 * 표는 서버 시작 시 한 번만 만들고, 요청이 올 때는 표에서 찾기만 한다.
 *
 * 단계 1의 RequestDispatcher.register()를 손으로 호출하던 것을
 * 애노테이션을 읽어 자동으로 하는 것으로 바꾼 클래스다.
 * Spring의 RequestMappingHandlerMapping에 해당한다.
 */
public class AnnotationHandlerMapping {

    // (메서드, 경로) → 실행할 컨트롤러 메서드
    private final Map<RouteKey, HandlerExecution> executions = new HashMap<>();

    // 컨트롤러 객체 목록을 받아 매핑 표를 만든다
    // TODO: 객체를 밖에서 받지 않고 패키지를 스캔해 @Controller 클래스를 찾아 직접 만들기 (선택)
    public AnnotationHandlerMapping(List<Object> controllers) {
        for (Object controller : controllers) {
            register(controller);
        }
    }

    // 컨트롤러 하나의 메서드들을 살펴 매핑을 등록한다
    private void register(Object controller) {
        Class<?> type = controller.getClass();
        // @Controller가 없는 객체가 들어오면 등록 실수이므로 바로 알린다
        if (!type.isAnnotationPresent(Controller.class)) {
            throw new IllegalArgumentException("@Controller가 없는 클래스입니다: " + type.getName());
        }

        // getDeclaredMethods(): 이 클래스에 선언된 모든 메서드 (상속받은 것은 제외)
        for (Method method : type.getDeclaredMethods()) {
            RequestMapping mapping = method.getAnnotation(RequestMapping.class);
            if (mapping == null) {
                continue;  // @RequestMapping이 없는 메서드는 건너뛴다
            }
            RouteKey key = new RouteKey(mapping.method(), mapping.value());
            // 같은 (메서드, 경로)가 두 번 등록되면 어느 것을 실행할지 모르므로 시작할 때 실패시킨다
            if (executions.containsKey(key)) {
                throw new IllegalStateException("중복 매핑: " + key);
            }
            executions.put(key, new HandlerExecution(controller, method));
        }
    }

    // 요청에 맞는 HandlerExecution을 찾는다. 없으면 null
    public HandlerExecution getHandler(HttpRequest request) {
        // TODO: 경로 변수 지원 (/items/{id}). 이때는 Map 조회 대신 패턴 비교가 필요하다
        // TODO: 경로는 있는데 메서드가 다르면 405를 알릴 방법 정하기
        return executions.get(new RouteKey(request.method(), request.path()));
    }

    // Map의 키로 쓸 (메서드, 경로) 쌍. record라서 값이 같으면 같은 키로 인식된다
    private record RouteKey(HttpMethod method, String path) {
    }
}
