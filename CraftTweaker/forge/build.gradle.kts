import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions

plugins {
    id("crafttweaker.modloader-conventions")
    id("net.minecraftforge.gradle") version ("[7.0.17,8)")
}

minecraft {
    accessTransformer.from(project(":common").file("src/main/resources/META-INF/accesstransformer.cfg"))
    runs {
        configureEach {
            systemProperty("eventbus.api.strictRuntimeChecks", "true")
            systemProperty("mixin.config", "${Properties.MOD_ID}.mixins.json,${Properties.MOD_ID}.forge.mixins.json,tmcrashes.mixins.json,custommainmenu.mixins.json,changefix.mixins.json,oldids.mixins.json")
            environment("crafttweaker.logger.forward_to_latest_log", "true")
            environment("crafttweaker.scripts.directory", rootProject.file("dev_scripts").absolutePath)
        }
        register("client") {
            workingDir.convention(layout.projectDirectory.dir("runs/client"))
        }
        register("server") {
            workingDir.convention(layout.projectDirectory.dir("runs/server"))
            args("--nogui")
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${Versions.MINECRAFT}-${Versions.FORGE}"))
}

tasks {
    named<ProcessResources>("processResources").configure {
        // The Mixin version of Forge does not know the levels of newer Java versions, but it does support their class files
        inputs.property("mixinCompatibilityLevel", "JAVA_21")
        filesMatching("*.mixins.json") {
            filter { it.replace("\"JAVA_25\"", "\"JAVA_21\"") }
        }
    }
    named<Jar>("jar").configure {
        manifest {
            attributes["MixinConfigs"] = "${Properties.MOD_ID}.mixins.json,${Properties.MOD_ID}.forge.mixins.json,tmcrashes.mixins.json,custommainmenu.mixins.json,changefix.mixins.json,oldids.mixins.json"
        }
    }
}
