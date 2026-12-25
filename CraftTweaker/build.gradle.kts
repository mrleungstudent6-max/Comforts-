import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions
import com.blamejared.modtemplate.Utils
import java.io.IOException
import java.util.*

// Not sure how to do this without the buildscript block
buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
    }
}

plugins {
    `java`
    idea
    id("com.blamejared.modtemplate")
}

version = Utils.updatingVersion(Versions.MOD)

tasks.wrapper {
    //Define wrapper values here to not have to always do so when updating gradlew.properties
    gradleVersion = "7.4.1"
    distributionType = Wrapper.DistributionType.BIN
}

subprojects {

    // We can't add this plugin to the ZC build.gradle
    if (project.projectDir.parent == rootProject.file("ZenCode").absolutePath) {
        apply(plugin = "com.blamejared.crafttweaker.zencode")
    }
}

tasks.create("gameTest") {
    dependsOn(":Fabric:runGameTest", ":Forge:GameTest")
    group = "verification"
}



val apDir = "CraftTweaker-Annotation-Processors";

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