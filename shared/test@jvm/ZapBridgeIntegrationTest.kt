package id.andreasmlbngaol.zap_a

import id.andreasmlbngaol.zap_a.data.EngineConfig
import id.andreasmlbngaol.zap_a.data.ZapRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ZapBridgeIntegrationTest {
    @Test
    fun loadsNativeEngineAndRoundTripsDemoChat() = runBlocking {
        val home = System.getProperty("user.home")
        val so = listOf(
            File(home, "Code/rust/zap-m3/target/release/libzapa_bridge.so"),
            File(home, "Code/rust/zap-m3/target/debug/libzapa_bridge.so"),
        ).firstOrNull { it.isFile }
        if (so == null) {
            println("Skipping integration test: libzapa_bridge.so not found")
            return@runBlocking
        }
        System.setProperty("zapa.native.path", so.absolutePath)

        ZapRepository(EngineConfig(demo = true)).use { repo ->
            repo.start()
            var waited = 0
            while (repo.state.value.revision == 0L && repo.startupError.value == null && waited < 50) {
                delay(100)
                waited++
            }
            assertNull(repo.startupError.value, "startupError must be null, got ${repo.startupError.value}")
            val initial = repo.state.value
            assertTrue(initial.demo, "expected demo=true")
            assertTrue(initial.linked, "expected linked=true")
            assertTrue(initial.chats.isNotEmpty(), "expected demo chats")

            val firstChat = initial.chats.first().id
            repo.openChat(firstChat)
            waited = 0
            while (repo.state.value.openChat?.chat?.id != firstChat && waited < 30) {
                delay(100)
                waited++
            }
            val opened = repo.state.value.openChat
            assertNotNull(opened, "openChat must load")
            assertTrue(opened.messages.isNotEmpty(), "chat must have messages")

            val text = "Test from *ZapA* Kotlin https://example.org"
            repo.sendText(firstChat, text)
            waited = 0
            while (repo.state.value.openChat?.messages?.none { it.text == text } != false && waited < 30) {
                delay(100)
                waited++
            }
            val msg = repo.state.value.openChat!!.messages.firstOrNull { it.text == text }
            assertNotNull(msg, "sent message must round-trip through Rust demo responder")
            assertTrue(msg.spans.any { it.bold && it.text == "ZapA" }, "expected bold ZapA span")
            assertTrue(msg.spans.any { it.link == "https://example.org" }, "expected clickable link span")
        }
    }
}
