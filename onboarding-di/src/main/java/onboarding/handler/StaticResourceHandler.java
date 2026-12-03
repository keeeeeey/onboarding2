package onboarding.handler;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import onboarding.http.HttpMethod;
import onboarding.http.HttpRequest;
import onboarding.http.HttpResponse;
import onboarding.http.HttpStatus;

/**
 * 클래스패스의 정적 파일(src/main/resources/static)을 응답한다.
 * 예: GET /index.html → static/index.html 파일 내용을 그대로 보낸다
 */
public class StaticResourceHandler implements Handler {

    // 확장자 → Content-Type. 브라우저는 이 값을 보고 파일을 어떻게 보여줄지 정한다
    // Map.of(...): 수정할 수 없는 Map을 한 번에 만든다
    // TODO: 필요한 확장자 추가 (svg, png, ico 등)
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "json", "application/json; charset=utf-8"
    );

    // 정적 파일을 찾을 클래스패스 안의 폴더 이름 (예: "static")
    private final String baseDirectory;

    public StaticResourceHandler(String baseDirectory) {
        this.baseDirectory = baseDirectory;
    }

    @Override
    public HttpResponse handle(HttpRequest request) {
        // 정적 파일은 읽기만 하므로 GET 외의 메서드는 405로 거절한다
        if (request.method() != HttpMethod.GET) {
            return HttpResponse.text(HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed");
        }

        // "/"로 요청하면 index.html을 보여준다
        String path = request.path().equals("/") ? "/index.html" : request.path();

        // "/../secret.txt" 같은 요청으로 static 폴더 밖의 파일을 읽지 못하게 막는다
        if (path.contains("..")) {
            return HttpResponse.text(HttpStatus.BAD_REQUEST, "Bad Request");
        }

        // 클래스패스에서 파일을 연다. 빌드하면 resources 폴더 내용이 클래스패스에 들어간다.
        // try-with-resources로 열었으므로 다 읽고 나면 자동으로 닫힌다
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(baseDirectory + path)) {
            if (in == null) {
                // 파일이 없으면 getResourceAsStream이 null을 돌려준다 → 404
                return HttpResponse.text(HttpStatus.NOT_FOUND, "Not Found");
            }
            // 파일 전체를 바이트로 읽어 200 응답의 바디로 쓰고, 확장자에 맞는 Content-Type을 붙인다
            return new HttpResponse(HttpStatus.OK, in.readAllBytes())
                    .header("Content-Type", contentTypeOf(path));
        } catch (IOException e) {
            // handle()은 체크 예외를 던질 수 없으므로 언체크 예외로 감싸서 던진다.
            // ConnectionHandler에서 RuntimeException으로 잡혀 500 응답이 된다
            throw new UncheckedIOException(e);
        }
    }

    // 파일 경로의 확장자를 보고 Content-Type을 정한다
    private String contentTypeOf(String path) {
        int dot = path.lastIndexOf('.');  // 마지막 점의 위치 (예: "/a.min.js"면 "js" 앞의 점)
        String extension = dot >= 0 ? path.substring(dot + 1) : "";
        // 모르는 확장자는 "그냥 바이트 덩어리"를 뜻하는 기본 타입으로 보낸다
        return CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");
    }
}
