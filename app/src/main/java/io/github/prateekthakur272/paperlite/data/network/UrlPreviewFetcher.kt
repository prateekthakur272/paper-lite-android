package io.github.prateekthakur272.paperlite.data.network

import io.github.prateekthakur272.paperlite.domain.model.UrlPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lightweight OpenGraph metadata fetcher with an in-memory cache.
 * Uses only the Android/JDK standard library (zero extra dependencies).
 */
@Singleton
class UrlPreviewFetcher @Inject constructor() {

    private val cache = ConcurrentHashMap<String, UrlPreview>()

    suspend fun fetch(rawUrl: String): UrlPreview = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        cache[url]?.let { return@withContext it }

        val result = runCatching { fetchInternal(url) }
            .getOrElse { UrlPreview(url = url) }

        cache[url] = result
        result
    }

    private fun fetchInternal(urlStr: String): UrlPreview {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 5000
            instanceFollowRedirects = true
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            )
            setRequestProperty("Accept", "text/html,application/xhtml+xml")
        }

        return try {
            val contentType = conn.contentType.orEmpty()
            if (conn.responseCode !in 200..299 || !contentType.contains("html", ignoreCase = true)) {
                return UrlPreview(url = urlStr)
            }
            // Read only up to 128KB (metadata lives in <head>)
            val html = conn.inputStream.bufferedReader().use { reader ->
                val buf = CharArray(128 * 1024)
                val read = reader.read(buf)
                if (read > 0) String(buf, 0, read) else ""
            }
            parseHtml(urlStr, html)
        } finally {
            conn.disconnect()
        }
    }

    private fun parseHtml(urlStr: String, html: String): UrlPreview {
        val ogTitle = metaContent(html, "property", "og:title")
            ?: metaContent(html, "name", "twitter:title")
            ?: TITLE_REGEX.find(html)?.groupValues?.get(1)?.let(::decodeHtml)
        val ogDesc = metaContent(html, "property", "og:description")
            ?: metaContent(html, "name", "description")
            ?: metaContent(html, "name", "twitter:description")
        val ogImage = metaContent(html, "property", "og:image")
            ?: metaContent(html, "name", "twitter:image")
        val siteName = metaContent(html, "property", "og:site_name")

        val resolvedImage = ogImage?.let { resolveUrl(urlStr, it) }

        return UrlPreview(
            url = urlStr,
            title = ogTitle?.trim()?.takeIf { it.isNotEmpty() },
            description = ogDesc?.trim()?.takeIf { it.isNotEmpty() },
            imageUrl = resolvedImage,
            siteName = siteName?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    private fun metaContent(html: String, attr: String, name: String): String? {
        val pattern = Regex(
            """<meta[^>]*$attr=["']${Regex.escape(name)}["'][^>]*content=["']([^"']*)["'][^>]*>""",
            RegexOption.IGNORE_CASE
        )
        val reverse = Regex(
            """<meta[^>]*content=["']([^"']*)["'][^>]*$attr=["']${Regex.escape(name)}["'][^>]*>""",
            RegexOption.IGNORE_CASE
        )
        val raw = pattern.find(html)?.groupValues?.get(1)
            ?: reverse.find(html)?.groupValues?.get(1)
            ?: return null
        return decodeHtml(raw)
    }

    private fun resolveUrl(baseUrl: String, candidate: String): String =
        runCatching {
            if (candidate.startsWith("http://") || candidate.startsWith("https://")) candidate
            else URI(baseUrl).resolve(candidate).toString()
        }.getOrDefault(candidate)

    private fun decodeHtml(input: String): String = input
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace(Regex("\\s+"), " ")
        .trim()

    companion object {
        private val TITLE_REGEX = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    }
}
