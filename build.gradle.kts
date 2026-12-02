
plugins {
  java
  application
  id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "org.ceirosdev"
version = "1.0-SNAPSHOT"

repositories {
  mavenCentral()
}

java {
  toolchain {
    languageVersion.set(JavaLanguageVersion.of(26))
  }
}

tasks.withType<JavaCompile>().configureEach {
  options.encoding = "UTF-8"
}

application {
  mainModule.set("org.ceirosdev.pixelstock")
  mainClass.set("org.ceirosdev.pixelstock.Launcher")
}

javafx {
  version = "26.0.2"

  modules = listOf(
    "javafx.controls",
    "javafx.fxml"
  )
}

dependencies {
  // Pruebas unitarias
  testImplementation("org.junit.jupiter:junit-jupiter:5.12.1")
}

tasks.withType<Test>().configureEach {
  useJUnitPlatform()
}
