import com.blamejared.crafttweaker.gradle.Dependencies
import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("com.blamejared.crafttweaker.default")
    id("com.blamejared.crafttweaker.loader")
    id("net.neoforged.gradle.userdev") version ("7.0.71")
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
        environmentVariables(mapOf("crafttweaker.logger.forward_to_latest_log" to "true"))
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
    register("data") {
        programArguments(
                "--mod",
                Properties.MOD_ID,
                "--all",
                "--output",
                file("src/generated/resources/").absolutePath,
                "--existing",
                file("src/main/resources/").absolutePath
        )
    }
}

dependencies {
    implementation("net.neoforged:neoforge:${Versions.NEO_FORGE}")
    compileOnly(project(":common"))
//    localOnlyRuntime("me.shedaniel:RoughlyEnoughItems-neoforge:${Versions.REI}")
}



