package com.streamlah

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.*

internal fun adultType(type: String) = when (type.trim().lowercase()) {
    "nsfw", "nfsw", "adult", "18+", "+18", "xxx", "porn", "hentai" -> true
    else -> false
}

private val adultKeys = listOf("nsfw", "isNsfw", "isNSFW", "adult", "isAdult", "NSFW", "nfsw")

internal fun JsonObject.adultFlag() = adultKeys.any { key ->
    val value = (this[key] as? JsonPrimitive)?.contentOrNull?.trim()
    value == "1" || value.equals("true", ignoreCase = true)
}

// Some CloudStream lists use a single type or numeric flags. Decode entries independently
// so a malformed record cannot make the other extensions disappear.
internal fun Json.cloudPlugin(entry: JsonObject): PluginInfo? {
    val fields = entry.toMutableMap()
    fields["nsfw"] = JsonPrimitive(entry.adultFlag())
    val types = entry["tvTypes"]
    if (types is JsonPrimitive && types.isString) {
        fields["tvTypes"] = JsonArray(types.content.split(',').map { JsonPrimitive(it.trim()) })
    }
    return try {
        decodeFromJsonElement<PluginInfo>(JsonObject(fields))
    } catch (_: SerializationException) {
        null
    }
}

// CloudStream providers can return both MovieLoadResponse and TvSeriesLoadResponse
// under TvType.NSFW. Use the response shape for playback, keeping the plugin private.
internal fun JsonObject.cloudPlaybackType(fallback: String?): String? {
    val type = (this["type"] as? JsonPrimitive)?.contentOrNull ?: fallback
    if (type == null || !adultType(type)) return type
    return when {
        (this["episodes"] as? JsonArray).orEmpty().isNotEmpty() -> "TvSeries"
        (this["dataUrl"] as? JsonPrimitive)?.contentOrNull != null -> "Movie"
        else -> type
    }
}
