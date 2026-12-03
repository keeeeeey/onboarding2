package onboarding.di;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import onboarding.di.fixture.FixtureController;
import onboarding.di.fixture.FixtureRepository;
import onboarding.di.fixture.FixtureService;
import onboarding.di.fixture.NotABean;
import onboarding.mvc.annotation.Controller;
import org.junit.jupiter.api.Test;

/**
 * ApplicationContext 테스트.
 * 테스트 전용 패키지(fixture)를 스캔해 빈이 만들어지고 연결되는지 확인한다.
 */
class ApplicationContextTest {

    private final ApplicationContext context = new ApplicationContext("onboarding.di.fixture");

    @Test
    void 생성자_주입으로_빈을_연결한다() {
        FixtureController controller = context.getBean(FixtureController.class);

        // 컨트롤러 → 서비스 → 저장소가 컨테이너의 같은 객체로 연결되어 있어야 한다
        assertThat(controller.service()).isSameAs(context.getBean(FixtureService.class));
        assertThat(controller.service().repository()).isSameAs(context.getBean(FixtureRepository.class));
    }

    @Test
    void 같은_타입은_항상_같은_객체를_준다() {
        assertThat(context.getBean(FixtureService.class)).isSameAs(context.getBean(FixtureService.class));
    }

    @Test
    void Controller_애노테이션이_붙은_빈을_꺼낼_수_있다() {
        assertThat(context.getBeansWithAnnotation(Controller.class))
                .containsExactly(context.getBean(FixtureController.class));
    }

    @Test
    void 애노테이션이_없는_클래스는_빈이_아니다() {
        assertThatThrownBy(() -> context.getBean(NotABean.class))
                .isInstanceOf(IllegalStateException.class);
    }
}
