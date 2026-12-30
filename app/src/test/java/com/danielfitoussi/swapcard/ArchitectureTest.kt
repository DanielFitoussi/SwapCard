package com.danielfitoussi.swapcard

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private const val APP = "com.danielfitoussi.swapcard"
private const val MAIN = "src/main/java/com/danielfitoussi/swapcard"

/**
 * Checks the rules of docs/standards.md that show in import lines, file names and folders.
 * It reads text, so a fully qualified name or a use inside the same package is invisible to it.
 */
class ArchitectureTest {

    private val featurePackages = setOf(
        "auth", "createlisting", "editlisting", "feed", "listingdetails", "mylistings", "pickcard", "profile",
    )
    private val layers = setOf("domain", "data", "di", "listingform", "listingtext", "loading", "navigation", "ui")

    private class Source(val path: String, text: String) {
        val name = path.substringAfterLast('/')
        val layer = path.substringBefore('/', missingDelimiterValue = "")
        val packageName = text.lineSequence()
            .firstOrNull { it.startsWith("package ") }
            ?.removePrefix("package ")?.trim().orEmpty()
        val imports = text.lineSequence()
            .filter { it.startsWith("import ") }
            .map { it.removePrefix("import ").substringBefore(" as ").replace("`", "").trim() }
            .toList()
        val isViewModel = name.endsWith("ViewModel.kt")
        val isViewModelOrState = isViewModel || name.endsWith("UiState.kt")
    }

    // Unit tests run with the module folder (app/) as the working directory.
    private val sources: List<Source> = File(MAIN).walk()
        .filter { it.extension == "kt" }
        .map { Source(it.relativeTo(File(MAIN)).invariantSeparatorsPath, it.readText()) }
        .toList()

    @Test
    fun `the test finds the sources`() {
        assertTrue("No Kotlin files under $MAIN", sources.isNotEmpty())
    }

    @Test
    fun `imports are explicit, so the other checks can read them`() {
        forbid("Wildcard import", { true }) { it.endsWith(".*") }
    }

    @Test
    fun `A1 a ViewModel imports no Context, View, R or Compose type`() {
        forbid("A1", { it.isViewModel }) {
            it == "$APP.R" || it == "android.content.Context" || it == "android.app.Activity" ||
                it == "androidx.lifecycle.AndroidViewModel" ||
                it.startsWithAny("androidx.compose.", "android.view.", "androidx.activity.", "androidx.appcompat.")
        }
    }

    @Test
    fun `A3 no SharedFlow or Channel between a ViewModel and a screen`() {
        forbid("A3", { it.layer in featurePackages }) {
            it.startsWith("kotlinx.coroutines.channels.") ||
                it.startsWith("kotlinx.coroutines.flow.") &&
                it.substringAfterLast('.') in setOf("SharedFlow", "MutableSharedFlow", "asSharedFlow", "shareIn")
        }
    }

    @Test
    fun `A5 only data and di see data, and there is no Hilt or Koin`() {
        forbid("A5", { it.layer != "data" && it.layer != "di" }) { it.startsWith("$APP.data.") }
        forbid("A5", { true }) { it.startsWithAny("dagger.", "javax.inject.", "org.koin.") }
    }

    @Test
    fun `A6 no GlobalScope, runBlocking or raw Thread`() {
        forbid("A6", { true }) {
            it in setOf(
                "kotlinx.coroutines.GlobalScope",
                "kotlinx.coroutines.runBlocking",
                "java.lang.Thread",
                "kotlin.concurrent.thread",
            )
        }
    }

    @Test
    fun `A7 every file is in a known package`() {
        val wrong = sources.filter { source ->
            val known = source.layer in featurePackages || source.layer in layers || source.path == "MainActivity.kt"
            val folder = source.path.substringBeforeLast('/', missingDelimiterValue = "").replace('/', '.')
            val expected = if (folder.isEmpty()) APP else "$APP.$folder"
            !known || source.packageName != expected
        }.map { "${it.path} (package ${it.packageName})" }
        assertNone("A7", wrong)
    }

    // The "Never imports" column of docs/architecture.md.
    @Test
    fun `A7 no layer imports what it must not`() {
        val outside = arrayOf("com.google.firebase.", "io.ktor.", "$APP.data.", "$APP.di.")
        forbid("A7 screen", { it.layer in featurePackages && !it.isViewModelOrState }) {
            it.startsWithAny(*outside)
        }
        forbid("A7 ViewModel", { it.layer in featurePackages && it.isViewModelOrState }) {
            it.startsWithAny(*outside, "androidx.compose.", "android.view.", "$APP.listingform.") ||
                it == "android.content.Context"
        }
        forbid("A7 domain", { it.layer == "domain" }) {
            it.startsWithAny("android.", "androidx.", "com.google.firebase.", "io.ktor.") ||
                it.startsWith("$APP.") && !it.startsWith("$APP.domain.")
        }
        forbid("A7 data", { it.layer == "data" }) { it.startsWith("androidx.compose.") || it.isUiPackage() }
        forbid("A7 navigation", { it.layer == "navigation" }) { it.startsWith("$APP.data.") }
        forbid("A7 ui", { it.layer == "ui" }) {
            it.startsWithAny("$APP.domain.", "$APP.data.", "$APP.listingform.", "$APP.listingtext.") ||
                it.appPackage() in featurePackages
        }
        // Of the app, only domain/, ui/ and the string ids.
        forbid("A7 listingtext", { it.layer == "listingtext" }) {
            it.startsWithAny(*outside) ||
                it.startsWith("$APP.") && it != "$APP.R" && !it.startsWithAny("$APP.domain.", "$APP.ui.")
        }
        forbid("A7 loading", { it.layer == "loading" }) {
            it.startsWithAny("android.", "androidx.", "com.google.firebase.", "io.ktor.") ||
                it.startsWith("$APP.") && !it.startsWith("$APP.loading.")
        }
    }

