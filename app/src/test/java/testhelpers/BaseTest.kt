package testhelpers

import io.mockk.unmockkAll
import org.junit.jupiter.api.AfterAll

open class BaseTest {
    companion object {
        @JvmStatic
        @AfterAll
        fun onTestClassFinished() {
            unmockkAll()
        }
    }
}
