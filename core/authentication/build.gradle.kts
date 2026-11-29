plugins {
    alias(libs.plugins.keelim.android.library)
}

android {
    namespace = "com.keelim.authentication"
}

dependencies {
    api(projects.core.common)
    api(libs.fragment.ktx)
    implementation(libs.androidx.bio)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.runner.junit5)
}
