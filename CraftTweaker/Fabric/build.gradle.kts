
plugins {
    id("fabric-loom") version "0.10-SNAPSHOT"
}

val modVersion: String by project
val minecraftVersion: String by project
val fabricVersion: String by project
val fabricLoaderVersion: String by project
val modId: String by project
val fileName: String by project

val baseArchiveName = "${fileName}-fabric-${minecraftVersion}"

version = modVersion
base {
    archivesName.set(baseArchiveName)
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
    minecraft("com.mojang:minecraft:${minecraftVersion}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${fabricLoaderVersion}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${fabricVersion}")
    implementation(project(":Common"))

    (project.ext["zenCodeDeps"] as Set<*>).forEach {
        implementation(project(it.toString()))
    }

    modCompileOnly("me.shedaniel:RoughlyEnoughItems-fabric:6.3.358")
    implementation("org.reflections:reflections:0.10.2")?.let { include(it) }
    implementation("org.javassist:javassist:3.28.0-GA")?.let { include(it) } // required for reflections


    modImplementation("com.faux.ingredientextension:IngredientExtensionAPI-fabric-1.17.1:1.0.0")
    modCompileOnly("com.terraformersmc:modmenu:2.0.17") { isTransitive = false }

}

loom {
    accessWidenerPath.set(project(":Common").file("src/main/resources/${modId}.accesswidener"))
    runs {
        named("client") {
            client()
            configName = "Fabric Client"
            ideConfigGenerated(true)
            runDir("run")
            programArg("--username=Dev")
        }
        named("server") {
            server()
            configName = "Fabric Server"
            ideConfigGenerated(true)
            runDir("run_server")
        }
        create("GameTest") {
            server()
            source(sourceSets.gametest.get())
            vmArgs("-Dfabric-api.gametest=1",
                "-Dfabric-api.gametest.report-file=${file("fabric-game-tests.html").path}")
            configName = "Fabric Game Test"
            ideConfigGenerated(true)
        }
    }
}




tasks.processResources {
    outputs.upToDateWhen { false }
    from(project(":Common").sourceSets.main.get().resources)
    dependsOn(":StdLibs:zipItUp")
    from(files(evaluationDependsOn(":StdLibs").tasks.getByName("zipItUp").outputs))

    inputs.property("version", project.version)

    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }

    filesMatching("*.mixins.json") {
        expand("refmap_target" to "$baseArchiveName-")
    }
}
tasks.withType<JavaCompile> {
    source(project(":Common").sourceSets.main.get().allSource)
    source(project(":Crafttweaker_Annotations").sourceSets.main.get().allSource)

    (project.ext["zenCodeDeps"] as Set<*>).forEach {
        source(project(it.toString()).sourceSets.main.get().allSource)
    }
}




