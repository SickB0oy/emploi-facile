package com.emploifacile.app.data

import android.text.Html
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Petit outil pour appeler les sites web (sans bibliothèque externe). */
object Http {

    fun get(url: String, headers: Map<String, String> = emptyMap()): String =
        request("GET", url, null, null, headers)

    fun post(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String> = emptyMap(),
    ): String = request("POST", url, body, contentType, headers)

    private fun request(
        method: String,
        url: String,
        body: String?,
        contentType: String?,
        headers: Map<String, String>,
    ): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = 15_000
            conn.readTimeout = 20_000
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("User-Agent", "EmploiFacile/1.0 (Android)")
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            if (body != null) {
                conn.doOutput = true
                if (contentType != null) conn.setRequestProperty("Content-Type", contentType)
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            if (code == 204) return "" // aucun résultat
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw RuntimeException("HTTP $code ${err.take(200)}")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    fun encode(s: String): String = URLEncoder.encode(s.trim(), "UTF-8")
}

/** Enlève les balises HTML d'une description et nettoie les espaces. */
fun String.stripHtml(): String =
    Html.fromHtml(this, Html.FROM_HTML_MODE_COMPACT).toString()
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

/** Lit un texte dans un objet JSON, en gérant les valeurs nulles. */
fun JSONObject?.str(name: String): String {
    if (this == null || isNull(name)) return ""
    return optString(name, "").trim()
}
