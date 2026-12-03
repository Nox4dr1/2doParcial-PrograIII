plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP: genera el código de Room (DAO y base de datos) al compilar
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.upb.a2doparc"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.upb.a2doparc"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // MVVM: ViewModel dentro de Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Navegación entre Clima y Mascotas (barra inferior)
    implementation(libs.androidx.navigation.compose)
    // Retrofit + Gson: llamar a las 3 APIs y convertir el JSON en DTO
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    // Muestra en Logcat las peticiones y respuestas (ayuda a depurar)
    implementation(libs.okhttp.logging.interceptor)
    // Corrutinas: llamadas a internet sin congelar la pantalla
    implementation(libs.kotlinx.coroutines.android)
    // Room: base de datos local naturaleza.db (caché offline y favoritos)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // ML Kit: traduce inglés → español dentro del teléfono (descarga el modelo una vez y luego funciona sin internet)
    implementation(libs.mlkit.translate)
    testImplementation(libs.junit)
    // Pruebas de ViewModels con corrutinas (reemplaza Dispatchers.Main en la JVM)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}