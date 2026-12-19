import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "1.9.24"
    id("org.jetbrains.compose") version "1.6.11"
}

group = "com.salyasumukogullari.odakcpt"
version = "1.0.0"

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.8.1")
    implementation("com.github.librepdf:openpdf:1.3.43")
    implementation("org.json:json:20240303")
}

compose.desktop {
    application {
        mainClass = "com.salyasumukogullari.odakcpt.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "Odak-CPT"
            packageVersion = "1.0.0"
            description = "Salyasümükogullari Studio — Odak-CPT Masaustu Dikkat ve Odak Testi"
            vendor = "Salyasumukogullari Studio"
            copyright = "Copyright (c) 2026 Salyasumukogullari Studio. Tum haklari saklidir."
            includeAllModules = false
            modules(
                "java.desktop",
                "java.net.http",
                "jdk.crypto.ec",
                "java.logging",
                "java.naming"
            )
            windows {
                iconFile.set(project.file("src/main/resources/images/odak_cpt.ico"))
                menu = true
                menuGroup = "Salyasumukogullari Studio"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "7a5d2e90-4c8f-4b11-9d2e-631f80a1c001"
            }
        }
    }
}
