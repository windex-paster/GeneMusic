// The Deezer source module: search and play Deezer with your own account (the ARL cookie), MP3 128/320 or FLAC
// depending on the plan; Deezer's striped Blowfish-CBC file is decrypted in the module. Written against :modules:api only.
plugins {
    alias(libs.plugins.kotlin.serialization)
    id("kotlin")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":modules:api"))
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}
