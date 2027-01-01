plugins {
    id("java-library")
    id("net.neoforged.moddev") version "2.0.146"
}

val minecraftVersion = property("deps.minecraft").toString()
val targetNeoForgeVersion = property("deps.neoforge").toString()
val javaVersion = property("java_version").toString().toInt()
val modId = property("mod.id").toString()
val modVersion = property("mod.version").toString()

group = property("mod.group").toString()
version = "$modVersion+$minecraftVersion"
base.archivesName.set("$modId-neoforge-$minecraftVersion")

stonecutter {
    constants["forge"] = false
    constants["neoforge"] = true
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
}

repositories {
    mavenCentral()
    maven("https://maven.neoforged.net/releases/")
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

val nodeSuffix = minecraftVersion.replace(".", "")
val qshopJar = file((findProperty("qshop_jar_$nodeSuffix") ?: property("qshop_jar")).toString())
val sellboxJar = file((findProperty("sellbox_jar_$nodeSuffix") ?: property("sellbox_jar")).toString())

dependencies {
    compileOnly(files(qshopJar))
    compileOnly(files(sellboxJar))
    compileOnly("maven.modrinth:sophisticated-core:${property("sophisticated_core_version")}")
    compileOnly("maven.modrinth:sophisticated-backpacks:${property("sophisticated_backpacks_version")}")
}

neoForge {
    version = targetNeoForgeVersion

    runs {
        register("client") { client() }
        register("server") { server() }
    }

    mods {
        register(modId) { sourceSet(sourceSets.main.get()) }
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(javaVersion)
        dependsOn("stonecutterGenerate")
    }
    processResources {
        val props = mapOf(
            "mod_id" to project.property("mod.id"),
            "mod_version" to project.property("mod.version"),
            "mod_name" to project.property("mod.name"),
            "mod_authors" to project.property("mod.authors"),
            "mod_description" to project.property("mod.description"),
            "loader_version_range" to project.property("vers.loaderRange").toString(),
            "neo_version_range" to "[${project.property("deps.neoforge")},)",
            "minecraft_version_range" to project.property("vers.minecraftRange").toString(),
            "qshop_version_range" to project.property("qshop_version_range").toString(),
            "sellbox_version_range" to project.property("sellbox_version_range").toString(),
            "backpacks_version_range" to project.property("backpacks_version_range").toString(),
            "core_version_range" to project.property("core_version_range").toString(),
        )
        inputs.properties(props)
        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
    }
}
