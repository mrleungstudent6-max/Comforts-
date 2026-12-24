import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.neoforged.moddev")
}

neoForge {
    version = Versions.NEO_FORGE
    accessTransformers.from(project(":common").file("src/main/resources/META-INF/accesstransformer.cfg").absolutePath)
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
    localOnlyRuntime("mezz.jei:jei-${Versions.MINECRAFT}-neoforge:${Versions.JEI}")
}

