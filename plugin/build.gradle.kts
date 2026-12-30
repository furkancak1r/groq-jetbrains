import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType

plugins {
    kotlin("jvm")
    id("org.jetbrains.intellij.platform")
}

group = "dev.furkancakir.groq"
version = "2026.1.1"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    intellijPlatform {
        intellijIdea("2026.3.2")
    }

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(25)
}

intellijPlatform {
    // Paid plugins cannot run the IDE headless to collect searchable options.
    buildSearchableOptions = false
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "253"
            untilBuild = "263.*"
        }
        if (providers.gradleProperty("runWithoutLicense").isPresent) {
            productDescriptor {
                code = "PGROQ"
                releaseDate = "20261230"
                releaseVersion = "20261"
                optional = true
            }
        }
    }
    pluginVerification {
        ides {
            current()
            create(IntelliJPlatformType.IntellijIdea, "2026.2.7")
            create(IntelliJPlatformType.IntellijIdea, "2026.1.5.3")
            create(IntelliJPlatformType.IntellijIdea, "2025.3.6.4")
        }
    }
}

tasks.named<org.jetbrains.intellij.platform.gradle.tasks.RunIdeTask>("runIde") {
    providers.gradleProperty("runIdeProject").orNull?.let { args(it) }
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
