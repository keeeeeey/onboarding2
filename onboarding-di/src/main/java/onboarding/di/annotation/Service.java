package onboarding.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 업무 로직을 담은 클래스라는 표시. 동작은 @Component와 같고 역할만 드러낸다.
 * @Component가 붙어 있으므로 컨테이너가 빈으로 만든다.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Component
public @interface Service {
}
