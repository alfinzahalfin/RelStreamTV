package com.streamlah

import kotlin.test.*
import kotlinx.serialization.json.*

class AdultExtensionsTest {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }
    private fun obj(text: String) = json.parseToJsonElement(text).jsonObject

    @Test fun mixedCloudList() {
        val entries = json.parseToJsonElement("""[
            {"internalName":"invalid"},
            {"internalName":"a","url":"a.cs3","tvTypes":" Movie, NSFW "},
            {"internalName":"b","url":"b.cs3","nsfw":1},
            {"internalName":"c","url":"c.cs3","isNsfw":"true"},
            {"internalName":"d","url":"d.cs3","nsfw":"0","tvTypes":["Live"]}
        ]""").jsonArray
        val plugins = entries.mapNotNull { json.cloudPlugin(it.jsonObject) }
        assertEquals(listOf(true, true, true, false), plugins.map { it.forAdults })
        assertFalse(plugins.any { it.onlyAdults })
        assertEquals(listOf("Movie", "NSFW"), plugins.first().tvTypes)
    }

    @Test fun gizliKeyifPlaybackTypes() {
        val film = obj("""{"type":"NSFW","dataUrl":"opaque-provider-data","episodes":[]}""")
        assertEquals("Movie", film.cloudPlaybackType(null))
        assertEquals("TvSeries", obj("""{"episodes":[{"data":"episode-1"}]}""").cloudPlaybackType("NSFW"))
        assertEquals("Live", obj("""{"type":"Live","dataUrl":"live"}""").cloudPlaybackType("NSFW"))
    }

    @Test fun sourceFilters() {
        val s = Source("Example", "p", types = listOf(" nsfw "))
        assertEquals(listOf("Movies"), kindsOf(s))
        assertEquals(listOf(Purpose.Films), purposesOf(s.types))
        assertTrue(mayHave(s, true))
        val live = s.copy(types = listOf("Live", "NSFW"))
        assertEquals(listOf("Live"), kindsOf(live))
        assertFalse(mayHave(live, true))
    }

    @Test fun skyFlagsAndAliases() {
        val flagged = SkyParts.plugin(obj("""{"packageName":"p","url":"p.sky","categories":["Movie"],"isAdult":1}"""))!!
        assertTrue(flagged.forAdults)
        assertFalse(flagged.onlyAdults)
        assertEquals(listOf("NSFW"), SkyParts.kinds(listOf("18+", "NFSW", "Adult")))
        assertFalse(PluginInfo("p", url = "p.cs3", tvTypes = listOf("Movie")).forAdults)
    }

    @Test fun skyPlayback() {
        val info = SkyParts.plugin(obj("""{"packageName":"p","url":"p.sky","categories":["NSFW"]}"""))!!
        assertTrue(info.forAdults)
        val source = SkyParts.source(info, "p", obj("{}"))
        val title = Title("Example", "https://example.org/item", source.id)
        val item = obj("""{"type":"NSFW","streams":[{"url":"https://example.org/sample.mp4"}]}""")
        val details = SkyParts.details(item, title, source)
        assertEquals(title.url, details.movieData)
        assertEquals(item["streams"], SkyParts.ready(item, details.movieData)[title.url])
        val series = SkyParts.details(obj("""{"type":"NSFW","episodes":[{"url":"a"},{"url":"b"}]}"""), title, source)
        assertNull(series.movieData)
        assertEquals(listOf("a", "b"), series.episodes.map { it.data })
    }
}
