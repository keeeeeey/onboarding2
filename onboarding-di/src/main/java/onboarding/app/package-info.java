/**
 * 과제 코드(컨트롤러, 서비스, 저장소)를 두는 패키지.
 * ApplicationContext가 이 패키지를 스캔해 @Controller, @Service, @Repository, @Component가 붙은 클래스를 빈으로 만든다.
 *
 * 예시:
 * <pre>
 * &#64;Service
 * public class HelloService {
 *     public String greet(String name) { return "hello " + name; }
 * }
 *
 * &#64;Controller
 * public class HelloController {
 *     private final HelloService helloService;
 *
 *     // 생성자가 하나면 컨테이너가 HelloService 빈을 찾아 넣어준다
 *     public HelloController(HelloService helloService) {
 *         this.helloService = helloService;
 *     }
 *
 *     &#64;RequestMapping("/hello")
 *     public String hello(&#64;RequestParam String name) {
 *         return helloService.greet(name);
 *     }
 * }
 * </pre>
 */
package onboarding.app;
