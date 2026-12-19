plugins {
    alias(libs.plugins.keelim.android.application)
    alias(libs.plugins.keelim.android.secrets)
    alias(libs.plugins.keelim.android.application.compose)
    alias(libs.plugins.keelim.android.application.jacoco)
    alias(libs.plugins.keelim.android.hilt)
}

secrets {
    defaultPropertiesFileName = "local.defaults.properties"
}

android {
    namespace = "com.keelim.nandadiagnosis"

    defaultConfig {
        applicationId = "com.keelim.nandadiagnosis"
        val releaseVersion = "${libs.versions.versionCode.get()}${libs.versions.nandaVersionCodeSuffix.get()}"
        versionName = releaseVersion
        versionCode = releaseVersion.toInt()
    }
}


dependencies {
    implementation(projects.core.authentication)
    implementation(projects.core.common)
    implementation(projects.core.component)
    implementation(projects.core.data.dataImpl)
    implementation(projects.core.domain)
    implementation(projects.core.navigation)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.navigationSuite)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.fragment.ktx)
    implementation(libs.ads.mobile.sdk)

    debugImplementation(libs.leakcanary)

    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(projects.core.testing)
}
