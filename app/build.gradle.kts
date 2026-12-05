import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "de.endzr.launcher"
    compileSdk = 35
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    defaultConfig {
        applicationId = "de.endzr.launcher"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += "arm64-v8a" }
    }
}


// Decode the compressed Endzr artwork into Android resources before preBuild.
val decodeEndzrLogo by tasks.registering {
    val encodedLogo = layout.projectDirectory.file("src/main/logo/endzr_logo.webp.b64")
    val decodedLogo = layout.buildDirectory.file("generated/endzrLogo/res/drawable-nodpi/endzr_logo.webp")
    inputs.file(encodedLogo)
    outputs.file(decodedLogo)
    doLast {
        val output = decodedLogo.get().asFile
        output.parentFile.mkdirs()
        output.writeBytes(Base64.getDecoder().decode(encodedLogo.asFile.readText().trim()))
    }
}
android.sourceSets.getByName("main").res.srcDir(layout.buildDirectory.dir("generated/endzrLogo/res"))
tasks.named("preBuild").configure { dependsOn(decodeEndzrLogo) }
