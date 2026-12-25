// EMULATOR ONLY. These apps use the package names of Instagram, YouTube and Chrome to test blocking.
// Never install them on a real phone.
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "dev.focus.fake"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "fake"
    }

    flavorDimensions += "app"
    productFlavors {
        create("instagram") { dimension = "app"; applicationId = "com.instagram.android" }
        create("youtube") { dimension = "app"; applicationId = "com.google.android.youtube" }
        create("chrome") { dimension = "app"; applicationId = "com.android.chrome" }
    }
}

androidComponents {
    // No release build exists, so nothing here can be mistaken for something to ship.
    beforeVariants(selector().withBuildType("release")) { it.enable = false }
}
