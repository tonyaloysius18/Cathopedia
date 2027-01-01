import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // SQLDelight's native-driver links sqlite3 symbols at Kotlin/Native compile
            // time but doesn't embed the system library reference; without this the Xcode
            // link step fails with "symbol(s) not found for architecture arm64".
            linkerOpts.add("-lsqlite3")
        }
    }

    // The simulator test program is linked by Gradle alone, without Xcode's Firebase packages
    // or its sqlite3 setting. See tools/ios_test_stubs/build.sh.
    iosSimulatorArm64().binaries.getTest("DEBUG").linkerOpts(
        "-lsqlite3",
        "-F${layout.buildDirectory.dir("iosTestStubs").get().asFile.absolutePath}",
    )

    androidLibrary {
        namespace = "com.ynotlabs.cathopedia.shared"
        compileSdk = 36
        minSdk = 26

        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }

        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
            implementation(libs.compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.backhandler)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.io.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.sqldelight.coroutines.extensions)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.coil.compose)
            implementation(libs.peekaboo.image.picker)
            // Pilgrimage groups and public pilgrimages (Firebase project cathopedia-app)
            implementation(libs.firebase.auth)
            implementation(libs.firebase.firestore)
            implementation(libs.qrose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.sqldelight.android.driver)
            implementation(libs.requery.sqlite.android)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.auth.android)
            implementation(libs.firebase.firestore.android)
            implementation(libs.androidx.credentials)
            implementation(libs.androidx.credentials.play.services.auth)
            implementation(libs.googleid)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
            implementation(libs.ktor.client.darwin)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.ynotlabs.cathopedia.resources"
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

val iosTestStubs by tasks.registering(Exec::class) {
    description = "Builds empty Firebase frameworks that the iOS simulator tests link against."
    val script = rootProject.layout.projectDirectory.file("tools/ios_test_stubs/build.sh").asFile
    val output = layout.buildDirectory.dir("iosTestStubs")
    inputs.file(script)
    outputs.dir(output)
    commandLine(script.absolutePath, output.get().asFile.absolutePath)
}
tasks.matching { it.name == "linkDebugTestIosSimulatorArm64" }.configureEach { dependsOn(iosTestStubs) }

sqldelight {
    databases {
        create("CathopediaDatabase") {
            packageName.set("com.ynotlabs.cathopedia.db")
            dialect(libs.sqldelight.dialect)
        }
    }
}

// Prayers are the one content type with hand-authored text quoted from
// specific public-domain editions rather than model-drafted prose (see
// content/README.md's provenance note), so they get real validation before
// compileContent packs them in — a bad file here is a doctrinally/liturgically
// wrong prayer shipped to users, not just a typo. Lives in buildSrc (real
// kotlinx.serialization JSON parsing, real commonmark parsing) since `shared`
// has no JVM target compileContent's own script could otherwise call into.
val validatePrayerContent by tasks.registering {
    group = "content"
    description = "Validates /content/prayers/*.json; fails the build on any error. " +
        "Pass -PstrictPrayerValidation to also fail on unsourced (\"text\": {}) skeleton entries."

    val strict = project.hasProperty("strictPrayerValidation")
    val prayersDir = rootProject.layout.projectDirectory.dir("content/prayers").asFile

    inputs.dir(prayersDir)

    doLast {
        val issues = prayercontent.PrayerContentValidator(prayersDir).validate(strict)
        val errors = issues.filter { it.severity == prayercontent.Severity.ERROR }
        val warnings = issues.filter { it.severity == prayercontent.Severity.WARNING }

        warnings.forEach { logger.warn(it.toString()) }
        errors.forEach { logger.error(it.toString()) }

        if (errors.isNotEmpty()) {
            throw GradleException("${errors.size} prayer content validation error(s) — see above.")
        }
        logger.lifecycle(
            "Prayer content OK: ${warnings.size} warning(s), 0 errors" + if (strict) " (strict)" else "",
        )
    }
}

// Working checklist for filling in /content/prayers by hand — run with
// `./gradlew prayerCoverage --console=plain -q`.
val prayerCoverage by tasks.registering {
    group = "content"
    description = "Prints a slug × language coverage table for /content/prayers."

    val prayersDir = rootProject.layout.projectDirectory.dir("content/prayers").asFile

    doLast {
        prayercontent.PrayerCoverageReport(prayersDir).print { logger.lifecycle(it) }
    }
}

// --- Wikisource text importer (task 3b) --------------------------------
// Opt-in only: needs network access, the app and every other build task do
// not. Never add these as a dependency of compileContent, prayerCoverage,
// validatePrayerContent, or any *Resources task. CI must not invoke them.
// See cathopedia-task-3b-importer.md.

