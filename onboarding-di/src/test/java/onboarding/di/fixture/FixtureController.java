package onboarding.di.fixture;

import onboarding.mvc.annotation.Controller;

// FixtureService를 생성자로 받는 컨트롤러 빈
@Controller
public class FixtureController {

    private final FixtureService service;

    public FixtureController(FixtureService service) {
        this.service = service;
    }

    public FixtureService service() {
        return service;
    }
}
