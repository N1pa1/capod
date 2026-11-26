package eu.darken.capod.common.debug

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import org.junit.jupiter.api.Test
import testhelpers.BaseTest
import java.io.File

class NoLoggingTest : BaseTest() {

    @Test
    fun `production sources contain no logging or reporting infrastructure`() {
        val sourceRoots = listOf("main", "debug", "foss", "gplay")
            .map { File("src/$it/java") }
            .filter { it.isDirectory }
        sourceRoots.shouldNotBeEmpty()
        val offenders = sourceRoots.flatMap { root ->
            root.walkTopDown()
                .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
                .filter { file ->
                    val source = file.readText()
                    forbiddenFragments.any(source::contains)
                }
                .map { it.path }
                .toList()
        }

        offenders.shouldBeEmpty()
    }

    companion object {
        private val forbiddenFragments = listOf(
            "eu.darken.capod.common.debug.logging",
            "eu.darken.capod.common.debug.autoreport",
            "android.util.Log",
            "printStackTrace(",
        )
    }
}
