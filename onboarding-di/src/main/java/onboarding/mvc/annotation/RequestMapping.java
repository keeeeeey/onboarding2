package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import onboarding.http.HttpMethod;

/**
 * 컨트롤러 메서드가 처리할 (메서드, 경로)를 지정한다.
 * 예: @RequestMapping(value = "/hello", method = HttpMethod.GET)
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)  // 메서드에만 붙일 수 있다
public @interface RequestMapping {

    // 처리할 경로. 애노테이션 속성 이름이 value 하나뿐이면 @RequestMapping("/hello")처럼 이름을 생략할 수 있다
    String value();

    // 처리할 HTTP 메서드. default를 주면 생략했을 때 이 값이 쓰인다
    HttpMethod method() default HttpMethod.GET;

    // TODO: 클래스에도 붙여 공통 경로 앞부분을 지정하기 (예: 클래스 @RequestMapping("/items"))
}
