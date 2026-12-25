import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.neoforged.moddev") version "0.1.126"
}

neoForge {
    version = Versions.NEO_FORGE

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
}



