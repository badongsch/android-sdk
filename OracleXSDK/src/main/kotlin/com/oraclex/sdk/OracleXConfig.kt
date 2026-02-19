package com.oraclex.sdk

/**
 * OracleX SDK 설정
 */
data class OracleXConfig(
    val appKey: String,
    val baseUrl: String = "https://xarvis.kr/sample.html",
    val isDev: Boolean = false,
    val theme: Theme = Theme.SYSTEM,
    val timeoutMs: Int = 10_000,
    val collectAdId: Boolean = true
) {
    enum class Theme { LIGHT, DARK, SYSTEM }

    class Builder(private val appKey: String) {
        var baseUrl: String = "https://xarvis.kr/sample.html"
        var isDev: Boolean = false
        var theme: Theme = Theme.SYSTEM
        var timeoutMs: Int = 10_000
        var collectAdId: Boolean = true

        fun build() = OracleXConfig(
            appKey = appKey,
            baseUrl = baseUrl,
            isDev = isDev,
            theme = theme,
            timeoutMs = timeoutMs,
            collectAdId = collectAdId
        )
    }
}
