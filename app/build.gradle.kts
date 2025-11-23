//import gradle.kotlin.dsl.accessors

plugins {
    // Apply the shared build logic from a convention plugin.
    // The shared code is located in `buildSrc/src/main/kotlin/kotlin-jvm.gradle.kts`.
    id("buildsrc.convention.kotlin-jvm")
    id("org.jetbrains.kotlinx.benchmark") version "0.4.14"
    kotlin("plugin.allopen") version "2.0.20"

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

dependencies {
    // Project "app" depends on project "utils". (Project paths are separated with ":", so ":utils" refers to the top-level "utils" project.)
    implementation(project(":utils"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    implementation("org.jetbrains.kotlinx:kotlinx-benchmark-runtime:0.4.14")

    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
}

allOpen {
    annotation("org.openjdk.jmh.annotations.State")
}

//sourceSets.configureEach {
//    java.setSrcDirs(listOf("$name/src"))
//    resources.setSrcDirs(listOf("$name/resources"))
//}

benchmark {
    targets {
        register("main")
    }

    configurations {

        named("main") {
            reportFormat = "json"
            warmups = 3
            iterations = 5
            iterationTime = 300
            iterationTimeUnit = "ms"
        }
    }
}
application {
    // Define the Fully Qualified Name for the application main class
    // (Note that Kotlin compiles `App.kt` to a class with FQN `com.example.app.AppKt`.)
    mainClass = "org.example.app.AppKt"
}
