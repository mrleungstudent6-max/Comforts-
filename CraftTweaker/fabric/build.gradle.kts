import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.fabricmc.fabric-loom-remap")
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        name = "TerraformersMC"
        content {
            includeGroup("com.terraformersmc")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${Versions.MINECRAFT}")
    mappings(loom.officialMojangMappings())
    implementation("org.jetbrains:annotations:23.0.0")
    modImplementation("net.fabricmc:fabric-loader:${Versions.FABRIC_LOADER}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${Versions.FABRIC}")
    modCompileOnly("com.terraformersmc:modmenu:${Versions.MOD_MENU}") { isTransitive = false }


    implementation("org.reflections:reflections:${Versions.REFLECTIONS}")?.let { include(it) }
    implementation("org.javassist:javassist:${Versions.JAVA_ASSIST}")?.let { include(it) } // required for reflections

}

loom {
    accessWidenerPath.set(project(":common").file("src/main/resources/${Properties.MOD_ID}.accesswidener"))
    @Suppress("UnstableApiUsage")
    mixin {
        useLegacyMixinAp = false
    }
    mods {
        register("crafttweaker") {
            sourceSet(sourceSets.main.get())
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

