package io.github.prateekthakur272.paperlite.domain.model

data class UrlPreview(
    val url: String,
    val title: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    val siteName: String? = null,
    val isLoading: Boolean = false
) {
    val domain: String
        get() = runCatching {
            val host = java.net.URI(url).host ?: return url
            host.removePrefix("www.")
        }.getOrDefault(url)
}
