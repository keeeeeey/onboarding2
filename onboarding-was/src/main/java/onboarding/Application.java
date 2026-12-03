// 이 파일이 속한 패키지. 폴더 경로(src/main/java/onboarding)와 일치해야 한다
package onboarding;

// 다른 패키지에 있는 클래스를 이 파일에서 이름만으로 쓰기 위해 가져온다
import onboarding.handler.RequestDispatcher;
import onboarding.handler.StaticResourceHandler;
import onboarding.server.HttpServer;

/**
 * 프로그램의 시작점.
 * 서버에 필요한 객체를 만들어 서로 연결한 뒤 서버를 실행한다.
 */
public class Application {

    // 실행 인자로 포트를 주지 않았을 때 사용할 기본 포트 번호
    // static final: 객체마다 따로 갖지 않고 클래스에 하나만 있는, 바뀌지 않는 상수
    private static final int DEFAULT_PORT = 8080;

    // JVM이 가장 먼저 호출하는 메서드. args에는 실행할 때 넘긴 인자가 들어온다
    // throws Exception: 여기서 처리하지 않은 예외는 그대로 밖으로 던져 프로그램을 종료한다
    public static void main(String[] args) throws Exception {
        // 인자가 있으면(예: java Application 9090) 첫 번째 인자를 숫자로 바꿔 포트로 쓰고,
        // 없으면 기본 포트를 쓴다 (조건 ? 참일 때 값 : 거짓일 때 값)
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        // 요청을 어느 핸들러에 보낼지 정하는 객체를 만든다.
        // 등록된 경로가 없으면 정적 파일 핸들러가 처리하도록 기본값으로 넘긴다.
        // "static"은 src/main/resources/static 폴더를 뜻한다
        RequestDispatcher dispatcher = new RequestDispatcher(new StaticResourceHandler("static"));

        // TODO: 회원가입, 로그인 핸들러 등록
        // 예시: POST /users 요청이 오면 SignUpHandler가 처리하도록 등록
        // dispatcher.register(HttpMethod.POST, "/users", new SignUpHandler(...));

        // 포트와 디스패처를 넘겨 서버 객체를 만들고 바로 실행한다.
        // start()는 서버가 꺼질 때까지 반환되지 않는다
        new HttpServer(port, dispatcher).start();
    }
}
