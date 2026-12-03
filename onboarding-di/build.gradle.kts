// 이 빌드에 사용할 Gradle 플러그인
plugins {
    java          // 자바 소스 컴파일, 테스트, jar 만들기
    application   // main 메서드가 있는 프로그램을 ./gradlew run 으로 실행할 수 있게 해줌
}

// 프로젝트를 식별하는 이름과 버전 (Maven 좌표의 groupId, version)
group = "onboarding"
version = "0.1.0"

java {
    toolchain {
        // 이 프로젝트는 Java 21로 컴파일하고 실행한다
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// 라이브러리를 내려받을 저장소
repositories {
    mavenCentral()
}

dependencies {
    // 단계 3도 외부 라이브러리 없이 JDK만 사용한다 (테스트 도구만 추가)
    // testImplementation: 테스트 코드에서만 쓰고 실제 프로그램에는 포함되지 않는다
    testImplementation(platform("org.junit:junit-bom:5.11.4"))  // JUnit 모듈들의 버전을 한 번에 맞춤
    testImplementation("org.junit.jupiter:junit-jupiter")       // JUnit 5 (@Test 등)
    testImplementation("org.assertj:assertj-core:3.27.3")       // 읽기 쉬운 검증 문법 (assertThat)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher") // 테스트 실행기
}

application {
    // ./gradlew run 할 때 실행할 main 클래스
    mainClass = "onboarding.Application"
}

// 모든 자바 컴파일 작업에 적용할 설정
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"  // 한글 주석과 문자열이 깨지지 않도록
    // 리플렉션으로 파라미터 이름을 읽기 위해 켜둔다 (@RequestParam 이름 생략용)
    // (이 옵션이 없으면 파라미터 이름이 arg0, arg1 처럼 바뀐다)
    options.compilerArgs.add("-parameters")
}

tasks.test {
    // 테스트를 JUnit 5 플랫폼으로 실행한다
    useJUnitPlatform()
}
