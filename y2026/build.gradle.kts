plugins {
    kotlin("jvm") version "2.2.21"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.jsoup:jsoup:1.21.2")
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
    sourceSets.named("test") {
        kotlin.setSrcDirs(listOf(projectDir))
        kotlin.include("framework/**/*.kt", "d*/**/*.kt")
    }
}

tasks.test {
    useJUnitPlatform()
    systemProperty("aoc.projectDir", projectDir.absolutePath)
    testLogging {
        events("failed", "skipped")
        showStandardStreams = true
    }
}

tasks.register<JavaExec>("newDay") {
    group = "advent of code"
    description = "Create a day without overwriting existing files (-Pday=1)."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "aoc.ScaffoldKt"
    args(projectDir.absolutePath, providers.gradleProperty("day").orElse("").get())
}

tasks.register<JavaExec>("fetchDay") {
    group = "advent of code"
    description = "Download available task parts and missing inputs for an existing day (-Pday=1)."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "aoc.DownloadKt"
    args(projectDir.absolutePath, providers.gradleProperty("day").orElse("").get())
}
