plugins {
    `java-library`
    id("com.diffplug.spotless") version "7.0.2"
    id("com.vanniktech.maven.publish") version "0.29.0"
}

group = "run.switchpost"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

val e2eImplementation by configurations.creating { extendsFrom(configurations.implementation.get()) }
val e2eRuntimeOnly by configurations.creating { extendsFrom(configurations.runtimeOnly.get()) }

dependencies {
    api("com.fasterxml.jackson.core:jackson-databind:2.18.2")
    api("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.27.3")
    testImplementation("org.wiremock:wiremock:3.10.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    e2eImplementation("io.cucumber:cucumber-java:7.20.1")
    e2eImplementation("io.cucumber:cucumber-picocontainer:7.20.1")
    e2eImplementation("io.cucumber:cucumber-junit-platform-engine:7.20.1")
    e2eImplementation("org.junit.platform:junit-platform-suite:1.11.0")
    e2eImplementation("org.assertj:assertj-core:3.26.3")
}

sourceSets {
    create("e2e") {
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
        java.srcDir("src/e2e/java")
        resources.srcDir("src/e2e/resources")
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Test>("e2eTest") {
    description = "Runs e2e Cucumber tests"
    group = "verification"
    testClassesDirs = sourceSets["e2e"].output.classesDirs
    classpath = sourceSets["e2e"].runtimeClasspath
    useJUnitPlatform()
    systemProperty("cucumber.features", "features")
    systemProperty("cucumber.plugin", "progress")
}

spotless {
    java {
        googleJavaFormat("1.25.2")
        targetExclude("build/**")
    }
}