fun categoryLookup(prayersDir: java.io.File): (String) -> String? {
    val byId = prayersDir.listFiles { f -> f.isFile && f.extension == "json" }
        ?.associate { f ->
            val parsed = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
                .decodeFromString(prayercontent.PrayerContentFile.serializer(), f.readText())
            parsed.id to parsed.category
        }
        .orEmpty()
    return { slug -> byId[slug] }
}

val importPrayerTexts by tasks.registering {
    notCompatibleWithConfigurationCache("network I/O and ad-hoc content-directory writes; opt-in dev task only")
    group = "content"
    description = "Opt-in: fetches prayer text from Wikisource per content/sources/wikisource-map.json " +
        "and writes it into content/prayers/*.json. Needs network access. Never runs as part of a normal " +
        "build or in CI. Pass -PrefreshWikisource to bypass the fetch cache."

    val refresh = project.hasProperty("refreshWikisource")
    val prayersDir = rootProject.layout.projectDirectory.dir("content/prayers").asFile
    val sourceMapFile = rootProject.layout.projectDirectory.file("content/sources/wikisource-map.json").asFile
    val cacheDir = rootProject.layout.projectDirectory.dir("content/sources/fetched").asFile

    doLast {
        val client = prayerimport.MediaWikiClient(cacheDir = cacheDir, refresh = refresh)
        val importer = prayerimport.PrayerTextImporter(prayersDir = prayersDir, sourceMapFile = sourceMapFile, client = client)
        val results = importer.run(write = true)
        prayerimport.ImportReport.print(results, categoryLookup(prayersDir)) { logger.lifecycle(it) }
    }
}

val verifyPrayerImport by tasks.registering {
    notCompatibleWithConfigurationCache("network I/O and ad-hoc content-directory writes; opt-in dev task only")
    group = "content"
    description = "Opt-in: runs the Wikisource importer against sign-of-the-cross, anima-christi and " +
        "salve-regina only, and diffs the result character-by-character against the already-committed " +
        "hand-sourced text, without writing anything. Needs network access."

    val refresh = project.hasProperty("refreshWikisource")
    val prayersDir = rootProject.layout.projectDirectory.dir("content/prayers").asFile
    val sourceMapFile = rootProject.layout.projectDirectory.file("content/sources/wikisource-map.json").asFile
    val cacheDir = rootProject.layout.projectDirectory.dir("content/sources/fetched").asFile

    doLast {
        val client = prayerimport.MediaWikiClient(cacheDir = cacheDir, refresh = refresh)
        val importer = prayerimport.PrayerTextImporter(prayersDir = prayersDir, sourceMapFile = sourceMapFile, client = client)
        val verifySlugs = setOf("sign-of-the-cross", "anima-christi", "salve-regina")

        val verifier = prayerimport.VerifyPrayerImport(prayersDir, importer)
        val outcomes = verifier.run(verifySlugs)

        for (outcome in outcomes) {
            when (outcome) {
                is prayerimport.VerifyOutcome.Match ->
                    logger.lifecycle("MATCH       ${outcome.slug}/${outcome.lang}")
                is prayerimport.VerifyOutcome.Differs -> {
                    logger.lifecycle("DIFFERS     ${outcome.slug}/${outcome.lang} — first mismatch at char ${outcome.diffAt}")
                    logger.lifecycle("  expected: …${outcome.expectedContext}…")
                    logger.lifecycle("  actual:   …${outcome.actualContext}…")
                }
                is prayerimport.VerifyOutcome.NotComparable ->
                    logger.lifecycle("SKIPPED     ${outcome.slug}/${outcome.lang} — ${outcome.reason}")
            }
        }

        val differs = outcomes.count { it is prayerimport.VerifyOutcome.Differs }
        val matches = outcomes.count { it is prayerimport.VerifyOutcome.Match }
        val skipped = outcomes.count { it is prayerimport.VerifyOutcome.NotComparable }
        logger.lifecycle("")
        logger.lifecycle("Summary: $matches match(es), $differs differ(s), $skipped skipped")
    }
}

