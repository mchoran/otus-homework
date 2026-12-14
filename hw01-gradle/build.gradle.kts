plugins {
    java
    id("com.google.protobuf") version "0.9.4"
}

group = "ru.otus.java.pro"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.eclipse.jetty") {
            useVersion("11.0.24")
            because("hw12 targets Jetty 11")
        }
    }
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:3.4.1"))
    implementation("com.google.guava:guava:33.6.0-jre")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.2")
    implementation("org.postgresql:postgresql:42.7.7")
    implementation("org.flywaydb:flyway-core:11.13.2")
    implementation("org.flywaydb:flyway-database-postgresql:11.13.2")
    implementation("org.hibernate.orm:hibernate-core:6.6.29.Final")
    implementation("org.slf4j:slf4j-simple:2.0.17")
    implementation("org.eclipse.jetty:jetty-server:11.0.24")
    implementation("org.eclipse.jetty:jetty-servlet:11.0.24")
    implementation("org.freemarker:freemarker:2.3.34")
    implementation("org.reflections:reflections:0.10.2")
    implementation("org.springframework.boot:spring-boot-starter-web") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
    implementation("org.springframework.boot:spring-boot-starter-data-jdbc") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
    implementation("org.springframework.boot:spring-boot-starter-websocket") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }
    implementation("io.r2dbc:r2dbc-h2")
    implementation("org.webjars:webjars-locator-core:0.59")
    implementation("org.webjars:sockjs-client:1.5.1")
    implementation("org.webjars:stomp-websocket:2.3.4")
    implementation("org.webjars:bootstrap:5.3.3")
    runtimeOnly("com.h2database:h2")
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
    }

    val grpcVersion = "1.68.2"
    implementation("io.grpc:grpc-protobuf:$grpcVersion")
    implementation("io.grpc:grpc-stub:$grpcVersion")
    implementation("io.grpc:grpc-netty-shaded:$grpcVersion")
    compileOnly("org.apache.tomcat:annotations-api:6.0.53")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.5"
    }
    plugins {
        create("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:1.68.2"
        }
    }
    generateProtoTasks {
        all().forEach { task ->
            task.plugins {
                create("grpc")
            }
        }
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runHomeWork") {
    group = "application"
    description = "Runs the hw09 homemade ORM demo"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw09.HomeWork")
}

tasks.register<JavaExec>("runHw10") {
    group = "application"
    description = "Runs the hw10 Hibernate demo"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw10.DbServiceDemo")
}

tasks.register<JavaExec>("runHw11Cache") {
    group = "application"
    description = "Runs the hw11 cache demo"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw11.cachehw.HWCacheDemo")
}

tasks.register<JavaExec>("runHw11") {
    group = "application"
    description = "Runs the hw11 cached Hibernate demo"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw11.DbServiceDemo")
}

tasks.register<JavaExec>("runHw12") {
    group = "application"
    description = "Runs the hw12 web server with Hibernate clients"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw12.WebServerDemo")
}

tasks.register<JavaExec>("runHw15") {
    group = "application"
    description = "Runs the hw15 alternating number threads"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw15.App")
}

tasks.register<JavaExec>("runHw14") {
    group = "application"
    description = "Runs the hw14 Spring Boot clients application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw14.Application")
}

tasks.register<JavaExec>("runHw17Server") {
    group = "application"
    description = "Runs the hw17 gRPC numbers server"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw17.server.NumbersServer")
}

tasks.register<JavaExec>("runHw17Client") {
    group = "application"
    description = "Runs the hw17 gRPC numbers client"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw17.client.NumbersClient")
}

tasks.register<JavaExec>("runHw07") {
    group = "application"
    description = "Runs the hw07 message handler demo"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw07.HomeWork")
}

tasks.register<JavaExec>("runHw18") {
    group = "application"
    description = "Runs the hw18 reactive chat with room 1408"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw18.ChatApplication")
}

tasks.register<JavaExec>("runHw13") {
    group = "application"
    description = "Runs the hw13 multiplication table trainer"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.otus.java.pro.hw13.App")
    standardInput = System.`in`
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "ru.otus.java.pro.Main"
    }

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val dependencies = configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }
    from(dependencies)
}
