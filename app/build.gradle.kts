plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.cbse12.guide"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.cbse12.guide"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

// The app's content is generated from content/ and the cbse-class-12 skill.
val buildContent by tasks.registering(Exec::class) {
    description = "Generates app/src/main/assets/content from content/ and the skill data"
    workingDir = rootDir
    commandLine("python", "tools/build_content.py")
    inputs.dir(rootDir.resolve("content"))
    inputs.dir(rootDir.resolve(".claude/skills/cbse-class-12/data"))
    inputs.dir(rootDir.resolve(".claude/skills/cbse-class-12/references"))
    inputs.file(rootDir.resolve("tools/build_content.py"))
    outputs.dir(layout.projectDirectory.dir("src/main/assets/content"))
}
tasks.named("preBuild") { dependsOn(buildContent) }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
