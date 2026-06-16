package com.badmanners.murglar.lib.musopen.api

import com.badmanners.murglar.lib.core.model.track.source.Bitrate
import com.badmanners.murglar.lib.core.model.track.source.Container
import com.badmanners.murglar.lib.core.model.track.source.Extension
import com.badmanners.murglar.lib.core.model.track.source.Source
import com.badmanners.murglar.lib.core.network.NetworkMiddleware
import com.badmanners.murglar.lib.core.network.NetworkRequest
import com.badmanners.murglar.lib.core.network.ResponseConverters
import com.badmanners.murglar.lib.musopen.model.MusopenComposer
import com.badmanners.murglar.lib.musopen.model.MusopenPeriod
import com.badmanners.murglar.lib.musopen.model.MusopenTrack

data class RecordingsPage(val tracks: List<MusopenTrack>, val nextCursor: String?)

class MusopenApi(private val network: NetworkMiddleware) {

    companion object {
        const val BASE = "https://api.musopen.org/v2"
        private const val UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
    }

    // Кэш: "baseUrl:page" -> полный URL следующей страницы
    private val cursorCache = mutableMapOf<String, String>()

    private suspend fun fetch(url: String): String {
        val req = NetworkRequest.Builder(url, "GET")
            .addHeader("User-Agent", UA)
            .addHeader("Accept", "application/json")
            .build()
        return network.execute(req, ResponseConverters.asString()).result
    }

    fun popularUrl() = "$BASE/recordings/?ordering=-popularity&limit=30"
    fun composerUrl(slug: String) = "$BASE/recordings/?composer=$slug&limit=30"
    fun periodUrl(slug: String) = "$BASE/recordings/?period=$slug&limit=30"
    fun searchUrl(q: String): String {
        val enc = java.net.URLEncoder.encode(q, "UTF-8")
        return "$BASE/recordings/?search=$enc&limit=30"
    }

    fun makeSource(id: String, url: String) = Source(
        id = id, url = url, tag = "MP3",
        extension = Extension.UNKNOWN, container = Container.PROGRESSIVE,
        bitrate = Bitrate.B_UNKNOWN
    )

    fun staticPeriods() = listOf(
        MusopenPeriod("period-medieval",          "medieval",          "🏰 Medieval"),
        MusopenPeriod("period-renaissance",       "renaissance",       "🎨 Renaissance"),
        MusopenPeriod("period-baroque",           "baroque",           "🎻 Baroque"),
        MusopenPeriod("period-classical",         "classical",         "🎼 Classical"),
        MusopenPeriod("period-romantic",          "romantic",          "❤️ Romantic"),
        MusopenPeriod("period-late-19th-century", "late-19th-century", "🌅 Late 19th Century"),
        MusopenPeriod("period-20th-century",      "20th-century",      "🎹 20th Century"),
        MusopenPeriod("period-contemporary",      "contemporary",      "🔬 Contemporary")
    )

    suspend fun fetchRecordings(baseUrl: String, page: Int = 0): RecordingsPage {
        val url = if (page <= 1) baseUrl
                  else cursorCache["$baseUrl:$page"] ?: baseUrl
        val json = fetch(url)
        val tracks = mutableListOf<MusopenTrack>()

        // Сохраняем "next" для следующей страницы
        val ni = json.indexOf("\"next\":")
        if (ni >= 0) {
            val vs = json.indexOf('"', ni + 7)
            if (vs >= 0 && json[vs] == '"') {
                val ve = json.indexOf('"', vs + 1)
                if (ve > vs) {
                    val nextUrl = json.substring(vs + 1, ve)
                    if (nextUrl.isNotBlank() && nextUrl != "null")
                        cursorCache["$baseUrl:${page + 1}"] = nextUrl
                }
            }
        }

        val ri = json.indexOf("\"results\":")
        if (ri < 0) return RecordingsPage(tracks, null)
        val arrStart = json.indexOf('[', ri)
        if (arrStart < 0) return RecordingsPage(tracks, null)

        var pos = arrStart + 1
        while (pos < json.length) {
            val objStart = json.indexOf('{', pos)
            if (objStart < 0) break
            val objEnd = findBrace(json, objStart)
            if (objEnd < 0) break
            val obj = json.substring(objStart, objEnd + 1)

            val id = jsonInt(obj, "id") ?: run { pos = objEnd + 1; continue }
            val title = jsonStr(obj, "title") ?: run { pos = objEnd + 1; continue }
            val fileUrl = jsonStr(obj, "fileurl") ?: run { pos = objEnd + 1; continue }
            val durationSec = jsonDouble(obj, "length") ?: 0.0
            val performer = subField(obj, "performer", "name") ?: ""
            val pieceTitle = subField(obj, "piece", "title") ?: ""
            val composerName = composerName(obj)
            val coverUrl = composerImage(obj)

            val nodeId = "track-$id"
            tracks += MusopenTrack(
                id            = nodeId,
                title         = title,
                composerName  = composerName,
                performer     = performer,
                pieceTitle    = pieceTitle,
                durationMs    = (durationSec * 1000).toLong(),
                smallCoverUrl = coverUrl.ifBlank { null },
                sources       = listOf(makeSource(nodeId, fileUrl)),
                serviceUrl    = "https://musopen.org/music/recordings/$id/"
            )
            pos = objEnd + 1
        }
        return RecordingsPage(tracks, null)
    }

