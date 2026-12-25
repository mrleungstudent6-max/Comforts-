import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions
import java.nio.charset.StandardCharsets

plugins {
    base
    `java-library`
}

base.archivesName.set("${Properties.FILE_NAME}-${project.name.lowercase()}-${Versions.MINECRAFT}")
group = "org.openzen.zencode"
version = Versions.ZENCODE

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(Versions.MOD_JAVA))
    withSourcesJar()
}

repositories {
    mavenCentral()
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = StandardCharsets.UTF_8.toString()
        options.release.set(Versions.ZENCODE_JAVA.toInt())
    }
}
