plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.jsoup:jsoup:1.21.2")
    testImplementation("de.uni-freiburg.informatik.ultimate:smtinterpol:2.5-1388-ga5a4ab0c")
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(26)
    sourceSets.named("test") {
        kotlin.setSrcDirs(listOf(projectDir))
        kotlin.include("framework/**/*.kt", "lib/**/*.kt", "d*/**/*.kt")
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

tasks.register<JavaExec>("runDay") {
    group = "advent of code"
    description = "Run a solution (-Pday=N -Ppart=1|2 -Pkind=EXAMPLE_SHARED|EXAMPLE|REAL_SHARED|REAL [-Pinput=filename])."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "aoc.RunDayKt"
    args(
        projectDir.absolutePath,
        providers.gradleProperty("day").orElse("").get(),
        providers.gradleProperty("part").orElse("").get(),
        providers.gradleProperty("kind").orElse("").get(),
        providers.gradleProperty("input").orElse("").get(),
    )
}

tasks.register<JavaExec>("visualizeDay06") {
    group = "advent of code"
    description = "Export an offline replay (-Ppart=1|2 -Pkind=EXAMPLE|REAL_SHARED)."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "y2026.d06.VisualizeDay06Kt"
    args(projectDir.absolutePath, providers.gradleProperty("part").orElse("").get(),
        providers.gradleProperty("kind").orElse("").get(), providers.gradleProperty("open").isPresent.toString())
}

tasks.register<JavaExec>("visualize") {
    group = "advent of code"
    description = "Start the on-demand dashboard (-Popen; -Poffline exports all replays instead)."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "aoc.VisualizeKt"
    args(projectDir.absolutePath, providers.gradleProperty("kind").orElse("").get(),
        providers.gradleProperty("open").isPresent.toString(), providers.gradleProperty("offline").isPresent.toString())
}
