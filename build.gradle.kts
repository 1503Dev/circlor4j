plugins {
	id("net.fabricmc.fabric-loom-remap")
	`maven-publish`
}

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("maven_group").get()

repositories {
	maven {
		url = uri("https://maven.minecraftforge.net/")
	}
	maven {
		url = uri("https://repo.spongepowered.org/maven")
	}
	maven {
		url = uri("https://maven.architectury.dev/")
	}
}

loom {
	runs { named("client") { runDir("run-1.21.1") } }

}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 21
	options.compilerArgs.addAll(listOf("-Xmaxerrs", "1000"))
}

sourceSets.main {
	java.srcDir("src/client/java")
	resources.srcDir("src/client/resources")
}

java {
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_21
	targetCompatibility = JavaVersion.VERSION_21
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}

	manifest {
		attributes(
			"Premain-Class" to "dev1503.circlor4j.Circlor4JavaAgent",
			"Agent-Class" to "dev1503.circlor4j.Circlor4JavaAgent"
		)
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
	}
}
