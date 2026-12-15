plugins {
    java
    id("com.gradleup.shadow") version "8.3.6"
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

group = "io.github.k3n0su"
version = "1.0.0"
description = "Behavioral anticheat for Paper"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
}

val packetEventsVersion = "2.13.0"

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("com.google.code.gson:gson:2.11.0")
    implementation("com.github.retrooper:packetevents-spigot:$packetEventsVersion")

    testImplementation("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(21)
        options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:unchecked"))
    }

    test {
        useJUnitPlatform()
        testLogging {
            events("skipped", "failed")
        }
    }

    processResources {
        val props = mapOf("version" to project.version)
        inputs.properties(props)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    jar {
        archiveClassifier.set("plain")
    }

    shadowJar {
        archiveBaseName.set("WXAnticheat")
        archiveClassifier.set("")
        relocate("com.github.retrooper.packetevents", "io.github.k3n0su.wxanticheat.libs.packetevents.api")
        relocate("io.github.retrooper.packetevents", "io.github.k3n0su.wxanticheat.libs.packetevents.impl")
        minimize {
            exclude(dependency("com.github.retrooper:.*:.*"))
        }
    }

    build {
        dependsOn(shadowJar)
    }

    runServer {
        minecraftVersion("1.21.11")
    }
}
