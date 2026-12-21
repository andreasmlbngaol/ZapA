package id.andreasmlbngaol.zap_a

import id.andreasmlbngaol.zap_a.data.LinkStatusDto
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.theme.FontScalePreset
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ZapModelsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun decodesUnlinkedQrSnapshot() {
        val raw = """
            {
              "revision": 2,
              "demo": false,
              "linked": false,
              "linkStatus": {
                "type": "unlinked",
                "qrWidth": 21,
                "qrBits": "1010",
                "pairCode": "ABCD-1234",
                "pairingPhone": null
              },
              "chats": []
            }
        """.trimIndent()
        val snap = json.decodeFromString<ZapSnapshot>(raw)
        assertEquals(2L, snap.revision)
        val link = assertIs<LinkStatusDto.Unlinked>(snap.linkStatus)
        assertEquals(21, link.qrWidth)
        assertEquals("ABCD-1234", link.pairCode)
    }

    @Test
    fun decodesFormattedMessageSpans() {
        val raw = """
            {
              "revision": 5,
              "demo": true,
              "linked": true,
              "linkStatus": { "type": "connected" },
              "openChat": {
                "chat": { "id": "1@s.whatsapp.net", "name": "Ada" },
                "messages": [
                  {
                    "id": "m1",
                    "chat": "1@s.whatsapp.net",
                    "sender": "me",
                    "fromMe": true,
                    "text": "*Hi* https://example.com",
                    "spans": [
                      { "text": "Hi", "bold": true },
                      { "text": " " },
                      { "text": "https://example.com", "link": "https://example.com" }
                    ]
                  }
                ]
              }
            }
        """.trimIndent()
        val snap = json.decodeFromString<ZapSnapshot>(raw)
        assertTrue(snap.demo)
        val msg = snap.openChat!!.messages.single()
        assertTrue(msg.spans.any { it.bold && it.text == "Hi" })
        assertTrue(msg.spans.any { it.link == "https://example.com" })
    }

    @Test
    fun themeAndFontScalePresetsRoundTrip() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromName("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName(null))
        assertEquals(FontScalePreset.LARGE, FontScalePreset.fromName("LARGE"))
        assertEquals(FontScalePreset.NORMAL, FontScalePreset.fromName("unknown"))
    }
}
