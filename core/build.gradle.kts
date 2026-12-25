plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(libs.junit)
}

// Lets `./gradlew testDebugUnitTest` run the rules together with the app tests.
tasks.register("testDebugUnitTest") {
    dependsOn("test")
}
