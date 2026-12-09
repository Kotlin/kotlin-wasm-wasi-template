@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

repositories {
    mavenCentral()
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
    }

    sourceSets {
        wasmWasiTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