    // So no screen, ViewModel or domain file sees how the data is stored.
    @Test
    fun `A7 only data and di import Room, SQLite or DataStore`() {
        forbid("A7 storage", { it.layer != "data" && it.layer != "di" }) {
            it.startsWithAny("androidx.room3.", "androidx.room.", "androidx.sqlite.", "androidx.datastore.")
        }
    }

    // Coil shows images and does nothing else (T5.3); di/ builds its loader.
    @Test
    fun `A7 only screens, ui and di import Coil`() {
        forbid("A7 Coil", { !it.isScreen() && it.layer != "ui" && it.layer != "di" }) { it.startsWith("coil3.") }
    }

    // Of the app, only domain/, listingtext/, ui/ and the string ids.
    @Test
    fun `A7 listingform imports only what a shared form needs`() {
        forbid("A7 listingform", { it.layer == "listingform" }) {
            val allowed = it.startsWithAny("$APP.domain.", "$APP.listingtext.", "$APP.ui.") || it == "$APP.R"
            it.startsWithAny("com.google.firebase.", "io.ktor.") ||
                it.startsWith("$APP.") && !allowed
        }
    }

    @Test
    fun `A7 only screens import listingform`() {
        forbid("A7 listingform user", { it.layer != "listingform" && !it.isScreen() }) {
            it.startsWith("$APP.listingform.")
        }
    }

    @Test
    fun `A7 only ViewModels and di import loading`() {
        forbid("A7 loading user", { it.layer != "loading" && it.layer != "di" && !it.isFeatureViewModel() }) {
            it.startsWith("$APP.loading.")
        }
    }

    @Test
    fun `A8 no collectAsState`() {
        forbid("A8", { true }) { it == "androidx.compose.runtime.collectAsState" }
    }

    @Test
    fun `K5 no JSON library but kotlinx serialization`() {
        forbid("K5", { true }) {
            it.startsWithAny("org.json.", "com.google.gson.", "com.squareup.moshi.", "com.fasterxml.jackson.")
        }
    }

    @Test
    fun `U4 no View, widget, AppCompat, Fragment or binding`() {
        forbid("U4", { true }) {
            it == "android.view.View" || it == "android.view.LayoutInflater" || it.startsWithAny(
                "android.widget.",
                "androidx.appcompat.",
                "androidx.fragment.",
                "androidx.databinding.",
                "androidx.viewbinding.",
                "$APP.databinding.",
            )
        }
    }

    @Test
    fun `U13 no Material 2`() {
        forbid("U13", { true }) { it.startsWith("androidx.compose.material.") }
    }

    // Back belongs to NavDisplay and the Navigator (docs/navigation.md section 4).
    @Test
    fun `Navigation no file handles Back itself`() {
        forbid("Navigation Back", { true }) {
            it == "androidx.activity.compose.BackHandler" || it == "androidx.activity.compose.PredictiveBackHandler"
        }
    }

    @Test
    fun `TC1 every ViewModel has a test`() {
        val tests = File("src/test").walk().map { it.name }.toSet()
        val untested = sources
            .filter { it.isViewModel && it.name.replace(".kt", "Test.kt") !in tests }
            .map { it.path }
        assertNone("TC1", untested)
    }

    private fun forbid(rule: String, applies: (Source) -> Boolean, isWrong: (String) -> Boolean) {
        val wrong = sources.filter(applies).flatMap { source ->
            source.imports.filter(isWrong).map { "${source.path} imports $it" }
        }
        assertNone(rule, wrong)
    }

    private fun assertNone(rule: String, wrong: List<String>) {
        assertTrue("$rule:\n${wrong.joinToString("\n")}", wrong.isEmpty())
    }

    private fun Source.isFeatureViewModel() = layer in featurePackages && isViewModel

    private fun Source.isScreen() = layer in featurePackages && !isViewModelOrState

    private fun String.startsWithAny(vararg prefixes: String) = prefixes.any { startsWith(it) }

    private fun String.appPackage() = if (startsWith("$APP.")) removePrefix("$APP.").substringBefore('.') else null

    private fun String.isUiPackage() =
        appPackage().let { it in featurePackages || it in setOf("listingform", "listingtext", "navigation", "ui") }
}
