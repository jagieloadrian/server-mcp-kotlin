import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.plugins.sse.SSE
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import io.modelcontextprotocol.kotlin.sdk.ExperimentalMcpApi
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.client.mcpStreamableHttp
import io.modelcontextprotocol.kotlin.sdk.testing.ChannelTransport
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val KOTLIN_STANDARD = "kotlin"
private const val KOTLIN_TEXT = "# Kotlin\nPrefer val over var"
private const val ALLOWED_HOST = "localhost"

class StandardsServerTest {
    @TempDir
    lateinit var root: File

    @Nested
    inner class Tools {
        @Test
        fun `should tell client to read standards when client connects`() =
            mcpTest {
                // given
                val client = connectedClient()

                // when
                val result = client.serverInstructions

                // then
                result.orEmpty() shouldContain LIST_TOOL
            }

        @Test
        fun `should list standards when list tool is called`() =
            mcpTest {
                // given
                val client = connectedClient()

                // when
                val result = client.callTool(LIST_TOOL, emptyMap())

                // then
                result.text() shouldBe "- $KOTLIN_STANDARD: Kotlin"
            }

        @Test
        fun `should return standard content when get tool is called with existing name`() =
            mcpTest {
                // given
                val client = connectedClient()

                // when
                val result = client.callTool(GET_TOOL, mapOf(NAME_ARGUMENT to KOTLIN_STANDARD))

                // then
                result.text() shouldBe KOTLIN_TEXT
                result.isError shouldBe null
            }

        @Test
        fun `should return error listing available standards when get tool is called with unknown name`() =
            mcpTest {
                // given
                val client = connectedClient()

                // when
                val result = client.callTool(GET_TOOL, mapOf(NAME_ARGUMENT to "missing"))

                // then
                result.isError shouldBe true
                result.text() shouldContain "- $KOTLIN_STANDARD: Kotlin"
            }

        @Test
        fun `should return error when get tool is called without name`() =
            mcpTest {
                // given
                val client = connectedClient()

                // when
                val result = client.callTool(GET_TOOL, emptyMap())

                // then
                result.isError shouldBe true
                result.text() shouldContain "Available"
            }
    }

    @Nested
    inner class Http {
        @Test
        fun `should answer ok when liveness probe is called`() =
            testApplication {
                // given
                serveStandards()

                // when
                val result = client.get(LIVE_PATH)

                // then
                result.status shouldBe HttpStatusCode.OK
            }

        @Test
        fun `should answer ok when readiness probe is called`() =
            testApplication {
                // given
                serveStandards()

                // when
                val result = client.get(READY_PATH)

                // then
                result.status shouldBe HttpStatusCode.OK
            }

        @Test
        fun `should list standards when list tool is called over http`() =
            testApplication {
                // given
                serveStandards()
                val mcp =
                    createClient { install(SSE) }.mcpStreamableHttp(MCP_PATH) { header(HttpHeaders.Host, ALLOWED_HOST) }

                // when
                val result = mcp.callTool(LIST_TOOL, emptyMap())

                // then
                result.text() shouldContain "- $KOTLIN_STANDARD: Kotlin"
            }

        @Test
        fun `should reject mcp request when host is not allowed`() =
            testApplication {
                // given
                serveStandards()

                // when
                val result = client.post(MCP_PATH) { header(HttpHeaders.Host, "evil.example") }

                // then
                result.status shouldBe HttpStatusCode.Forbidden
            }
    }

    private fun standardsDir(): File =
        root.resolve("standards").apply {
            mkdirs()
            resolve("$KOTLIN_STANDARD.md").writeText(KOTLIN_TEXT)
        }

    private fun mcpTest(block: suspend CoroutineScope.() -> Unit) = runTest { withContext(Dispatchers.Default, block) }

    @OptIn(ExperimentalMcpApi::class)
    private suspend fun connectedClient(): Client {
        val transports = ChannelTransport.createLinkedPair()
        standardsServer(Standards(standardsDir())).createSession(transports.serverTransport)
        return Client(Implementation(name = "test", version = "1.0.0")).apply { connect(transports.clientTransport) }
    }

    private fun ApplicationTestBuilder.serveStandards() {
        application { standardsHttp(Standards(standardsDir()), listOf(ALLOWED_HOST)) }
    }
}

private fun CallToolResult.text() = content.filterIsInstance<TextContent>().joinToString("\n") { it.text }
