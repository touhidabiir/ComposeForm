plugins {
    id("composeform.android.library")
    id("composeform.hilt")
}

android {
    namespace = "com.touhid.composeform.network.mock"
}

// Mocked backend responses, kept out of :core:network so a build that doesn't want them leaves
// them out entirely: only :app depends on this module, and only for its mock flavor
// (mockImplementation in app/build.gradle.kts), so no sit, uat or prod APK contains this code.
dependencies {
    // For the @MockInterceptor qualifier this module provides its interceptor under.
    implementation(project(":core:network"))
    implementation(libs.squareup.okhttp)
}
