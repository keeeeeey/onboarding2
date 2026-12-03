/**
 * 과제 코드(컨트롤러, 서비스, 저장소)를 두는 패키지.
 * 단계 3의 코드를 가져와 애노테이션만 Spring 것으로 바꾼다.
 *
 * | 단계 2·3                                   | Spring                                                |
 * |--------------------------------------------|-------------------------------------------------------|
 * | onboarding.mvc.annotation.Controller       | org.springframework.stereotype.Controller             |
 * | onboarding.di.annotation.Service 등        | org.springframework.stereotype.Service 등             |
 * | @RequestMapping(value, method = GET)       | @GetMapping, @PostMapping ...                         |
 * | onboarding.mvc.annotation.RequestParam     | org.springframework.web.bind.annotation.RequestParam  |
 *
 * 예시:
 * <pre>
 * &#64;Controller
 * public class HelloController {
 *     private final HelloService helloService;
 *
 *     public HelloController(HelloService helloService) {  // 단계 3과 같은 생성자 주입
 *         this.helloService = helloService;
 *     }
 *
 *     &#64;ResponseBody  // 반환 문자열을 뷰 이름이 아니라 응답 바디로 쓴다
 *     &#64;GetMapping("/hello")
 *     public String hello(&#64;RequestParam String name) {
 *         return helloService.greet(name);
 *     }
 * }
 * </pre>
 */
package onboarding.app;
