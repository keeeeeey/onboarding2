// 이 파일이 속한 패키지. 폴더 경로(src/main/java/onboarding)와 일치해야 한다
package onboarding;

import java.util.List;
import onboarding.di.ApplicationContext;
import onboarding.handler.StaticResourceHandler;
import onboarding.mvc.AnnotationHandlerMapping;
import onboarding.mvc.DispatcherServlet;
import onboarding.mvc.annotation.Controller;
import onboarding.server.HttpServer;

/**
 * 프로그램의 시작점.
 * DI 컨테이너가 과제 코드를 만들어 연결하고, 컨트롤러 빈을 MVC에 넘겨 서버를 실행한다.
 */
public class Application {

    // 실행 인자로 포트를 주지 않았을 때 사용할 기본 포트 번호
    private static final int DEFAULT_PORT = 8080;
    // 빈을 찾을 패키지. 과제 코드는 이 패키지 아래에 둔다
    private static final String BASE_PACKAGE = "onboarding.app";

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        // 1. 과제 패키지를 스캔해 빈을 모두 만들고 생성자 주입으로 연결한다
        //    (단계 2에서 Application이 new로 컨트롤러를 만들던 일을 컨테이너가 대신한다)
        ApplicationContext context = new ApplicationContext(BASE_PACKAGE);

        // 2. 컨테이너가 만든 컨트롤러 빈을 꺼내 MVC 매핑에 넘긴다
        List<Object> controllers = context.getBeansWithAnnotation(Controller.class);
        AnnotationHandlerMapping handlerMapping = new AnnotationHandlerMapping(controllers);

        // TODO: 프레임워크 객체(DispatcherServlet 등)도 빈으로 만들지 정하기

        DispatcherServlet dispatcherServlet =
                new DispatcherServlet(handlerMapping, new StaticResourceHandler("static"));

        // 단계 1의 서버를 그대로 쓴다
        new HttpServer(port, dispatcherServlet).start();
    }
}
