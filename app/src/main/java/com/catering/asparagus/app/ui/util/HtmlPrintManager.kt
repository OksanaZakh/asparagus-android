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

    // A4 page size in PDF points (1/72 inch), rendered at a higher pixel resolution for sharpness.
    private const val PDF_PAGE_WIDTH_POINTS = 595
    private const val PDF_PAGE_HEIGHT_POINTS = 842
    private const val PDF_PAGE_MARGIN_POINTS = 24f
    private const val RENDER_SCALE = 2f * 3f

    // Finds every element that would look broken if a page cut through it — single lines of
    // text (leaf elements) and flex "rows" (e.g. a dish name + quantity laid out side by side) —
    // so the pagination below can shift a page break up rather than split one. Generic on
    // purpose: it doesn't know about any specific report template's CSS classes.
    private const val UNBREAKABLE_BOXES_JS = """
        (function() {
            var all = document.body.querySelectorAll('*');
            var boxes = [];
            for (var i = 0; i < all.length; i++) {
                var el = all[i];
                var isLeaf = el.children.length === 0 && el.textContent.trim().length > 0;
                var display = getComputedStyle(el).display;
                var isRow = display === 'flex' || display === 'inline-flex';
                if (isLeaf || isRow) {
                    var r = el.getBoundingClientRect();
                    if (r.height > 0) boxes.push(r.top.toFixed(2) + ',' + r.bottom.toFixed(2));
                }
            }
            return JSON.stringify({ h: document.documentElement.scrollHeight, b: boxes });
        })()
    """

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

    /**
     * [PrintDocumentAdapter.LayoutResultCallback] / [WriteResultCallback] have package-private
     * constructors, so app code cannot drive [WebView.createPrintDocumentAdapter] directly without
     * the system print spooler. Instead this renders the loaded page into page-sized bitmaps and
     * assembles them into a real PDF with [PdfDocument].
     */
    fun sharePdfDocument(
        context: Context,
        html: String,
        fileName: String,
        subject: String? = null,
        callbacks: HtmlShareCallbacks = HtmlShareCallbacks(),
    ) {
        callbacks.onSaving()
        val activity = context.findComponentActivity()
        if (activity == null) {
            callbacks.onFailed()
            return
        }
        val root = activity.window.decorView as? ViewGroup
        if (root == null) {
            callbacks.onFailed()
            return
        }

        val safeName = fileName
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .ifBlank { "orders" }
        val dir = File(context.cacheDir, "print_exports").apply { mkdirs() }
        val file = File(dir, "$safeName.pdf")

        val innerWidthPt = PDF_PAGE_WIDTH_POINTS - 2 * PDF_PAGE_MARGIN_POINTS
        val innerHeightPt = PDF_PAGE_HEIGHT_POINTS - 2 * PDF_PAGE_MARGIN_POINTS
        val pageWidthPx = (innerWidthPt * RENDER_SCALE).toInt()
        val pageContentHeightPx = (innerHeightPt * RENDER_SCALE).toInt()
        // Bounds the one full-page-width, full-content-height capture bitmap below (~100MB at
        // 135 pages, same budget as before RENDER_SCALE was cut by 3x); a report taller than
        // this is truncated rather than risking an OOM.
        val maxContentHeightPx = pageContentHeightPx * 135

        // Kept at real on-screen coordinates (index 0, behind the actual content) rather than
        // translated off-screen: Chromium throttles/pauses rendering for WebViews it considers
        // not visible, which produced blank captures when this was positioned off-canvas.
        val container = FrameLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(pageWidthPx, pageContentHeightPx)
        }
        root.addView(container, 0)

        val webView = WebView(activity).apply {
            // WebView.contentHeight always reports at least the view's own current height (it
            // can't be shorter than the viewport), so it cannot be used to discover the true
            // document height. JavaScript's scrollHeight is not affected by viewport size, so
            // JS is enabled just for that measurement — safe here since this HTML is generated
            // by us from already-escaped data, not loaded from an untrusted source.
            settings.javaScriptEnabled = true
            settings.defaultTextEncodingName = "utf-8"
            layoutParams = FrameLayout.LayoutParams(pageWidthPx, pageContentHeightPx)
            // Hardware-composited WebView content does not draw into an off-screen software
            // Bitmap canvas; forcing the software layer makes the manual draw(Canvas) capture work.
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        }
        container.addView(webView)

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

        fun shareFile() {
            val uri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                file,
            )
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                subject?.takeIf { it.isNotBlank() }?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
                clipData = android.content.ClipData.newRawUri("", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                activity.startActivity(
                    Intent.createChooser(
                        send,
                        activity.getString(R.string.parent_management_share_export),
                    ),
                )
                callbacks.onReady()
            }.onFailure {
                callbacks.onFailed()
            }
        }

        var started = false
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (started) return
                started = true

                mainHandler.postDelayed({
                    val density = activity.resources.displayMetrics.density

                    webView.evaluateJavascript(UNBREAKABLE_BOXES_JS) { rawResult ->
                        val measurement = runCatching {
                            val json = org.json.JSONObject(
                                org.json.JSONTokener(rawResult.orEmpty()).nextValue() as String,
                            )
                            val heightCss = json.getDouble("h")
                            val boxesJson = json.getJSONArray("b")
                            val boxes = (0 until boxesJson.length()).mapNotNull { i ->
                                val parts = boxesJson.getString(i).split(",")
                                val top = parts.getOrNull(0)?.toDoubleOrNull()
                                val bottom = parts.getOrNull(1)?.toDoubleOrNull()
                                if (top != null && bottom != null) top to bottom else null
                            }
                            heightCss to boxes
                        }.getOrDefault(0.0 to emptyList())
                        val (heightCss, unbreakableBoxesCss) = measurement

                        val contentHeightPx = (heightCss * density)
                            .toInt()
                            .coerceIn(pageContentHeightPx, maxContentHeightPx)
                        // Boxes in raster px, matching contentHeightPx's unit.
                        val unbreakableBoxes = unbreakableBoxesCss.map { (top, bottom) ->
                            (top * density) to (bottom * density)
                        }

                        webView.measure(
                            View.MeasureSpec.makeMeasureSpec(pageWidthPx, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(contentHeightPx, View.MeasureSpec.EXACTLY),
                        )
                        webView.layout(0, 0, pageWidthPx, contentHeightPx)

                        // Chromium repaints asynchronously; give it a frame to settle at the new
                        // size before capturing, otherwise the capture can come back blank.
                        mainHandler.postDelayed({
                            val result = runCatching {
                                // Captured once into a single full-height bitmap and then sliced
                                // in software: calling webView.draw(canvas) once per page with a
                                // different canvas translation only ever painted the last-visible
                                // region (Chromium's software layer doesn't seem to keep repainting
                                // off-viewport content on repeated draw() calls), which produced
                                // duplicate pages.
                                val fullBitmap = android.graphics.Bitmap.createBitmap(
                                    pageWidthPx,
                                    contentHeightPx,
                                    android.graphics.Bitmap.Config.ARGB_8888,
                                )
                                val fullCanvas = android.graphics.Canvas(fullBitmap)
                                fullCanvas.drawColor(android.graphics.Color.WHITE)
                                webView.draw(fullCanvas)

                                // Naive page breaks (every pageContentHeightPx) are nudged up to
                                // the top of any text line / row they'd otherwise cut through, so
                                // no line ever gets split across two pages.
                                val breaks = mutableListOf(0)
                                var cursor = 0
                                while (cursor < contentHeightPx) {
                                    var nextBreak = (cursor + pageContentHeightPx).coerceAtMost(contentHeightPx)
                                    val straddling = unbreakableBoxes.filter { (top, bottom) ->
                                        top < nextBreak && bottom > nextBreak && top > cursor
                                    }
                                    if (straddling.isNotEmpty()) {
                                        val candidate = straddling.minOf { it.first }.toInt()
                                        if (candidate > cursor) nextBreak = candidate
                                    }
                                    breaks.add(nextBreak)
                                    cursor = nextBreak
                                }

                                val pdfDocument = android.graphics.pdf.PdfDocument()
                                for (i in 0 until breaks.size - 1) {
                                    val startPx = breaks[i]
                                    val endPx = breaks[i + 1]
                                    val sliceHeightPx = endPx - startPx
                                    if (sliceHeightPx <= 0) continue

                                    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(
                                        PDF_PAGE_WIDTH_POINTS,
                                        PDF_PAGE_HEIGHT_POINTS,
                                        i + 1,
                                    ).create()
                                    val page = pdfDocument.startPage(pageInfo)
                                    val destHeightPt = sliceHeightPx.toFloat() / pageWidthPx * innerWidthPt
                                    page.canvas.drawBitmap(
                                        fullBitmap,
                                        android.graphics.Rect(0, startPx, pageWidthPx, endPx),
                                        android.graphics.RectF(
                                            PDF_PAGE_MARGIN_POINTS,
                                            PDF_PAGE_MARGIN_POINTS,
                                            PDF_PAGE_MARGIN_POINTS + innerWidthPt,
                                            PDF_PAGE_MARGIN_POINTS + destHeightPt,
                                        ),
                                        null,
                                    )
                                    pdfDocument.finishPage(page)
                                }

                                java.io.FileOutputStream(file).use { out -> pdfDocument.writeTo(out) }
                                pdfDocument.close()
                                fullBitmap.recycle()
                            }
                            cleanup()
                            if (result.isSuccess) shareFile() else callbacks.onFailed()
                        }, 300L)
                    }
                }, 300L)
            }
        }

        webView.loadDataWithBaseURL(PRINT_BASE_URL, html, "text/html", "UTF-8", null)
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
