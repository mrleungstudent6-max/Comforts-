import com.blamejared.crafttweaker.gradle.Dependencies
import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.neoforged.gradle.userdev") version ("7.0.107")
}

minecraft {
    accessTransformers.file(file("src/main/resources/META-INF/accesstransformer.cfg"))
}

runs {
    configureEach {
        modSource(project.sourceSets.main.get())
        modSource(project(":common").sourceSets.main.get())
        Dependencies.ZENCODE.forEach {
            modSource(project(it).sourceSets.main.get())
        }
        if(!this.name.equals("gameTestServer")) {
            environmentVariables(mapOf("crafttweaker.logger.forward_to_latest_log" to "true", "crafttweaker.scripts.directory" to rootProject.file("dev_scripts").absolutePath))
        }
        systemProperty("forge.enabledGameTestNamespaces", Properties.MOD_ID)
    }
    register("client") {
    }
    register("server") {
        programArgument("--nogui")
    }
    register("gameTestServer") {
        modSource(project.sourceSets.gametest.get())
        modSource(project(":common").sourceSets.gametest.get())
        Dependencies.ZENCODE_TEST.forEach {
            modSource(project(it).sourceSets.test.get())
        }

        dependencies {
            runtime(project.configurations.gametestLibrary.get())
        }
    }
}

dependencies {
    implementation("net.neoforged:neoforge:${Versions.NEO_FORGE}")
    compileOnly(project(":common"))
    implementation("me.shedaniel:RoughlyEnoughItems-neoforge:${Versions.REI}")

}



