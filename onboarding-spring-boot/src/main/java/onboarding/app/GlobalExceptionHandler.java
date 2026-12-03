package onboarding.app;

import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * 모든 컨트롤러의 예외를 한곳에서 응답으로 바꾼다.
 * 단계 1의 ConnectionHandler(400/500 변환), 단계 2의 예외 처리 TODO에 해당한다.
 *
 * @ControllerAdvice: 모든 컨트롤러에 적용되는 공통 처리를 담는 빈
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // TODO: 과제에서 쓰는 예외를 상태 코드로 바꾸기
    // 예시: 잘못된 입력 → 400
    // @ExceptionHandler(IllegalArgumentException.class)
    // public ResponseEntity<String> badRequest(IllegalArgumentException e) {
    //     return ResponseEntity.badRequest().body(e.getMessage());
    // }
}
