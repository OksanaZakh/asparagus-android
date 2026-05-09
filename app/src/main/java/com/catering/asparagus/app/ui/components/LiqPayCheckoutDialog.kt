package com.catering.asparagus.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.webkit.WebViewClient
import com.catering.asparagus.app.R
import com.catering.asparagus.app.payment.liqpay.LiqPayCheckoutFormHtml
import com.catering.asparagus.app.payment.liqpay.LiqPayPaymentWebViewFactory

/** HTTPS origin for [android.webkit.WebView.loadDataWithBaseURL] so Payment Request / Google Pay see a secure origin (not `null` / `about:blank`). */
private const val LIQPAY_SECURE_BASE_URL = "https://www.liqpay.ua"

/**
 * Full-screen dialog that runs LiqPay checkout in a properly configured [android.webkit.WebView].
 *
 * Google Pay / Payment Request in WebView requires Jetpack WebKit 1.14+ and manifest
 * `<queries>` for Chromium payment intents — see [LiqPayPaymentWebViewFactory].
 */
@Composable
fun LiqPayCheckoutDialog(
    checkoutUrl: String,
    data: String,
    signature: String,
    resultUrlPrefix: String,
    onDismiss: () -> Unit,
    onReturnedToApp: () -> Unit
) {
    val html = LiqPayCheckoutFormHtml.buildAutoSubmitPostForm(checkoutUrl, data, signature)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.common_back))
                    }
                }
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { context ->
                        LiqPayPaymentWebViewFactory.create(
                            context = context,
                            resultUrlPrefix = resultUrlPrefix,
                            onReturnedToApp = onReturnedToApp
                        ).apply {
                            loadDataWithBaseURL(
                                LIQPAY_SECURE_BASE_URL,
                                html,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.webViewClient = WebViewClient()
                        webView.destroy()
                    }
                )
            }
        }
    }
}
