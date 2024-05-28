@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

val kotlinRepoUrl: String? = providers.gradleProperty("kotlin_repo_url").orNull
val kotlinLanguageVersionOverride = providers.gradleProperty("kotlin_language_version")
    .map(org.jetbrains.kotlin.gradle.dsl.KotlinVersion::fromVersion)
    .orNull
val kotlinApiVersionOverride = providers.gradleProperty("kotlin_api_version")
    .map(org.jetbrains.kotlin.gradle.dsl.KotlinVersion::fromVersion)
    .orNull
val kotlinAdditionalCliOptions = providers.gradleProperty("kotlin_additional_cli_options")
    .map { it.split(" ").filter { option -> option.isNotEmpty() } }
    .orNull

repositories {
    mavenCentral()
    kotlinRepoUrl?.also { maven(it) }
}

///////////////////////////////// COMPILER OPTIONS //////////////////////////////////////////////////
// The full list of Kotlin/Wasm compiler options:
// https://github.com/JetBrains/kotlin/blob/v2.5.0/compiler/arguments/src/org/jetbrains/kotlin/arguments/description/WasmCompilerArguments.kt
// With the standalone compiler installed, you can also print them with `kotlinc-wasm -X`.
//
// Uncomment one of the blocks below to change how exceptions are compiled:

// - turn off the Exception Handling proposal: `throw` becomes `unreachable`, which stops the execution of module
//tasks.withType<KotlinJsCompile>().configureEach {
//    compilerOptions.freeCompilerArgs.add("-Xwasm-use-traps-instead-of-exceptions")
//}

// - use the old version of the Exception Handling proposal
//tasks.withType<KotlinJsCompile>().configureEach {
//    compilerOptions.freeCompilerArgs.add("-Xwasm-use-new-exception-proposal=false")
//}

kotlin {
    wasmWasi {
        wasmtime()
        binaries.executable()

        compilations.configureEach {
            compileTaskProvider.configure {
                if (kotlinLanguageVersionOverride != null) {
                    compilerOptions {
                        languageVersion.set(kotlinLanguageVersionOverride)
                        logger.info("<KUP> ${this@configure.path} : set LV to $kotlinLanguageVersionOverride")
                    }
                }
                if (kotlinApiVersionOverride != null) {
                    compilerOptions {
                        apiVersion.set(kotlinApiVersionOverride)
                        logger.info("<KUP> ${this@configure.path} : set APIV to $kotlinApiVersionOverride")
                    }
                }
                if (kotlinAdditionalCliOptions != null) {
                    compilerOptions {
                        freeCompilerArgs.addAll(kotlinAdditionalCliOptions)
                        logger.info(
                            "<KUP> ${this@configure.path} : added ${
                                kotlinAdditionalCliOptions.joinToString(
                                    " "
                                )
                            }"
                        )
                    }
                }
                compilerOptions {
                    // output reported warnings even in the presence of reported errors
                    freeCompilerArgs.add("-Xreport-all-warnings")
                    logger.info("<KUP> ${this@configure.path} : added -Xreport-all-warnings")
                    // output kotlin.git-searchable names of reported diagnostics
                    freeCompilerArgs.add("-Xrender-internal-diagnostic-names")
                    logger.info("<KUP> ${this@configure.path} : added -Xrender-internal-diagnostic-names")
                }
            }
        }
    }

    sourceSets {
        wasmWasiTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
