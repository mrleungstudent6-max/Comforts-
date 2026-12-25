buildscript {
    dependencies.add("classpath", "org.spongepowered:vanillagradle:0.2.1-20240507.024226-82")
}

plugins {
    `java-library`
    id("org.spongepowered.gradle.vanilla") version "0.2.1-20240507.024226-82"
}
val modVersion: String by project
val minecraftVersion: String by project
val commonRunsEnabled: String by project
val commonClientRunName: String? by project
val commonServerRunName: String? by project
val modId: String by project
val fileName: String by project

val baseArchiveName = "${fileName}-common-${minecraftVersion}"

version = modVersion
tasks.withType<JavaCompile> {
    source(project(":Crafttweaker_Annotations").sourceSets.main.get().allSource)
}

minecraft {
    version(minecraftVersion)
    accessWideners(project.file("src/main/resources/${modId}.accesswidener"))
    runs {
        if (commonRunsEnabled == "true") {
            client(commonClientRunName ?: "vanilla_client") {
                workingDirectory(project.file("run"))
            }
            server(commonServerRunName ?: "vanilla_server") {
                workingDirectory(project.file("run_server"))
            }
        }
    }
}

base {
    archivesName.set(baseArchiveName)
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.4")
    (project.ext["zenCodeDeps"] as Set<*>).forEach {
        implementation(project(it.toString()))
    }

    (project.ext["zenCodeTestDeps"] as Set<*>).forEach {
        gametestImplementation(project(it.toString()).dependencyProject.sourceSets.test.get().output)
    }
}



