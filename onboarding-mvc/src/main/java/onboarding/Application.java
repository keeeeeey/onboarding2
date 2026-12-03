// 이 파일이 속한 패키지. 폴더 경로(src/main/java/onboarding)와 일치해야 한다
package onboarding;

import java.util.List;
import onboarding.handler.StaticResourceHandler;
import onboarding.mvc.AnnotationHandlerMapping;
import onboarding.mvc.DispatcherServlet;
import onboarding.server.HttpServer;

/**
 * 프로그램의 시작점.
 * 컨트롤러를 만들고, 매핑과 DispatcherServlet을 조립해 단계 1의 서버에 넣는다.
 */
public class Application {

    // 실행 인자로 포트를 주지 않았을 때 사용할 기본 포트 번호
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        // 요청을 처리할 컨트롤러 객체 목록
        // TODO: 과제 컨트롤러를 onboarding.app 패키지에 만들고 여기에 추가
        // 예시: List<Object> controllers = List.of(new HelloController());
        List<Object> controllers = List.of();

        // 컨트롤러들의 @RequestMapping을 읽어 (메서드, 경로) → 메서드 표를 만든다
        AnnotationHandlerMapping handlerMapping = new AnnotationHandlerMapping(controllers);

        // 매핑에 없는 요청은 정적 파일 핸들러가 처리한다
        DispatcherServlet dispatcherServlet =
                new DispatcherServlet(handlerMapping, new StaticResourceHandler("static"));

        // 단계 1의 서버를 그대로 쓰고, 요청 처리만 DispatcherServlet에 맡긴다
        new HttpServer(port, dispatcherServlet).start();
    }
}
