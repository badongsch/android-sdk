package com.oraclex.sdk

import android.webkit.JavascriptInterface

/**
 * JavaScript → Native 브릿지
 * window.OracleXBridge.reward() / close() / openExternalUrl() 처리
 */
internal class OracleXBridge(
    private val onReward: (txnId: String, offerId: String, point: Int) -> Unit,
    private val onClose: () -> Unit,
    private val onOpenUrl: (url: String) -> Unit
) {
    @JavascriptInterface
    fun reward(txnId: String, offerId: String, point: Int) {
        require(txnId.isNotBlank()) { "txnId must not be blank" }
        require(offerId.isNotBlank()) { "offerId must not be blank" }
        require(point in 1..1_000_000) { "point out of range: $point" }
        onReward(txnId, offerId, point)
    }

    @JavascriptInterface
    fun close() {
        onClose()
    }

    @JavascriptInterface
    fun openExternalUrl(url: String) {
        if (url.startsWith("https://") || url.startsWith("http://")) {
            onOpenUrl(url)
        }
    }
}
