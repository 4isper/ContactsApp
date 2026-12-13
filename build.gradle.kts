// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.metro) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.kover)
    jacoco
}

subprojects {
    plugins.withId("dev.detekt") {
        extensions.configure<dev.detekt.gradle.extensions.DetektExtension> {
            config.setFrom(rootProject.file("config/detekt/detekt.yml"))
            buildUponDefaultConfig.set(true)
            parallel.set(true)
        }
    }
}

val checkArchitecture =
    tasks.register("checkArchitecture") {
        group = "verification"
        description = "Checks that module dependency boundaries are not violated by imports."

        doLast {
            val forbiddenImports =
                mapOf(
                    "domain/src/main" to
                        listOf(
                            "android.",
                            "androidx.",
                            "com.m4isper.contactsapp.data.",
                            "com.m4isper.contactsapp.presentation.",
                            "com.m4isper.contactsapp.di.",
                            "dev.zacsweers.metro.",
                            "dev.zacsweers.metrox.",
                        ),
                    "data/src/main" to
                        listOf(
                            "com.m4isper.contactsapp.presentation.",
                            "com.m4isper.contactsapp.di.",
                        ),
                    "app/src/main/java/com/m4isper/contactsapp/presentation" to
                        listOf(
                            "com.m4isper.contactsapp.data.",
                        ),
                )
            val violations = mutableListOf<String>()
            forbiddenImports.forEach { (sourceRoot, prefixes) ->
                val root = rootProject.file(sourceRoot)
                if (!root.exists()) return@forEach
                root.walkTopDown()
                    .filter { it.isFile && it.extension == "kt" }
                    .forEach { file ->
                        file.useLines { lines ->
                            lines.forEachIndexed { index, line ->
                                val imported = line.trim().removePrefix("import ").trim()
                                if (line.trim().startsWith("import ") && prefixes.any(imported::startsWith)) {
                                    violations += "${file.relativeTo(rootDir)}:${index + 1}: $imported"
                                }
                            }
                        }
                    }
            }
            if (violations.isNotEmpty()) {
                throw GradleException(
                    "Architecture violations:\n${violations.joinToString("\n")}",
                )
            }
        }
    }

subprojects {
    tasks.configureEach {
        if (name == "check") {
            dependsOn(checkArchitecture)
            // Metro (1.5+) hidden-dependency checks: fail `check` when a module receives
            // Metro contribution hints from a dependency that is on the runtime classpath
            // but not the compile classpath. Main variants only; test variants share the
            // same component set.
            dependsOn(
                tasks.matching { task ->
                    task.name.startsWith("check") &&
                        task.name.endsWith("MetroHiddenDependencies") &&
                        !task.name.contains("Test")
                },
            )
        }
    }
}

dependencies {
    kover(project(":app"))
    kover(project(":domain"))
    kover(project(":data"))
}

/** Сгенерированный код, который в покрытии только шумит. */
val coverageExclusions =
    listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
    )

/**
 * Покрытие instrumented-тестов: JaCoCo снимает его на устройстве, Kover видит только JVM.
 * Execution data приходит из одного прогона (все модули живут в одном APK), а отчёт
 * объединяет классы app, data и domain — так UI и слой данных видны в одной цифре.
 *
 * Запуск (нагрузочный тест исключён, иначе его assumption учитывается как failure):
 * ./gradlew :app:createDebugAndroidTestCoverageReport instrumentedCoverageReport \
 *   -Pandroid.testInstrumentationRunnerArguments.notClass=com.m4isper.contactsapp.data.LargeListPerformanceTest
 */
tasks.register<JacocoReport>("instrumentedCoverageReport") {
    group = "verification"
    description = "Merged JaCoCo report for instrumented tests across app, data and domain."

    dependsOn(":app:createDebugAndroidTestCoverageReport")

    executionData.setFrom(
        fileTree(rootDir) {
            include("app/build/outputs/code_coverage/debugAndroidTest/connected/**/*.ec")
        },
    )
    classDirectories.setFrom(
        files(
            fileTree("app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes") {
                exclude(*coverageExclusions.toTypedArray())
            },
            fileTree("data/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes") {
                exclude(*coverageExclusions.toTypedArray())
            },
            fileTree("domain/build/classes/kotlin/main") { exclude(*coverageExclusions.toTypedArray()) },
        ),
    )
    sourceDirectories.setFrom(
        files(
            "app/src/main/java",
            "data/src/main/java",
            "domain/src/main/java",
        ),
    )

    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/coverage/instrumented"))
        xml.outputLocation.set(layout.buildDirectory.file("reports/coverage/instrumented/report.xml"))
    }
}
