package onboarding.di.fixture;

import onboarding.di.annotation.Service;

// FixtureRepository를 생성자로 받는 빈
@Service
public class FixtureService {

    private final FixtureRepository repository;

    public FixtureService(FixtureRepository repository) {
        this.repository = repository;
    }

    public FixtureRepository repository() {
        return repository;
    }
}
