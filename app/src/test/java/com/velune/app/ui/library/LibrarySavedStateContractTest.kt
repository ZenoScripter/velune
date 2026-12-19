package com.velune.app.ui.library

import java.nio.file.Files
import java.nio.file.Path
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibrarySavedStateContractTest {
    private val source: String by lazy {
        Files.readString(
            listOf(
                "app/src/main/java/com/velune/app/ui/library/VeluneLibraryScreen.kt",
                "src/main/java/com/velune/app/ui/library/VeluneLibraryScreen.kt"
            ).map(Path::of).firstOrNull(Files::exists) ?: error("VeluneLibraryScreen.kt not found")
        )
    }

    @Test
    fun `skin dispatcher keeps a fixed saved state layout before its early returns`() {
        val dispatcher = functionBody("internal fun VeluneLibraryScreen(")

        val saveables = Regex("""\brememberSaveable\b""").findAll(dispatcher).map { it.range.first }.toList()
        val firstSkinBranch = dispatcher.indexOf("if (com.velune.app.ui.theme.VeluneIsAtelier")
        assertEquals(3, saveables.size)
        assertTrue(firstSkinBranch > 0)
        assertTrue(saveables.all { it < firstSkinBranch })
        assertFalse(dispatcher.contains("rememberLauncherForActivityResult"))
        assertFalse(dispatcher.contains("rememberOfflineDeleteHandler"))
        assertTrue(dispatcher.trimEnd().removeSuffix("}").trimEnd().endsWith(")"))
        assertTrue(dispatcher.contains("VeluneLibraryBrowseScreen("))
    }

    @Test
    fun `library catalog is never built during composition`() {
        val dispatcher = functionBody("internal fun VeluneLibraryScreen(")

        assertTrue(dispatcher.contains("viewModel.browse.collectAsStateWithLifecycle()"))
        assertFalse(dispatcher.contains("buildSnapshot("))
        assertFalse(dispatcher.contains("buildLibraryCatalog("))
        assertTrue(dispatcher.contains("LibraryCatalogLoading()"))
    }

    @Test
    fun `browse screen owns its launchers and never returns early`() {
        val browse = functionBody("private fun VeluneLibraryBrowseScreen(")

        assertTrue(browse.contains("rememberOfflineDeleteHandler(viewModel)"))
        assertFalse(Regex("""(?m)^    return\b""").containsMatchIn(browse))
    }

    private fun functionBody(signature: String): String {
        val start = source.indexOf(signature)
        require(start >= 0) { "$signature not found" }
        val bodyStart = source.indexOf("\n) {", start) + 3
        require(bodyStart > start + 3) { "$signature body not found" }
        var depth = 0
        for (index in bodyStart until source.length) {
            when (source[index]) {
                '{' -> depth += 1
                '}' -> {
                    depth -= 1
                    if (depth == 0) return source.substring(bodyStart, index + 1)
                }
            }
        }
        error("$signature body is not balanced")
    }
}
