package onboarding;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 스프링 컨테이너가 오류 없이 뜨는지 확인한다.
 * 빈 설정이 잘못되면(주입할 빈 없음, 순환 참조 등) 이 테스트가 실패한다.
 * 단계 3에서 직접 만든 컨테이너의 시작 시 검증과 같은 역할이다.
 */
@SpringBootTest
class ApplicationTest {

    @Test
    void 컨테이너가_정상적으로_뜬다() {
        // @SpringBootTest가 컨테이너를 띄우는 것 자체가 검증이다
    }

    // TODO: 단계 1~3과 같은 시나리오 테스트
    //       @SpringBootTest(webEnvironment = RANDOM_PORT) + java.net.http.HttpClient로 실제 요청을 보내 비교
}
