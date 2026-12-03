plugins {
    java
}

version = "1.0.2"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    compileOnly("org.joml:joml:1.10.9")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}
