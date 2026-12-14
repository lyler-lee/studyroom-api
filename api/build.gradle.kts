plugins {
    java
    id("org.springframework.boot") version "3.5.16"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "kr.ac.kopo"
version = "0.0.1-SNAPSHOT"

java {
    // 빌드에 쓸 JDK 버전을 21로 고정한다 (학생 PC의 JDK 21)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // 웹(Controller) · JPA(Repository) · 입력 검증(@Valid) · 보안(Spring Security)
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-security")
    // WebSocket: 연결을 유지한 채 서버가 먼저 화면에 알려 줄 때 쓴다 (실시간 현황판)
    implementation("org.springframework.boot:spring-boot-starter-websocket")

    // JWT 만들기·검증하기 (api 는 컴파일에, impl·jackson 은 실행할 때만 필요)
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

    // PostgreSQL JDBC 드라이버 (JPA 도 결국 이 드라이버로 SQL 을 보낸다)
    runtimeOnly("org.postgresql:postgresql")

    // Lombok: @Getter, @RequiredArgsConstructor 등 반복 코드를 컴파일할 때 만들어 준다
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // Swagger (API 문서 화면 /swagger-ui.html)
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.17")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

springBoot {
    mainClass.set("kr.ac.kopo.studyroom.StudyroomApiApplication")
}
