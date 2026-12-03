package onboarding.server;

import java.io.IOException;                       // 입출력 중 발생하는 예외
import java.net.ServerSocket;                     // 포트를 열고 연결을 기다리는 소켓
import java.net.Socket;                           // 클라이언트 한 명과의 연결
import java.util.concurrent.ExecutorService;      // 작업을 스레드에 나눠 실행해주는 도구
import java.util.concurrent.Executors;            // ExecutorService를 만드는 팩토리
import java.util.logging.Logger;                  // JDK 기본 로거
import onboarding.handler.Handler;

/**
 * 포트를 열고 연결을 받아 스레드에 넘기는 역할만 한다.
 * HTTP를 해석하는 일은 ConnectionHandler 이하에서 담당한다.
 */
public class HttpServer {

    // 로그를 남길 로거. 클래스 이름을 붙여두면 어디서 찍힌 로그인지 알 수 있다
    private static final Logger log = Logger.getLogger(HttpServer.class.getName());

    // 서버가 열 포트 번호. final이므로 생성자에서 한 번 정하면 바뀌지 않는다
    private final int port;
    // 파싱된 요청을 처리할 핸들러. 단계 2에서는 DispatcherServlet이 들어온다
    // (단계 1의 RequestDispatcher 대신 Handler 인터페이스로 받아서, 서버 코드는 무엇이 들어오는지 모른다)
    private final Handler handler;

    // 연결마다 새 가상 스레드를 하나씩 만들어 실행하는 실행기 (Java 21 기능)
    // 가상 스레드는 OS 스레드보다 훨씬 가벼워서 연결이 많아도 부담이 적다
    // TODO: 고정 크기 스레드풀과 가상 스레드를 비교해보고 선택 이유를 README에 남기기
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    // 생성자: 객체를 만들 때 필요한 값을 받아 필드에 저장한다
    public HttpServer(int port, Handler handler) {
        this.port = port;               // this.port는 필드, port는 매개변수
        this.handler = handler;
    }

    // 서버를 시작한다. 연결을 받는 무한 반복이라 서버가 꺼질 때까지 반환되지 않는다
    public void start() throws IOException {
        // try-with-resources: 괄호 안에서 연 자원은 블록이 끝나면 자동으로 close() 된다
        // new ServerSocket(port): 운영체제에 이 포트로 오는 연결을 받겠다고 등록한다
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log.info("서버 시작: http://localhost:" + port);

            // 서버 소켓이 닫히기 전까지 계속 연결을 받는다
            while (!serverSocket.isClosed()) {
                // accept(): 클라이언트가 접속할 때까지 여기서 멈춰 기다린다(블로킹).
                // 접속하면 그 클라이언트와 통신할 Socket을 돌려준다
                Socket socket = serverSocket.accept();

                // 연결 처리를 다른 스레드에 맡긴다.
                // 이렇게 해야 메인 스레드는 바로 다음 accept()로 돌아가 다른 연결을 받을 수 있다
                executor.submit(new ConnectionHandler(socket, handler));
            }
        } finally {
            // 예외로 빠져나가더라도 실행기를 종료해 스레드를 정리한다
            executor.shutdown();
        }
    }
}
