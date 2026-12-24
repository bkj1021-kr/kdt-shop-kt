plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    // 최상위 빌드가 읽은 JPA와 KSP 플러그인을 과제 모듈에도 적용한다.
    kotlin("plugin.jpa")
    id("com.google.devtools.ksp")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

group = "com.kdt"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

springBoot {
    mainClass.set("com.kdt.museum.MuseumMissionApplicationKt")
}

val querydslVersion = "7.7"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("com.mysql:mysql-connector-j")
    implementation("io.github.openfeign.querydsl:querydsl-jpa:$querydslVersion")
    // 모듈의 엔티티를 읽어 Q 클래스를 생성한다.
    ksp("io.github.openfeign.querydsl:querydsl-ksp-codegen:$querydslVersion")
    // Bean Validation 애너테이션과 실제 검증 구현을 모듈에 추가한다.
    implementation("org.springframework.boot:spring-boot-starter-validation")
    // JUnit과 MockMvc 등 MVC 통합 테스트에 필요한 도구를 테스트 범위에 추가한다.
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    // 실제 MySQL과 분리된 메모리 DB를 테스트 때만 사용한다.
    testRuntimeOnly("com.h2database:h2")
    // Gradle이 JUnit Platform으로 테스트를 찾고 실행할 수 있게 한다.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// 이 모듈의 test 작업이 JUnit Platform에서 테스트를 실행하도록 설정한다.
tasks.test {
    useJUnitPlatform()
}
