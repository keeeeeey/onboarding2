package onboarding.mvc;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import onboarding.http.HttpRequest;
import onboarding.http.MalformedRequestException;
import onboarding.mvc.annotation.RequestParam;

/**
 * "어떤 객체의 어떤 메서드를 호출할지"를 담은 실행 단위.
 * 컨트롤러 객체와 메서드를 함께 들고 있다가, 요청이 오면 인자를 준비해 메서드를 호출한다.
 *
 * Spring의 HandlerMethod에 해당한다.
 */
public class HandlerExecution {

    // 메서드를 호출할 대상 객체 (컨트롤러 인스턴스)
    private final Object controller;
    // 호출할 메서드. 리플렉션으로 얻은 Method 객체
    private final Method method;

    public HandlerExecution(Object controller, Method method) {
        this.controller = controller;
        this.method = method;
    }

    // 요청에서 인자를 꺼내 메서드를 호출하고 반환값을 그대로 돌려준다
    public Object handle(HttpRequest request) {
        // 메서드 파라미터마다 넣을 값을 준비한다
        Object[] args = resolveArguments(request);
        try {
            // 리플렉션으로 controller.method(args...)를 호출한다
            return method.invoke(controller, args);
        } catch (IllegalAccessException e) {
            // 메서드가 public이 아니라 호출할 수 없는 경우
            throw new IllegalStateException("컨트롤러 메서드를 호출할 수 없습니다: " + method, e);
        } catch (InvocationTargetException e) {
            // 컨트롤러 메서드 안에서 던진 예외는 InvocationTargetException으로 한 번 감싸여 나온다.
            // 원래 예외를 꺼내 다시 던져야 ConnectionHandler가 400/500을 올바르게 고른다
            if (e.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException(e.getCause());
        }
    }

    // 파라미터 타입과 애노테이션을 보고 각 자리에 넣을 값을 정한다
    private Object[] resolveArguments(HttpRequest request) {
        Parameter[] parameters = method.getParameters();
        Object[] args = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            args[i] = resolveArgument(parameters[i], request);
        }
        return args;
    }

    // TODO: 파라미터 종류가 늘어나면 if 분기 대신 ArgumentResolver 인터페이스 목록으로 나누기
    //       (Spring의 HandlerMethodArgumentResolver처럼, 새 종류 = 리졸버 클래스 하나 추가)
    private Object resolveArgument(Parameter parameter, HttpRequest request) {
        // 1. HttpRequest 타입이면 요청 객체 자체를 넣는다
        if (parameter.getType() == HttpRequest.class) {
            return request;
        }

        // 2. @RequestParam이 붙어 있으면 쿼리 파라미터에서 값을 꺼낸다
        RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
        if (requestParam != null) {
            // 애노테이션에 이름을 적지 않았으면 파라미터 이름을 쓴다
            String name = requestParam.value().isEmpty() ? parameter.getName() : requestParam.value();
            // 값이 없으면 null을 넣는다
            // TODO: 폼 바디(application/x-www-form-urlencoded)에서도 값 찾기
            // TODO: String이 아닌 타입(int, long 등)으로 변환하고, 변환 실패 시 400
            return request.queryParam(name).orElse(null);
        }

        // TODO: @PathVariable (/items/{id}의 id 값)
        // 어떻게 채울지 모르는 파라미터는 개발자 실수이므로 바로 알 수 있게 예외를 던진다
        throw new MalformedRequestException("지원하지 않는 파라미터: " + parameter);
    }

    public Method method() {
        return method;
    }
}
