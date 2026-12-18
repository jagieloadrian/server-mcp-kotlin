import ch.qos.logback.classic.spi.LogbackServiceProvider
import ch.qos.logback.core.util.StatusPrinter
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class LogbackConfigTest {
    @Test
    @Suppress("DEPRECATION")
    fun `should print no logback status when logging starts`() {
        // given
        val printed = ByteArrayOutputStream()
        StatusPrinter.setPrintStream(PrintStream(printed))

        // when
        try {
            LogbackServiceProvider().initialize()
        } finally {
            StatusPrinter.setPrintStream(System.out)
        }

        // then
        printed.toString() shouldBe ""
    }
}
