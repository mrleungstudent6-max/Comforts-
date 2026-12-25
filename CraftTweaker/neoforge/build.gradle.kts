import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.neoforged.moddev")
}

neoForge {
    version = Versions.NEO_FORGE
    accessTransformers.add(project(":common").file("src/main/resources/META-INF/accesstransformer.cfg").absolutePath)
    runs {
        configureEach {
            environment("crafttweaker.logger.forward_to_latest_log", "true")
            environment("crafttweaker.scripts.directory", rootProject.file("dev_scripts").absolutePath)
            systemProperty("forge.enabledGameTestNamespaces", Properties.MOD_ID)
        }
        register("client") {
            client()
            gameDirectory.set(file("runs/client"))

        }
        register("server") {
            server()
        }
    }
    mods {
        register("crafttweaker") {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
//    localOnlyRuntime("dev.architectury:architectury-neoforge:12.1.3")
//    localOnlyRuntime("me.shedaniel:RoughlyEnoughItems-neoforge:${Versions.REI}")
}