val importReport by tasks.registering {
    notCompatibleWithConfigurationCache("network I/O and ad-hoc content-directory writes; opt-in dev task only")
    group = "content"
    description = "Opt-in: prints importer state (imported/manual/hand-sourced/no-map/failed) per " +
        "slug×language without writing to content/prayers. Still fetches per the same cache rules as " +
        "importPrayerTexts (network only for entries not already cached)."

    val prayersDir = rootProject.layout.projectDirectory.dir("content/prayers").asFile
    val sourceMapFile = rootProject.layout.projectDirectory.file("content/sources/wikisource-map.json").asFile
    val cacheDir = rootProject.layout.projectDirectory.dir("content/sources/fetched").asFile

    doLast {
        val client = prayerimport.MediaWikiClient(cacheDir = cacheDir, refresh = false)
        val importer = prayerimport.PrayerTextImporter(prayersDir = prayersDir, sourceMapFile = sourceMapFile, client = client)
        val results = importer.run(write = false)
        prayerimport.ImportReport.print(results, categoryLookup(prayersDir)) { logger.lifecycle(it) }
    }
}

// Content pipeline: /content is the human-edited source of truth (one JSON
// file per entity, see content/README.md). This task compiles it into the
// single bundle the app actually reads at runtime — every per-type file is
// already a valid standalone JSON object, so building the combined catalog
// is plain array/object assembly, no JSON parser needed at build time.
val compileContent by tasks.registering {
    group = "content"
    description = "Compiles /content into shared's bundled catalog.json resource."

    dependsOn(validatePrayerContent)

    val contentDir = rootProject.layout.projectDirectory.dir("content")
    val outputFile = layout.projectDirectory.file("src/commonMain/composeResources/files/content/catalog.json")

    inputs.dir(contentDir)
    outputs.file(outputFile)

    doLast {
        val contentTypes = listOf("saints", "popes", "apostles", "churches", "apparitions", "miracles", "feasts", "prayers", "mysteries", "documents")

        fun collectArray(typeDir: String): String {
            val dir = contentDir.dir(typeDir).asFile
            val files = dir.takeIf { it.exists() }
                ?.listFiles { f -> f.isFile && f.extension == "json" }
                ?.sortedBy { it.name }
                .orEmpty()
            return files.joinToString(separator = ",\n", prefix = "[\n", postfix = "\n]") { it.readText().trim() }
        }

        val relationsFile = contentDir.file("relations.json").asFile
        val relationsJson = if (relationsFile.exists()) relationsFile.readText().trim() else "[]"

        val catalog = buildString {
            append("{\n")
            contentTypes.forEach { type -> append("\"$type\": ${collectArray(type)},\n") }
            append("\"relations\": $relationsJson,\n")
            append("\"hubs\": ${collectArray("hubs")},\n")
            append("\"hubStrings\": ${collectArray("strings")}\n")
            append("}\n")
        }

        val out = outputFile.asFile
        out.parentFile.mkdirs()
        out.writeText(catalog)
    }
}

// Every task that reads from composeResources (one family per target: common/
// android/ios…) needs the compiled catalog in place first, or Gradle's task
// validation fails the build on an undeclared-dependency race. Broad name
// match rather than an exhaustive list, since Compose Resources' internal
// task set has changed across versions and will again.
// ICEL's 2010 Missal texts (dialogues and people's parts) may not be published until ICEL's
// letter of permission arrives (see content/icel/README.md). The source is git-ignored; this task
// copies it into the bundled resources for debug builds only and removes it for any release build.
val syncIcelDraft by tasks.registering {
    group = "content"
    description = "Copies the local ICEL draft texts into resources for debug builds only."
    val source = rootProject.layout.projectDirectory.dir("content/icel").asFile
    val target = layout.projectDirectory.dir("src/commonMain/composeResources/files/content/ordo/icel").asFile
    val release = gradle.startParameter.taskNames.any { it.contains("Release", ignoreCase = true) } ||
        System.getenv("CONFIGURATION")?.equals("Release", ignoreCase = true) == true
    outputs.upToDateWhen { false }
    val buildDir = layout.buildDirectory.get().asFile
    doLast {
        target.deleteRecursively()
        // Compose's resource copy tasks only add files, so a copy left by an earlier debug build
        // would ride into a release. Remove every copy under build/ before a release.
        if (release) {
            buildDir.walkTopDown().filter { it.isDirectory && it.name == "icel" && it.parentFile?.name == "ordo" }
                .toList().forEach { it.deleteRecursively() }
        }
        if (!release && source.isDirectory) {
            source.listFiles { f -> f.isFile && f.extension == "json" }?.forEach { it.copyTo(target.resolve(it.name), overwrite = true) }
        }
    }
}

tasks.matching { it.name.contains("Resources") }.configureEach {
    if (name != compileContent.name) dependsOn(compileContent)
    if (name != syncIcelDraft.name) dependsOn(syncIcelDraft)
}
