import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions
import java.io.IOException
import java.util.*

plugins {
    java
    idea
    id("net.neoforged.moddev") version ("0.1.126") apply false
    id("fabric-loom") version "1.7-SNAPSHOT" apply false
}

version = Versions.MOD

tasks.wrapper {
    //Define wrapper values here to not have to always do so when updating gradlew.properties
    gradleVersion = "8.6"
    distributionType = Wrapper.DistributionType.BIN
}

subprojects {

    // We can't add this plugin to the ZC build.gradle
    if (project.projectDir.parent == rootProject.file("ZenCode").absolutePath) {
        apply(plugin = "crafttweaker.zencode-conventions")
    }
}

tasks.create("gameTest") {
    dependsOn(":fabric:runGameTest", /*":forge:GameTest",*/ ":neoforge:runGameTestServer")
    group = "verification"
}



val apDir = "CraftTweaker-Annotation-Processors"

tasks.create("checkoutAP") {
    doFirst {
        if (!rootProject.file(apDir).exists() || (rootProject.file(apDir).listFiles() ?: arrayOf()).isEmpty()) {
            exec {
                commandLine("git", "clone", "https://github.com/CraftTweaker/CraftTweaker-Annotation-Processors.git")
            }
        } else {
            throw GradleException("$apDir folder already exists and is not empty!")
        }
    }
}

tasks.create<Delete>("clearAP") {
    doFirst {
        delete(rootProject.file(apDir))
    }
}