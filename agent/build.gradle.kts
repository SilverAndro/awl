plugins {
    id("java")
}

group = "dev.silverandro.awl"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {

}

tasks {
    jar {
        manifest.attributes(
            "Agent-Class" to "dev.silverandro.awl.agent.AwlAgent",
            "Can-Redefine-Classes" to true,
            "Can-Retransform-Classes" to true
        )
    }
}