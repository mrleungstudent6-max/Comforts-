import com.blamejared.crafttweaker.gradle.Dependencies
import com.blamejared.crafttweaker.gradle.Properties
import com.blamejared.crafttweaker.gradle.Versions
import org.gradle.kotlin.dsl.publishing

plugins {
    id("com.blamejared.crafttweaker.default")
    id("com.blamejared.crafttweaker.loader")
    id("net.minecraftforge.gradle") version ("[6.0,6.2)")
    id("org.spongepowered.mixin") version ("0.7-SNAPSHOT")
}

mixin {
    add(sourceSets.main.get(), "${Properties.MOD_ID}.refmap.json")

    config("${Properties.MOD_ID}.mixins.json")
    config("${Properties.MOD_ID}.forge.mixins.json")
    config("tmcrashes.mixins.json")
    config("custommainmenu.mixins.json")
    config("changefix.mixins.json")
    config("oldids.mixins.json")
}

dependencies {
    "minecraft"("net.minecraftforge:forge:${Versions.MINECRAFT}-${Versions.FORGE}")
    compileOnly(project(":common"))
//    compileOnly(fg.deobf("mezz.jei:jei-${Versions.MINECRAFT}-common-api:${Versions.JEI}"))
//    compileOnly(fg.deobf("mezz.jei:jei-${Versions.MINECRAFT}-forge-api:${Versions.JEI}"))
//    localOnlyRuntime(fg.deobf("mezz.jei:jei-${Versions.MINECRAFT}-forge:${Versions.JEI}"))

    annotationProcessor("org.spongepowered:mixin:${Versions.MIXIN}-SNAPSHOT:processor")

    library("org.hamcrest:hamcrest:${Versions.HAMCREST}")
    library("org.junit.jupiter:junit-jupiter-engine:${Versions.JUPITER_ENGINE}")
    library("org.junit.jupiter:junit-jupiter-params:${Versions.JUPITER_ENGINE}")
    library("org.junit.platform:junit-platform-launcher:${Versions.JUNIT_PLATFORM_LAUNCHER}")
}

minecraft {
    mappings("official", Versions.MINECRAFT)
    accessTransformer(file("src/main/resources/META-INF/accesstransformer.cfg"))

    runs {
        all {
            lazyToken("minecraft_classpath") {
                configurations.library.get().copyRecursive().resolve()
                        .joinToString(File.pathSeparator) { it.absolutePath }

                configurations.gametestLibrary.get().copyRecursive().resolve()
                        .joinToString(File.pathSeparator) { it.absolutePath }
            }
        }
        create("client") {
            taskName("Client")
            workingDirectory(project.file("run"))
            ideaModule("${rootProject.name}.${project.name}.main")
            args("-mixin.config=${Properties.MOD_ID}.mixins.json", "-mixin.config=${Properties.MOD_ID}.forge.mixins.json")
            environment("crafttweaker.logger.forward_to_latest_log", "true")
            mods {
                create(Properties.MOD_ID) {
                    source(sourceSets.main.get())
                    source(project(":common").sourceSets.main.get())
                    Dependencies.ZENCODE.forEach {
                        source(project(it).sourceSets.main.get())
                    }
                }
            }
        }
        create("server") {
            taskName("Server")
            workingDirectory(project.file("run_server"))
            ideaModule("${rootProject.name}.${project.name}.main")
            args("-mixin.config=${Properties.MOD_ID}.mixins.json", "-mixin.config=${Properties.MOD_ID}.forge.mixins.json", "nogui")
            environment("crafttweaker.logger.forward_to_latest_log", "true")
            mods {
                create(Properties.MOD_ID) {
                    source(sourceSets.main.get())
                    source(project(":common").sourceSets.main.get())
                    Dependencies.ZENCODE.forEach {
                        source(project(it).sourceSets.main.get())
                    }
                }
            }
        }

        create("data") {
            taskName("Data")
            workingDirectory(project.file("run_game_test"))
            ideaModule("${rootProject.name}.${project.name}.main")
            args(
                    "--mod",
                    Properties.MOD_ID,
                    "--all",
                    "--output",
                    file("src/generated/resources/"),
                    "--existing",
                    file("src/main/resources/")
            )
            args("-mixin.config=${Properties.MOD_ID}.mixins.json", "-mixin.config=${Properties.MOD_ID}.forge.mixins.json")
            mods {
                create(Properties.MOD_ID) {
                    source(sourceSets.main.get())
                    source(project(":common").sourceSets.main.get())
                    Dependencies.ZENCODE.forEach {
                        source(project(it).sourceSets.main.get())
                    }
                }
            }
        }

        create("gameTestServer") {
            taskName("GameTest")
            workingDirectory(project.file("run_game_test"))
            ideaModule("${rootProject.name}.${project.name}.main")
            property("forge.enabledGameTestNamespaces", Properties.MOD_ID)
            args("-mixin.config=${Properties.MOD_ID}.mixins.json", "-mixin.config=${Properties.MOD_ID}.forge.mixins.json")
            mods {
                create(Properties.MOD_ID) {
                    source(sourceSets.main.get())
                    source(sourceSets.gametest.get())

                    source(project(":common").sourceSets.main.get())
                    source(project(":common").sourceSets.gametest.get())

                    Dependencies.ZENCODE.forEach {
                        source(project(it).sourceSets.main.get())
                    }
                    Dependencies.ZENCODE_TEST.forEach {
                        source(project(it).sourceSets.test.get())
                    }
                }
            }
        }
    }
}

sourceSets.configureEach {
    val dir = layout.buildDirectory.dir("sourcesSets/${this.name}")
    this.output.setResourcesDir(dir)
    this.java.destinationDirectory.set(dir)
}

publishing {
    publications {
        named("mavenJava", MavenPublication::class) {
            fg.component(this)
        }
    }
}