    suspend fun fetchComposers(): List<MusopenComposer> {
        val json = fetch("$BASE/composers/?limit=200&ordering=last_name")
        val composers = mutableListOf<MusopenComposer>()
        val ri = json.indexOf("\"results\":")
        if (ri < 0) return composers
        val arrStart = json.indexOf('[', ri)
        if (arrStart < 0) return composers
        var pos = arrStart + 1
        while (pos < json.length) {
            val objStart = json.indexOf('{', pos)
            if (objStart < 0) break
            val objEnd = findBrace(json, objStart)
            if (objEnd < 0) break
            val obj = json.substring(objStart, objEnd + 1)
            val id = jsonInt(obj, "id") ?: run { pos = objEnd + 1; continue }
            val slug = jsonStr(obj, "slug") ?: run { pos = objEnd + 1; continue }
            val fn = jsonStr(obj, "first_name") ?: ""
            val ln = jsonStr(obj, "last_name") ?: ""
            val img = jsonStr(obj, "image") ?: ""
            composers += MusopenComposer(
                id = "composer-$id", slug = slug,
                name = "$fn $ln".trim(),
                smallCoverUrl = img.ifBlank { null },
                serviceUrl = "https://musopen.org/music/?composer=$slug"
            )
            pos = objEnd + 1
        }
        return composers
    }

    private fun composerName(obj: String): String {
        val pi = obj.indexOf("\"piece\":"); if (pi < 0) return ""
        val bi = obj.indexOf('{', pi); if (bi < 0) return ""
        val be = findBrace(obj, bi); if (be < 0) return ""
        val piece = obj.substring(bi, be + 1)
        val ci = piece.indexOf("\"composer\":"); if (ci < 0) return ""
        val cbi = piece.indexOf('{', ci); if (cbi < 0) return ""
        val cbe = findBrace(piece, cbi); if (cbe < 0) return ""
        val comp = piece.substring(cbi, cbe + 1)
        val fn = jsonStr(comp, "first_name") ?: ""
        val ln = jsonStr(comp, "last_name") ?: ""
        return "$fn $ln".trim()
    }

    private fun composerImage(obj: String): String {
        val pi = obj.indexOf("\"piece\":"); if (pi < 0) return ""
        val bi = obj.indexOf('{', pi); if (bi < 0) return ""
        val be = findBrace(obj, bi); if (be < 0) return ""
        val piece = obj.substring(bi, be + 1)
        val ci = piece.indexOf("\"composer\":"); if (ci < 0) return ""
        val cbi = piece.indexOf('{', ci); if (cbi < 0) return ""
        val cbe = findBrace(piece, cbi); if (cbe < 0) return ""
        return jsonStr(piece.substring(cbi, cbe + 1), "image") ?: ""
    }

    private fun subField(obj: String, parent: String, field: String): String? {
        val pi = obj.indexOf("\"$parent\":"); if (pi < 0) return null
        val bi = obj.indexOf('{', pi); if (bi < 0) return null
        val be = findBrace(obj, bi); if (be < 0) return null
        return jsonStr(obj.substring(bi, be + 1), field)
    }

    fun findBrace(s: String, start: Int): Int {
        var depth = 0; var inStr = false; var esc = false
        for (i in start until s.length) {
            val c = s[i]
            if (esc) { esc = false; continue }
            if (c == '\\') { esc = true; continue }
            if (c == '"') { inStr = !inStr; continue }
            if (inStr) continue
            when (c) { '{' -> depth++; '}' -> { depth--; if (depth == 0) return i } }
        }
        return -1
    }

    fun jsonStr(obj: String, key: String): String? {
        val search = "\"$key\":"
        val pos = obj.indexOf(search); if (pos < 0) return null
        var i = pos + search.length
        while (i < obj.length && obj[i] == ' ') i++
        if (i >= obj.length || obj[i] != '"') return null
        i++
        val sb = StringBuilder()
        while (i < obj.length) {
            val c = obj[i]
            if (c == '\\' && i + 1 < obj.length) { sb.append(obj[i + 1]); i += 2 }
            else if (c == '"') break
            else { sb.append(c); i++ }
        }
        return sb.toString().ifBlank { null }
    }

    fun jsonInt(obj: String, key: String): Int? {
        val search = "\"$key\":"
        val pos = obj.indexOf(search); if (pos < 0) return null
        var i = pos + search.length
        while (i < obj.length && obj[i] == ' ') i++
        val sb = StringBuilder()
        while (i < obj.length && (obj[i].isDigit() || obj[i] == '-')) { sb.append(obj[i]); i++ }
        return sb.toString().toIntOrNull()
    }

    fun jsonDouble(obj: String, key: String): Double? {
        val search = "\"$key\":"
        val pos = obj.indexOf(search); if (pos < 0) return null
        var i = pos + search.length
        while (i < obj.length && obj[i] == ' ') i++
        val sb = StringBuilder()
        while (i < obj.length && (obj[i].isDigit() || obj[i] == '.' || obj[i] == '-')) { sb.append(obj[i]); i++ }
        return sb.toString().toDoubleOrNull()
    }
}
