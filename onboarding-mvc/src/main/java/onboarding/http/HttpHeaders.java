package onboarding.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 요청 헤더 모음 (예: "Host: localhost", "Content-Length: 10").
 * HTTP 헤더 이름은 대소문자를 구분하지 않으므로 소문자로 바꿔 저장한다.
 */
public class HttpHeaders {

    // 헤더 이름 → 값. LinkedHashMap은 넣은 순서를 유지해서 디버깅할 때 보기 편하다
    private final Map<String, String> values = new LinkedHashMap<>();

    // 헤더 하나를 추가한다
    public void add(String name, String value) {
        // TODO: 같은 이름의 헤더가 여러 번 오는 경우(Set-Cookie 등) 처리 방법 정하기
        // Locale.ROOT: 실행 환경의 언어 설정과 관계없이 항상 같은 규칙으로 소문자 변환
        values.put(name.toLowerCase(Locale.ROOT), value);
    }

    // 헤더 값을 찾는다. 없을 수도 있으므로 null 대신 Optional로 감싸서 돌려준다
    public Optional<String> get(String name) {
        // 저장할 때 소문자로 바꿨으므로 찾을 때도 소문자로 바꿔서 찾는다
        return Optional.ofNullable(values.get(name.toLowerCase(Locale.ROOT)));
    }

    // 바디의 바이트 수. Content-Length 헤더가 없으면 바디가 없는 것으로 보고 0을 돌려준다
    public int contentLength() {
        // 값이 있으면 숫자로 바꾸고(map), 없으면 0(orElse)
        return get("Content-Length").map(Integer::parseInt).orElse(0);
    }

    // 전체 헤더를 읽기 전용 Map으로 돌려준다. 밖에서 수정하려 하면 예외가 난다
    public Map<String, String> asMap() {
        return Collections.unmodifiableMap(values);
    }
}
