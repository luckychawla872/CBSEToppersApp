plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.cbsetoppers"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.cbsetoppers"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("keystore/keystore.p12")
            storePassword = ">{l+R:H)UKaH;^cZCClZWD@BZi+4;]Ec4*j(3N@#>-8zK2dnDJh>LiA3V>9?wd.r"
            keyAlias = "lucky_it_solutions_key"
            keyPassword = ">{l+R:H)UKaH;^cZCClZWD@BZi+4;]Ec4*j(3N@#>-8zK2dnDJh>LiA3V>9?wd.r"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    applicationVariants.all {
        val variantName = name
        val variant = this
        outputs.all {
            val outputImpl = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            outputImpl.outputFileName = "CBSE T0PPERS (#$variantName).apk"
        }
        
        variant.assembleProvider.configure {
            doLast {
                variant.outputs.forEach { output ->
                    val apkFile = output.outputFile
                    val destinationDir = file("${project.rootDir}")
                    if (!destinationDir.exists()) destinationDir.mkdirs()
                    
                    val destFile = file("$destinationDir/${apkFile.name}")
                    apkFile.copyTo(destFile, overwrite = true)
                    
                    // Clean up the nested gradle output directories
                    val oldDir = apkFile.parentFile
                    if (oldDir.exists() && (oldDir.name == "debug" || oldDir.name == "release")) {
                        oldDir.deleteRecursively()
                    }
                }
            }
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Jetpack Compose M3
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-text-google-fonts:1.6.1")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")



    // Coil for images
    implementation("io.coil-kt:coil-compose:2.5.0")

    // Lifecycle ViewModel Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
