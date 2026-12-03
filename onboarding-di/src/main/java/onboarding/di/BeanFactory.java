package onboarding.di;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 빈 클래스 목록을 받아 객체를 만들고, 생성자에 필요한 다른 빈을 넣어준다.
 * 한 클래스의 객체는 하나만 만들어 재사용한다(싱글톤).
 *
 * Spring의 DefaultListableBeanFactory에 해당한다.
 */
public class BeanFactory {

    // 컨테이너가 관리할 클래스 목록
    private final Set<Class<?>> beanClasses;
    // 클래스 → 이미 만든 객체. 같은 클래스를 다시 요청하면 여기서 꺼내 준다
    private final Map<Class<?>, Object> singletons = new HashMap<>();

    public BeanFactory(Collection<Class<?>> beanClasses) {
        this.beanClasses = Set.copyOf(beanClasses);
    }

    // 모든 빈을 미리 만든다. 설정 오류를 요청이 올 때가 아니라 서버 시작 시점에 발견하기 위해서다
    public void preInstantiateSingletons() {
        for (Class<?> beanClass : beanClasses) {
            getBean(beanClass);
        }
    }

    // 타입에 맞는 빈을 돌려준다. 아직 없으면 만든다
    public <T> T getBean(Class<T> type) {
        // 1. 요청한 타입의 실제 클래스를 정한다
        Class<?> concreteClass = findConcreteClass(type);

        // 2. 이미 만들었으면 그 객체를 돌려준다
        Object existing = singletons.get(concreteClass);
        if (existing != null) {
            return type.cast(existing);
        }

        // TODO: 순환 참조 감지 (A → B → A면 지금은 StackOverflowError)
        //       "만드는 중"인 클래스를 기억해 두었다가 다시 만나면 경로와 함께 예외를 던진다

        // 3. 새로 만들고 저장한다
        Object bean = createBean(concreteClass);
        singletons.put(concreteClass, bean);
        return type.cast(bean);
    }

    // 요청한 타입에 해당하는 빈 클래스를 찾는다
    private Class<?> findConcreteClass(Class<?> type) {
        if (beanClasses.contains(type)) {
            return type;
        }
        // TODO: 인터페이스로 요청하면 그 인터페이스를 구현한 빈 클래스 찾기 (type.isAssignableFrom)
        //       구현체가 2개 이상이면 어느 것을 줄지 모르므로 예외
        throw new IllegalStateException("빈을 찾을 수 없습니다: " + type.getName());
    }

    // 생성자를 골라 파라미터에 필요한 빈을 먼저 만든 뒤 객체를 만든다
    private Object createBean(Class<?> beanClass) {
        Constructor<?> constructor = selectConstructor(beanClass);

        // 생성자 파라미터 타입마다 빈을 꺼낸다 (아직 없으면 getBean 안에서 재귀적으로 만들어진다)
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] args = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            args[i] = getBean(parameterTypes[i]);
        }

        try {
            return constructor.newInstance(args);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("빈 생성 실패: " + beanClass.getName(), e);
        }
    }

    // 객체를 만들 때 쓸 생성자를 고른다
    private Constructor<?> selectConstructor(Class<?> beanClass) {
        // getConstructors(): public 생성자 목록
        Constructor<?>[] constructors = beanClass.getConstructors();
        if (constructors.length == 1) {
            return constructors[0];
        }
        // TODO: 생성자가 여러 개면 @Autowired가 붙은 것을 고르기
        throw new IllegalStateException("public 생성자가 정확히 하나여야 합니다: " + beanClass.getName());
    }

    // 지금까지 만든 빈 전체
    public Collection<Object> beans() {
        return singletons.values();
    }
}
