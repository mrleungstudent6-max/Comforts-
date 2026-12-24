import com.blamejared.crafttweaker.gradle.Dependencies
import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.fabricmc.fabric-loom")
}

dependencies {
    minecraft("com.mojang:minecraft:${Versions.MINECRAFT}")
    implementation("org.jetbrains:annotations:23.0.0")
    implementation("net.fabricmc:fabric-loader:${Versions.FABRIC_LOADER}")
    implementation("net.fabricmc.fabric-api:fabric-api:${Versions.FABRIC}")


    implementation("org.reflections:reflections:${Versions.REFLECTIONS}")?.let { include(it) }
    implementation("org.javassist:javassist:${Versions.JAVA_ASSIST}")?.let { include(it) } // required for reflections

    implementation("com.faux.fauxcustomentitydata:FauxCustomEntityData-fabric-${Versions.MINECRAFT}:+")
}

loom {
    accessWidenerPath.set(project(":common").file("src/main/resources/${Properties.MOD_ID}.accesswidener"))
    mods {
        register("crafttweaker") {
            sourceSet(sourceSets.main.get())
            Dependencies.ZENCODE.forEach {
                sourceSet(project(it).sourceSets.main.get())
                sourceSet(project(it).sourceSets.test.get())
            }
        }
    }
    runs {
        named("client") {
            client()
            configName = "Fabric Client"
            ideConfigGenerated(true)
            runDir("run")
            programArg("--username=Dev")
            environmentVariable("crafttweaker.logger.forward_to_latest_log", true)
            environmentVariable("crafttweaker.scripts.directory", rootProject.file("dev_scripts"))
        }
        named("server") {
            server()
            configName = "Fabric Server"
            ideConfigGenerated(true)
            runDir("run_server")
            environmentVariable("crafttweaker.logger.forward_to_latest_log", true)
            environmentVariable("crafttweaker.scripts.directory", rootProject.file("dev_scripts"))
        }
    }
}

