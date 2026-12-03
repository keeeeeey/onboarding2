package onboarding.mvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import onboarding.di.annotation.Component;

/**
 * 이 클래스가 요청을 처리하는 컨트롤러라는 표시.
 * AnnotationHandlerMapping이 이 애노테이션이 붙은 객체의 메서드를 살펴 매핑을 만든다.
 *
 * @Retention(RUNTIME): 실행 중에도 애노테이션 정보가 남아 있어야 리플렉션으로 읽을 수 있다
 *                      (기본값 CLASS는 컴파일 후 실행 시점에는 읽을 수 없다)
 * @Target(TYPE): 클래스·인터페이스에만 붙일 수 있다
 * @Component: 단계 3에서 추가. @Controller가 붙은 클래스도 DI 컨테이너가 빈으로 만든다
 *             (애노테이션에 붙은 애노테이션 = 메타 애노테이션)
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Component
public @interface Controller {
}
