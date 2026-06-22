package com.catering.asparagus.app.ui.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentAdapter.LayoutResultCallback
import android.print.PrintDocumentAdapter.WriteResultCallback
import android.print.PrintJob
import android.print.PrintManager
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import com.catering.asparagus.app.R
import java.io.File

/**
 * Renders an HTML document in an off-screen [WebView] and opens the system print preview.
 *
 * The [WebView] must stay alive until [PrintDocumentAdapter.onFinish] — destroying it earlier
 * causes the system dialog error "Sorry, that didn't work".
 */
object HtmlPrintManager {

    private const val PRINT_BASE_URL = "https://localhost/"
    private val mainHandler = Handler(Looper.getMainLooper())

    fun print(
        activity: Activity,
        html: String,
        jobName: String,
        mediaSize: PrintAttributes.MediaSize = PrintAttributes.MediaSize.ISO_A4,
        callbacks: HtmlPrintCallbacks = HtmlPrintCallbacks(),
    ) {
        callbacks.onPreparing()

        val root = activity.window.decorView as? ViewGroup
        if (root == null) {
            callbacks.onFinished()
            callbacks.onUnavailable()
            return
        }

        val container = FrameLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(1, 1)
            visibility = View.GONE
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        root.addView(container)

        val webView = WebView(activity).apply {
            settings.javaScriptEnabled = false
            settings.defaultTextEncodingName = "utf-8"
        }
        container.addView(
            webView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )

        var printStarted = false

        fun cleanup() {
            mainHandler.post {
                runCatching {
                    container.removeView(webView)
                    root.removeView(container)
                    webView.stopLoading()
                    webView.destroy()
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (printStarted) return
                printStarted = true

                mainHandler.postDelayed({
                    val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager == null) {
                        cleanup()
                        callbacks.onFinished()
                        callbacks.onUnavailable()
                        return@postDelayed
                    }

                    val delegate = webView.createPrintDocumentAdapter(jobName)
                    val adapter = WebViewPrintDocumentAdapter(delegate) {
                        cleanup()
                        callbacks.onFinished()
                    }
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(mediaSize)
                        .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                        .setMinMargins(PrintAttributes.Margins(100, 100, 100, 100))
                        .build()

                    val printJob = runCatching {
                        printManager.print(jobName, adapter, attributes)
                    }.getOrNull()

                    if (printJob == null) {
                        cleanup()
                        callbacks.onFinished()
                        callbacks.onUnavailable()
                        return@postDelayed
                    }

                    callbacks.onPrintDialogShown()
                    watchPrintJob(printJob, callbacks)
                }, 300L)
            }
        }

        webView.loadDataWithBaseURL(PRINT_BASE_URL, html, "text/html", "UTF-8", null)
    }

    fun shareHtmlDocument(
        context: Context,
        html: String,
        fileName: String,
        subject: String? = null,
        callbacks: HtmlShareCallbacks = HtmlShareCallbacks(),
    ) {
        callbacks.onSaving()
        val activity = context.findComponentActivity()
        val safeName = fileName
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .ifBlank { "orders" }
        val dir = File(context.cacheDir, "print_exports").apply { mkdirs() }
        val file = File(dir, "$safeName.html")
        runCatching {
            file.writeText(html, Charsets.UTF_8)
        }.onFailure {
            callbacks.onFailed()
            return
        }

        val launchContext = activity ?: context
        val uri = FileProvider.getUriForFile(
            launchContext,
            "${launchContext.packageName}.fileprovider",
            file,
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            subject?.takeIf { it.isNotBlank() }?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
            clipData = android.content.ClipData.newRawUri("", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            launchContext.startActivity(
                Intent.createChooser(
                    send,
                    launchContext.getString(R.string.parent_management_share_export),
                ),
            )
            callbacks.onReady()
        }.onFailure {
            callbacks.onFailed()
        }
    }

    private fun watchPrintJob(
        printJob: PrintJob,
        callbacks: HtmlPrintCallbacks,
    ) {
        mainHandler.post(object : Runnable {
            override fun run() {
                when {
                    printJob.isCompleted -> callbacks.onPrintCompleted()
                    printJob.isCancelled -> callbacks.onPrintCancelled()
                    printJob.isFailed -> callbacks.onUnavailable()
                    else -> mainHandler.postDelayed(this, 500L)
                }
            }
        })
    }

    private class WebViewPrintDocumentAdapter(
        private val delegate: PrintDocumentAdapter,
        private val onFinished: () -> Unit,
    ) : PrintDocumentAdapter() {

        override fun onStart() = delegate.onStart()

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback?,
            extras: Bundle?,
        ) {
            delegate.onLayout(oldAttributes, newAttributes, cancellationSignal, callback, extras)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor?,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback?,
        ) {
            delegate.onWrite(pages, destination, cancellationSignal, callback)
        }

        override fun onFinish() {
            delegate.onFinish()
            onFinished()
        }
    }
}

data class HtmlPrintCallbacks(
    val onPreparing: () -> Unit = {},
    val onPrintDialogShown: () -> Unit = {},
    val onPrintCompleted: () -> Unit = {},
    val onPrintCancelled: () -> Unit = {},
    val onUnavailable: () -> Unit = {},
    val onFinished: () -> Unit = {},
)

data class HtmlShareCallbacks(
    val onSaving: () -> Unit = {},
    val onReady: () -> Unit = {},
    val onFailed: () -> Unit = {},
)

fun Context.findComponentActivity(): ComponentActivity? {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is ComponentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
