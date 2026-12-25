package app.ventilador.control.update

import org.json.JSONObject

data class Release(
    val build: Int,
    val name: String,
    val notes: String,
    val apkUrl: String,
    val sha256: String?,
)

/**
 * Lee la respuesta de "latest release" de GitHub. Las versiones se publican como v1.0.N,
 * donde N es el versionCode. Devuelve null si la publicación no trae una APK utilizable.
 */
fun parseRelease(json: String): Release? {
    val root = JSONObject(json)
    val tag = root.getString("tag_name")
    val build = tag.substringAfterLast('.').toIntOrNull() ?: return null
    val assets = root.getJSONArray("assets")
    val apk = (0 until assets.length()).map(assets::getJSONObject)
        .firstOrNull { it.getString("name").endsWith(".apk") } ?: return null
    return Release(
        build = build,
        name = tag.removePrefix("v"),
        notes = if (root.isNull("body")) "" else root.getString("body").trim(),
        apkUrl = apk.getString("browser_download_url"),
        sha256 = apk.optString("digest").takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:"),
    )
}
