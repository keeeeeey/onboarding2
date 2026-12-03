package onboarding.server;

import java.io.IOException;
import java.io.InputStream;      // 소켓에서 바이트를 읽는 통로 (클라이언트 → 서버)
import java.io.OutputStream;     // 소켓에 바이트를 쓰는 통로 (서버 → 클라이언트)
import java.net.Socket;
import java.util.logging.Level;  // 로그 수준 (INFO, WARNING, SEVERE 등)
import java.util.logging.Logger;
import onboarding.handler.RequestDispatcher;
import onboarding.http.HttpRequest;
import onboarding.http.HttpRequestParser;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import onboarding.http.MalformedRequestException;

/**
 * 연결 하나를 맡아 요청 파싱 → 처리 → 응답 쓰기를 수행한다.
 * Runnable을 구현했으므로 스레드에서 run()이 실행된다.
 */
public class ConnectionHandler implements Runnable {

    private static final Logger log = Logger.getLogger(ConnectionHandler.class.getName());

    // 이 핸들러가 담당하는 클라이언트 연결
    private final Socket socket;
    // 요청을 처리할 핸들러를 찾아주는 객체
    private final RequestDispatcher dispatcher;
    // 바이트 스트림을 HttpRequest 객체로 바꿔주는 파서
    private final HttpRequestParser parser = new HttpRequestParser();

    public ConnectionHandler(Socket socket, RequestDispatcher dispatcher) {
        this.socket = socket;
        this.dispatcher = dispatcher;
    }

    // 스레드가 실행하는 메서드. Runnable 인터페이스에 정의된 메서드를 구현한다(@Override)
    @Override
    public void run() {
        // TODO: Connection: keep-alive 지원 (지금은 요청 하나 처리 후 연결을 닫는다)

        // socket, in, out 세 자원을 열고, 블록이 끝나면 역순으로 자동으로 닫는다.
        // socket을 닫아야 클라이언트가 응답이 끝났다는 것을 알 수 있다
        try (socket;
             InputStream in = socket.getInputStream();
             OutputStream out = socket.getOutputStream()) {
            // 요청을 읽고 처리해서 응답 객체를 만든다
            HttpResponse response = handle(in);
            // 응답 객체를 HTTP 형식의 바이트로 바꿔 클라이언트에게 보낸다
            response.writeTo(out);
        } catch (IOException e) {
            // 클라이언트가 중간에 연결을 끊는 등 입출력 문제가 생기면 로그만 남긴다.
            // 여기서 예외를 삼켜야 이 스레드만 끝나고 서버 전체는 계속 동작한다
            log.log(Level.WARNING, "연결 처리 중 입출력 오류", e);
        }
    }

    // 요청 하나를 응답 하나로 바꾼다. 예외는 알맞은 상태 코드의 응답으로 바꾼다
    private HttpResponse handle(InputStream in) throws IOException {
        try {
            // 1. 바이트 스트림을 읽어 HttpRequest 객체로 만든다
            HttpRequest request = parser.parse(in);
            // 2. 요청에 맞는 핸들러를 찾아 실행하고 그 결과(응답)를 돌려준다
            return dispatcher.dispatch(request);
        } catch (MalformedRequestException e) {
            // 요청 형식이 잘못된 경우: 클라이언트 잘못이므로 400 Bad Request
            return HttpResponse.text(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            // 그 밖의 예상하지 못한 예외: 서버 잘못이므로 500 Internal Server Error
            // 핸들러에서 예외가 나도 서버 전체가 멈추지 않도록 응답으로 바꿔준다
            log.log(Level.SEVERE, "요청 처리 중 예외", e);
            return HttpResponse.text(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
        }
    }
}
