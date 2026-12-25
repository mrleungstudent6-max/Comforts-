plugins {
    java
    idea
    id("net.neoforged.moddev") version "2.0.151" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
}

subprojects {
    // We can't add this plugin to the ZC build.gradle
    if (project.projectDir.parent == rootProject.file("ZenCode").absolutePath) {
        apply(plugin = "crafttweaker.zencode-conventions")
    }
}
