package onboarding.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨테이너가 객체(빈)를 만들어 관리할 클래스라는 표시.
 *
 * @Target(TYPE): 클래스뿐 아니라 애노테이션 선언에도 붙일 수 있다.
 * 그래서 @Controller, @Service처럼 다른 애노테이션 위에 붙여 "이것도 빈이다"라고 표시할 수 있다.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {
}
