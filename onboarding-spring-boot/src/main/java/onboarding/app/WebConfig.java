package onboarding.app;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC에 직접 만든 확장 기능을 등록하는 설정 클래스.
 * 단계 2의 Application에서 DispatcherServlet을 조립하며 넘기던 것들을 여기서 등록한다.
 *
 * @Configuration: 이 클래스도 빈이며, 설정을 담고 있다는 표시
 * WebMvcConfigurer: 필요한 메서드만 오버라이드하면 Spring MVC 기본 설정에 덧붙일 수 있다
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // TODO: 단계 2에서 인터셉터를 만들었다면 등록
    // @Override
    // public void addInterceptors(InterceptorRegistry registry) {
    //     registry.addInterceptor(new MyInterceptor()).addPathPatterns("/**");
    // }

    // TODO: 단계 2에서 ArgumentResolver를 만들었다면 등록
    // @Override
    // public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
    //     resolvers.add(new MyArgumentResolver());
    // }
}
