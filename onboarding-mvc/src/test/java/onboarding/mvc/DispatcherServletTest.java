package onboarding.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import onboarding.handler.Handler;
import onboarding.http.HttpHeaders;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;
import onboarding.mvc.annotation.Controller;
import onboarding.mvc.annotation.RequestMapping;
import onboarding.mvc.annotation.RequestParam;
import org.junit.jupiter.api.Test;

/**
 * DispatcherServlet 단위 테스트.
 * 소켓 없이 HttpRequest를 직접 만들어 넣고 결과 응답을 확인한다.
 */
class DispatcherServletTest {

    // 테스트에서만 쓰는 컨트롤러. 과제 API와는 관계없다
    @Controller
    public static class TestController {

        @RequestMapping("/echo")
        public String echo(@RequestParam String text) {
            return text;
        }

        @RequestMapping(value = "/move", method = HttpMethod.POST)
        public String move() {
            return "redirect:/";
        }
    }

    // 매핑에 없는 요청이 왔는지 확인하기 위한 가짜 fallback
    private final Handler fallback = request -> HttpResponse.text(HttpStatus.NOT_FOUND, "fallback");

    private final DispatcherServlet dispatcherServlet =
            new DispatcherServlet(new AnnotationHandlerMapping(List.of(new TestController())), fallback);

    @Test
    void 쿼리_파라미터를_메서드_인자로_넘긴다() {
        HttpResponse response = dispatcherServlet.handle(request(HttpMethod.GET, "/echo", Map.of("text", "안녕")));

        assertThat(response.status()).isEqualTo(HttpStatus.OK);
        assertThat(new String(response.body(), StandardCharsets.UTF_8)).isEqualTo("안녕");
    }

    @Test
    void redirect_접두사는_302로_응답한다() {
        HttpResponse response = dispatcherServlet.handle(request(HttpMethod.POST, "/move", Map.of()));

        assertThat(response.status()).isEqualTo(HttpStatus.FOUND);
    }

    @Test
    void 매핑에_없는_요청은_fallback으로_넘긴다() {
        HttpResponse response = dispatcherServlet.handle(request(HttpMethod.GET, "/unknown", Map.of()));

        assertThat(new String(response.body(), StandardCharsets.UTF_8)).isEqualTo("fallback");
    }

    @Test
    void 같은_경로와_메서드를_두_번_매핑하면_시작할_때_실패한다() {
        assertThatThrownBy(() -> new AnnotationHandlerMapping(List.of(new TestController(), new TestController())))
                .isInstanceOf(IllegalStateException.class);
    }

    // 테스트용 요청 객체를 만든다
    private HttpRequest request(HttpMethod method, String path, Map<String, String> query) {
        return new HttpRequest(method, path, query, "HTTP/1.1", new HttpHeaders(), new byte[0]);
    }
}
