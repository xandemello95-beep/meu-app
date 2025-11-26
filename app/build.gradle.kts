// O ficheiro build.gradle para o módulo de aplicação 'app'.
// ESTE FICHEIRO UTILIZA A SINTAXE KOTLIN SCRIPT (KTS).

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // O plugin de compilador do Compose é necessário para trabalhar com Jetpack Compose
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.myapplication"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.myapplication"
        // minSdk mantido em 26 conforme o contexto (minSdk 24 no Groovy, 26 aqui é mais robusto)
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    // Verifique se o compilador está compatível com sua versão do Android Studio
    composeOptions {
        // A versão do compilador deve ser compatível com a versão do Kotlin usada
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Dependências Padrão do Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.1")

    // Configuração do Compose Bill of Materials (BOM) - Centraliza as versões
    // Usando uma versão mais recente do BOM
    val composeBom = platform("androidx.compose:compose-bom:2023.10.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // Dependências do Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")

    // Dependência CRUCIAL: Material 3 (Obrigatório para TopAppBar, TopAppBarDefaults, etc.)
    implementation("androidx.compose.material3:material3")

    // Adicionado para garantir que todos os Icons.Filled.* e Icons.Extended.* estejam disponíveis.
    implementation("androidx.compose.material:material-icons-extended")

    // Dependências de Teste
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}