import org.springframework.boot.gradle.tasks.run.BootRun

// Required by Flyway Gradle plugin for PostgreSQL support
buildscript {
    repositories {
        mavenCentral()
    }

    dependencies {
        classpath("org.flywaydb:flyway-database-postgresql:13.15.0")
    }
}

plugins {
    java
    id("org.springframework.boot") version "4.2.1"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.jooq.jooq-codegen-gradle") version "3.21.10"
    id("org.flywaydb.flyway") version "13.15.0"
}

group = "com.garsolutions"
version = "0.0.1-SNAPSHOT"
description = "local-ai"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(27)
    }
}

repositories {
    mavenCentral()
}

extra["springAiVersion"] = "2.1.1"

val streamSourceVersion = "0.8.0"
val mapstructVersion = "1.6.3"
val lombokMapstructBindingVersion = "0.2.0"

dependencies {

    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // Spring AI
    implementation("io.spring.streamsource:stream-source:$streamSourceVersion")
    implementation("org.springframework.ai:spring-ai-starter-model-ollama")
    implementation("org.springframework.ai:spring-ai-starter-model-session-jdbc")
    implementation("org.springframework.ai:spring-ai-starter-vector-store-pgvector")
    implementation("org.springframework.ai:spring-ai-vector-store-advisor")

    // MapStruct and Lombok
    implementation("org.mapstruct:mapstruct:$mapstructVersion")

    compileOnly("org.projectlombok:lombok")

    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor(
        "org.projectlombok:lombok-mapstruct-binding:$lombokMapstructBindingVersion"
    )
    annotationProcessor(
        "org.mapstruct:mapstruct-processor:$mapstructVersion"
    )

    // PostgreSQL
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")

    // jOOQ code generation
    jooqCodegen("org.postgresql:postgresql")

    // Development tools
    developmentOnly("org.springframework.boot:spring-boot-docker-compose")
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // Tests
    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testImplementation("org.springframework.boot:spring-boot-starter-jooq-test")
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")

    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")
}

dependencyManagement {
    imports {
        mavenBom(
            "org.springframework.ai:spring-ai-bom:${property("springAiVersion")}"
        )
    }
}

// --------------------------------------------------
// Database configuration
// --------------------------------------------------

val dbUrl = "jdbc:postgresql://localhost:5432/gar_local_ai_db"
val dbUser = "gar_local_ai_user"
val dbPassword = "gar_local_ai_password"

flyway {
    url = dbUrl
    user = dbUser
    password = dbPassword
    locations = arrayOf("filesystem:src/main/resources/db/migration")
}

jooq {
    configuration {
        jdbc {
            driver = "org.postgresql.Driver"
            url = dbUrl
            user = dbUser
            password = dbPassword
        }

        generator {
            database {
                name = "org.jooq.meta.postgres.PostgresDatabase"
                inputSchema = "public"
                excludes = "flyway_schema_history"
            }

            target {
                packageName = "com.garsolutions.jooq.generated"
                directory = "build/generated-src/jooq/main"
            }
        }
    }
}

// --------------------------------------------------
// Flyway -> jOOQ -> Java compilation
// --------------------------------------------------

tasks.named("jooqCodegen") {
    dependsOn(tasks.named("flywayMigrate"))

    inputs.files(
        fileTree("src/main/resources/db/migration")
    )
}

tasks.named("compileJava") {
    dependsOn(tasks.named("jooqCodegen"))
}

// --------------------------------------------------
// Local environment preparation
// --------------------------------------------------

val prepareLocalEnvironment = tasks.register<Exec>(
    "prepareLocalEnvironment"
) {
    group = "application"
    description = "Starts Podman PostgreSQL and Ollama."

    workingDir = projectDir

    commandLine(
        "bash",
        "scripts/pre_start.sh"
    )
}

// Run preparation before Flyway when executing bootRun
tasks.named("flywayMigrate") {
    dependsOn(prepareLocalEnvironment)
}

// --------------------------------------------------
// Tests
// --------------------------------------------------

tasks.withType<Test> {
    useJUnitPlatform()
}
