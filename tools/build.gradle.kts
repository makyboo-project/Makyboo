plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.serialization)
    application
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.projekt.makyboo.tools.MainKt")
}

dependencies {
    implementation(libs.ktx.serialization.json)
}