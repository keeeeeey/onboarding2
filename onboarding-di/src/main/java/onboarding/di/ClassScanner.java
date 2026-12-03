package onboarding.di;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Stream;

/**
 * 패키지 아래의 모든 클래스를 찾는다.
 * 예: "onboarding.app" → onboarding/app 폴더 아래 .class 파일을 모두 찾아 Class 객체로 읽는다
 */
public class ClassScanner {

    public List<Class<?>> scan(String basePackage) {
        // "onboarding.app" → "onboarding/app" (클래스패스 안의 폴더 경로)
        String directory = basePackage.replace('.', '/');
        List<Class<?>> classes = new ArrayList<>();
        try {
            // 같은 패키지가 여러 곳(main, test 등)에 있을 수 있어 모든 위치를 받는다
            Enumeration<URL> roots = getClass().getClassLoader().getResources(directory);
            while (roots.hasMoreElements()) {
                URL root = roots.nextElement();
                // TODO: jar로 실행하면 protocol이 "jar"다. 지금은 IDE·Gradle 실행(폴더)만 지원
                if (root.getProtocol().equals("file")) {
                    classes.addAll(scanDirectory(Path.of(root.toURI()), basePackage));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
        return classes;
    }

    // 폴더를 하위 폴더까지 돌며 .class 파일을 클래스로 읽는다
    private List<Class<?>> scanDirectory(Path root, String basePackage) throws IOException {
        // Files.walk: 폴더 안의 파일을 하위 폴더까지 모두 돌려준다. 다 쓰면 닫아야 하므로 try-with-resources
        try (Stream<Path> files = Files.walk(root)) {
            return files
                    .filter(file -> file.toString().endsWith(".class"))
                    // package-info.class처럼 클래스가 아닌 파일은 제외한다
                    .filter(file -> !file.getFileName().toString().contains("-"))
                    // onboarding/app/sub/Foo.class → onboarding.app.sub.Foo
                    .map(file -> basePackage + "." + root.relativize(file).toString()
                            .replace(".class", "")
                            .replace('/', '.'))
                    .<Class<?>>map(this::load)
                    .toList();
        }
    }

    // 클래스 이름으로 Class 객체를 읽는다
    private Class<?> load(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("클래스를 읽을 수 없습니다: " + className, e);
        }
    }
}
