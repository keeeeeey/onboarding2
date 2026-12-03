package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 쿼리 파라미터 값을 메서드 파라미터에 넣어달라는 표시.
 * 예: public HttpResponse hello(@RequestParam String name)
 *     → GET /hello?name=kim 요청이면 name에 "kim"이 들어온다
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)  // 메서드 파라미터에만 붙일 수 있다
public @interface RequestParam {

    // 파라미터 이름. 비워두면 메서드 파라미터 이름을 그대로 쓴다
    // (빌드 설정의 -parameters 옵션이 있어야 파라미터 이름을 읽을 수 있다)
    String value() default "";

    // TODO: required 속성 (값이 없을 때 400으로 응답할지 null을 넣을지)
}
