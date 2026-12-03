// 단계 4 빌드 설정: Spring Boot
plugins {
    java
    // Spring Boot 플러그인: bootRun(실행), bootJar(실행 가능한 jar) 작업을 추가한다
    id("org.springframework.boot") version "4.2.0"
}

group = "onboarding"
version = "0.1.0"

java {
    // 단계 1~3과 같은 Java 21
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

repositories { mavenCentral() }

dependencies {
    // Spring Boot가 검증해 둔 라이브러리 버전 묶음(BOM). 아래 의존성에 버전을 적지 않아도 된다
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))

    // Spring MVC + 내장 Tomcat + Jackson(JSON).
    // 단계 1의 서버, 단계 2의 MVC, 단계 3의 DI를 모두 대신한다
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // TODO: 화면(HTML 템플릿)이 필요하면 추가
    // implementation("org.springframework.boot:spring-boot-starter-thymeleaf")

    // 테스트: JUnit 5, AssertJ, Spring 테스트 지원
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"  // 한글 주석과 문자열이 깨지지 않도록
    // @RequestParam 등의 이름을 생략하려면 파라미터 이름이 필요하다 (단계 2와 같은 이유)
    options.compilerArgs.add("-parameters")
}

tasks.test { useJUnitPlatform() }
