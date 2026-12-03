package onboarding.di;

import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.util.List;
import onboarding.di.annotation.Component;

/**
 * DI 컨테이너의 입구.
 * 패키지를 스캔해 빈 클래스를 고르고, BeanFactory로 모두 만든 뒤 꺼내 쓸 수 있게 한다.
 *
 * Spring의 AnnotationConfigApplicationContext에 해당한다.
 */
public class ApplicationContext {

    private final BeanFactory beanFactory;

    // basePackage 아래에서 빈 클래스를 찾아 모두 만든다
    public ApplicationContext(String basePackage) {
        List<Class<?>> beanClasses = new ClassScanner().scan(basePackage).stream()
                .filter(ApplicationContext::isBeanClass)
                .toList();
        this.beanFactory = new BeanFactory(beanClasses);
        beanFactory.preInstantiateSingletons();
    }

    // 빈으로 만들 클래스인지 판단한다
    private static boolean isBeanClass(Class<?> type) {
        // 인터페이스, 추상 클래스, 애노테이션은 객체로 만들 수 없으므로 제외
        if (type.isInterface() || type.isAnnotation() || Modifier.isAbstract(type.getModifiers())) {
            return false;
        }
        return hasComponent(type);
    }

    // @Component가 직접 붙었거나, @Component가 붙은 애노테이션(@Service, @Controller 등)이 붙었는지 확인한다
    private static boolean hasComponent(Class<?> type) {
        if (type.isAnnotationPresent(Component.class)) {
            return true;
        }
        for (Annotation annotation : type.getAnnotations()) {
            // annotationType(): 애노테이션 자체의 클래스 (예: Service.class)
            if (annotation.annotationType().isAnnotationPresent(Component.class)) {
                return true;
            }
        }
        // TODO: 두 단계 이상 겹친 메타 애노테이션도 찾기 (재귀. @Retention처럼 자기 자신에 붙은 것은 무한 반복 주의)
        return false;
    }

    // 타입으로 빈 하나를 꺼낸다
    public <T> T getBean(Class<T> type) {
        return beanFactory.getBean(type);
    }

    // 특정 애노테이션이 붙은 빈을 모두 꺼낸다. 예: @Controller 빈 목록을 MVC에 넘길 때
    public List<Object> getBeansWithAnnotation(Class<? extends Annotation> annotation) {
        return beanFactory.beans().stream()
                .filter(bean -> bean.getClass().isAnnotationPresent(annotation))
                .toList();
    }

    // TODO: 타입에 맞는 빈을 모두 꺼내는 getBeansOfType (인터셉터 같은 확장 기능을 모을 때)
}
