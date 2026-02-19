package com.oraclex.sdk

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

internal class OfferwallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_ADID = "extra_adid"
        const val EXTRA_LAT = "extra_lat"

        private val ALLOWED_HOSTS = setOf("xarvis.kr", "www.xarvis.kr")
    }

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_offerwall)

        val userId = intent.getStringExtra(EXTRA_USER_ID) ?: ""
        val adId = intent.getStringExtra(EXTRA_ADID) ?: ""
        val lat = intent.getBooleanExtra(EXTRA_LAT, true)

        progressBar = findViewById(R.id.progressBar)
        webView = findViewById(R.id.webView)

        setupWebView(userId, adId, lat)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView(userId: String, adId: String, lat: Boolean) {
        val config = OracleX.getConfig()

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        val bridge = OracleXBridge(
            onReward = { txnId, offerId, point ->
                runOnUiThread { OracleX.notifyReward(txnId, offerId, point) }
            },
            onClose = { runOnUiThread { finish() } },
            onOpenUrl = { url ->
                runOnUiThread {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        )
        webView.addJavascriptInterface(bridge, "OracleXBridge")

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val host = request.url.host ?: return true
                return if (host in ALLOWED_HOSTS) {
                    false
                } else {
                    startActivity(Intent(Intent.ACTION_VIEW, request.url))
                    true
                }
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) {
                    OracleX.notifyError(OracleXErrorCode.URL_LOAD_FAILED.code, OracleXErrorCode.URL_LOAD_FAILED.message)
                    Toast.makeText(this@OfferwallActivity, "페이지를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
            }
        }

        val url = buildUrl(config, userId, adId, lat)
        webView.loadUrl(url)
    }

    private fun buildUrl(config: OracleXConfig, userId: String, adId: String, lat: Boolean): String {
        return Uri.parse(config.baseUrl).buildUpon()
            .appendQueryParameter("appKey", config.appKey)
            .appendQueryParameter("userId", userId)
            .appendQueryParameter("platform", "AOS")
            .appendQueryParameter("isDev", config.isDev.toString())
            .appendQueryParameter("adid", adId)
            .appendQueryParameter("lat", if (lat) "1" else "0")
            .appendQueryParameter("ts", System.currentTimeMillis().toString())
            .build()
            .toString()
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
