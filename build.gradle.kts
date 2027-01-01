plugins {
    id("dev.architectury.loom") version "1.11-SNAPSHOT"
}

val loader = property("loom.platform").toString()
val mcVersion = property("vers.mcVersion").toString()
val javaVersion = property("java_version").toString().toInt()
val modId = property("mod.id").toString()
val modVersion = property("mod.version").toString()

group = property("mod.group").toString()
version = "$modVersion+$mcVersion"
base.archivesName.set("$modId-$loader-$mcVersion")

stonecutter {
    constants["forge"] = true
    constants["neoforge"] = false
}

loom {
    silentMojangMappingsLicense()
    mixin {
        defaultRefmapName = "$modId.refmap.json"
    }
    if (loader == "forge") {
        forge {
            mixinConfig("$modId.mixins.json")
        }
    }
    if (stonecutter.current.isActive) {
        runConfigs.all {
            ideConfigGenerated(true)
            runDir("../../run")
        }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net/")
    maven("https://www.cursemaven.com")
    maven("https://maven.pkg.github.com/P3pp3rF1y/SophisticatedCore")
}

val qshopJar = file((findProperty("qshop_jar_1201") ?: property("qshop_jar")).toString())
val sellboxJar = file((findProperty("sellbox_jar_1201") ?: property("sellbox_jar")).toString())

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(loom.officialMojangMappings())
    "forge"("net.minecraftforge:forge:$mcVersion-${property("vers.deps.fml")}")

    modCompileOnly(files(qshopJar))
    modCompileOnly(files(sellboxJar))
    modCompileOnly("curse.maven:sophisticated-backpacks-422301:8687830")
    modCompileOnly("curse.maven:sophisticated-core-618298:8705513")

    compileOnly("org.spongepowered:mixin:0.8.5")
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

tasks {
    configureEach {
        if (name == "createMinecraftArtifacts") {
            dependsOn("stonecutterGenerate")
        }
    }
    processResources {
        val props = mapOf(
            "version" to project.property("mod.version"),
        )
        inputs.properties(props)
        filesMatching("META-INF/mods.toml") { expand(props) }
    }
    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(javaVersion)
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}
