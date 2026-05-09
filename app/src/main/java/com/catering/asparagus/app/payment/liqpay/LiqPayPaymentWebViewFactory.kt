package com.catering.asparagus.app.payment.liqpay

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Builds a [WebView] configured for LiqPay / Google Pay inside checkout:
 * - [Payment Request API](https://developer.chrome.com/docs/android/payments-in-webviews) via [WebSettingsCompat.setPaymentRequestEnabled]
 * - DOM storage and third-party cookies (often required for wallet flows)
 * - Chrome-like [WebSettings.setUserAgentString] so payment pages treat the WebView as a mainstream mobile browser
 */
object LiqPayPaymentWebViewFactory {

    @SuppressLint("SetJavaScriptEnabled")
    fun create(
        context: Context,
        resultUrlPrefix: String,
        onReturnedToApp: () -> Unit
    ): WebView {
        val webView = WebView(context)
        configurePaymentWebView(webView, context)
        webView.webViewClient = LiqPayResultWebViewClient(resultUrlPrefix, onReturnedToApp)
        return webView
    }

    private fun configurePaymentWebView(webView: WebView, context: Context) {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        @Suppress("DEPRECATION")
        settings.databaseEnabled = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.userAgentString = buildChromeMobileUserAgent(context)

        if (WebViewFeature.isFeatureSupported(WebViewFeature.PAYMENT_REQUEST)) {
            WebSettingsCompat.setPaymentRequestEnabled(settings, true)
        }

        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
    }

    private fun buildChromeMobileUserAgent(context: Context): String {
        val defaultUa = runCatching { WebSettings.getDefaultUserAgent(context) }.getOrNull()
        if (!defaultUa.isNullOrBlank()) return defaultUa

        val release = Build.VERSION.RELEASE.orEmpty()
        val model = Build.MODEL.orEmpty()
        val chromeVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WebView.getCurrentWebViewPackage()?.versionName.orEmpty()
        } else {
            ""
        }.ifBlank { "0.0.0.0" }
        return "Mozilla/5.0 (Linux; Android $release; $model) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$chromeVersion Mobile Safari/537.36"
    }

    private class LiqPayResultWebViewClient(
        private val resultUrlPrefix: String,
        private val onReturnedToApp: () -> Unit
    ) : WebViewClient() {

        private val returnedOnce = AtomicBoolean(false)

        private fun tryConsumeResultUrl(url: String?): Boolean {
            val u = url ?: return false
            if (!u.startsWith(resultUrlPrefix, ignoreCase = true)) return false
            if (returnedOnce.compareAndSet(false, true)) {
                onReturnedToApp()
            }
            return true
        }

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            return tryConsumeResultUrl(request?.url?.toString())
        }

        @Deprecated("Deprecated in Java")
        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
            return tryConsumeResultUrl(url)
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            if (tryConsumeResultUrl(url)) {
                view?.stopLoading()
            }
        }
    }
}
