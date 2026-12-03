package onboarding.http;

// static import: Assertions.assertThat(...) 대신 assertThat(...)으로 바로 쓸 수 있다
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;  // 바이트 배열을 InputStream처럼 읽게 해준다
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * HttpRequestParser 단위 테스트.
 * 실제 소켓 없이 문자열로 만든 가짜 요청을 넣어 파싱 결과를 확인한다.
 */
class HttpRequestParserTest {

    // 테스트 대상 객체
    private final HttpRequestParser parser = new HttpRequestParser();

    // @Test: JUnit이 이 메서드를 테스트로 실행한다. 메서드 이름은 한글로 써도 된다
    @Test
    void 요청_라인과_쿼리스트링을_파싱한다() throws IOException {
        // """ ... """ 는 여러 줄 문자열(텍스트 블록).
        // 각 줄 끝의 \r 과 텍스트 블록의 줄바꿈(\n)이 합쳐져 HTTP 줄 끝(\r\n)이 된다
        // %ED%82%A4%EC%8A%A4 는 "키스"를 URL 인코딩한 값
        HttpRequest request = parse("""
                GET /users?name=%ED%82%A4%EC%8A%A4&age=30 HTTP/1.1\r
                Host: localhost:8080\r
                \r
                """);

        // assertThat(실제값).isEqualTo(기대값): 다르면 테스트 실패
        assertThat(request.method()).isEqualTo(HttpMethod.GET);
        assertThat(request.path()).isEqualTo("/users");
        // contains: Optional 안에 이 값이 들어 있는지 확인
        assertThat(request.queryParam("name")).contains("키스");
        assertThat(request.queryParam("age")).contains("30");
        assertThat(request.version()).isEqualTo("HTTP/1.1");
    }

    @Test
    void 헤더는_대소문자를_구분하지_않는다() throws IOException {
        HttpRequest request = parse("""
                GET / HTTP/1.1\r
                Content-Type: text/plain\r
                \r
                """);

        // 보낼 때는 Content-Type, 찾을 때는 content-type이어도 찾아져야 한다
        assertThat(request.header("content-type")).contains("text/plain");
    }

    @Test
    void Content_Length만큼_바디를_읽는다() throws IOException {
        String body = "userId=kim&password=1234";
        // 바디는 마지막 빈 줄 뒤에 붙는다. 영문만 있으므로 글자 수 = 바이트 수
        HttpRequest request = parse("POST /users HTTP/1.1\r\n"
                + "Content-Length: " + body.length() + "\r\n"
                + "\r\n"
                + body);

        assertThat(request.bodyAsString()).isEqualTo(body);
    }

    @Test
    void 요청_라인_형식이_잘못되면_예외() {
        // HTTP 버전이 빠진 잘못된 요청 라인
        // assertThatThrownBy: 람다 안의 코드가 해당 예외를 던져야 통과
        assertThatThrownBy(() -> parse("GET /\r\n\r\n"))
                .isInstanceOf(MalformedRequestException.class);
    }

    // TODO: 폼 바디 파싱, 쿠키 파싱 테스트 추가

    // 문자열을 UTF-8 바이트로 바꾸고, 그것을 InputStream으로 감싸 파서에 넘긴다.
    // 실제 서버에서는 이 InputStream이 소켓에서 온다
    private HttpRequest parse(String raw) throws IOException {
        InputStream in = new ByteArrayInputStream(raw.getBytes(StandardCharsets.UTF_8));
        return parser.parse(in);
    }
}
