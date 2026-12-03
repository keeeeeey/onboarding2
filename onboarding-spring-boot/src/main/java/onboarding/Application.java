// 이 파일이 속한 패키지. 폴더 경로(src/main/java/onboarding)와 일치해야 한다
package onboarding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 프로그램의 시작점.
 *
 * 단계 1~3의 Application.main에서 손으로 하던 일을 Spring Boot가 대신한다.
 *  - 단계 3의 new ApplicationContext("onboarding.app")  → 이 클래스의 패키지(onboarding) 아래를 자동 스캔
 *  - 단계 2의 new AnnotationHandlerMapping(controllers) → @Controller 빈을 찾아 자동 매핑
 *  - 단계 1의 new HttpServer(port, ...).start()        → 내장 Tomcat이 server.port로 실행
 *
 * @SpringBootApplication은 세 애노테이션을 합친 것이다.
 *  - @SpringBootConfiguration: 이 클래스도 설정 빈이다
 *  - @ComponentScan: 이 패키지 아래 @Component 계열 클래스를 빈으로 만든다
 *  - @EnableAutoConfiguration: 클래스패스를 보고 필요한 빈(Tomcat, DispatcherServlet 등)을 자동으로 만든다
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        // 컨테이너 생성 → 빈 생성·주입 → 내장 Tomcat 시작까지 한 번에 한다
        SpringApplication.run(Application.class, args);
    }
}
