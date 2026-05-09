package com.catering.asparagus.app.ui.screens.profile

import android.app.DownloadManager
import android.content.ClipData
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.catering.asparagus.app.BuildConfig
import com.catering.asparagus.app.R
import com.catering.asparagus.app.di.SessionManagerEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Builds a full file URL for paths returned by the API (e.g. `/storage/obolon/menus/2.pdf`).
 * Uses the site origin from [BuildConfig.BASE_URL] (scheme + host, without `/api/v1`), not the API prefix.
 */
fun apiFileDownloadUrl(fileUrl: String): String {
    val trimmed = fileUrl.trim()
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }
    val origin = apiOriginFromBaseUrl().trimEnd('/')
    val path = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
    return origin + path
}

private fun apiOriginFromBaseUrl(): String {
    val uri = Uri.parse(BuildConfig.BASE_URL.trim())
    val scheme = uri.scheme ?: "https"
    val host = uri.host ?: return BuildConfig.BASE_URL.trimEnd('/')
    val port = uri.port
    val defaultPort = if (scheme.equals("https", ignoreCase = true)) 443 else 80
    return buildString {
        append(scheme).append("://").append(host)
        if (port != -1 && port != defaultPort) {
            append(':').append(port)
        }
    }
}

fun Context.sendDocumentByEmail(
    documentUrl: String,
    subject: String
) {
    val activity = findActivity()
    if (activity == null) {
        openMailtoWithLinkOnly(documentUrl, subject)
        return
    }
    activity.lifecycleScope.launch {
        Toast.makeText(
            activity,
            activity.getString(R.string.profile_document_email_preparing),
            Toast.LENGTH_SHORT
        ).show()

        val safeName = documentUrlToAttachmentFileName(documentUrl)
        val destDir = File(activity.cacheDir, "email_attachments").apply { mkdirs() }
        val destFile = File(destDir, "${System.currentTimeMillis()}_$safeName")

        val saved = withContext(Dispatchers.IO) {
            val token = activity.resolveAuthToken()
            downloadUrlToFile(documentUrl, destFile, token)
        }
        if (!saved) {
            showEmailAttachmentError()
            destFile.delete()
            return@launch
        }

        val contentUri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.fileprovider",
            destFile
        )

        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeTypeForFileName(safeName)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(
                Intent.EXTRA_TEXT,
                activity.getString(R.string.profile_document_email_body, documentUrl)
            )
            putExtra(Intent.EXTRA_STREAM, contentUri)
            clipData = ClipData.newRawUri("", contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        runCatching {
            activity.startActivity(
                Intent.createChooser(send, activity.getString(R.string.profile_send_to_email))
            )
        }.onFailure {
            showNoAppError()
            destFile.delete()
        }
    }
}

private fun Context.findActivity(): ComponentActivity? {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is ComponentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun Context.openMailtoWithLinkOnly(documentUrl: String, subject: String) {
    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, getString(R.string.profile_document_email_body, documentUrl))
    }
    runCatching {
        startActivity(mailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        showNoAppError()
    }
}

private fun documentUrlToAttachmentFileName(url: String): String {
    val uri = Uri.parse(url)
    val raw = uri.lastPathSegment?.substringBefore('?')?.takeIf { it.isNotBlank() } ?: "document"
    return raw.replace(Regex("""[\\/:*?"<>|]"""), "_")
}

private fun downloadUrlToFile(urlString: String, dest: File, bearerToken: String? = null): Boolean {
    return runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 120_000
            requestMethod = "GET"
            instanceFollowRedirects = true
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
        }
        conn.connect()
        if (conn.responseCode !in 200..299) {
            conn.disconnect()
            return@runCatching false
        }
        conn.inputStream.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        conn.disconnect()
        dest.exists() && dest.length() > 0L
    }.getOrDefault(false)
}

fun Context.downloadDocument(documentUrl: String) {
    val uri = runCatching { Uri.parse(documentUrl) }.getOrNull()
    if (uri == null || (uri.scheme != "http" && uri.scheme != "https")) {
        showDownloadError()
        return
    }

    val rawName = uri.lastPathSegment?.takeIf { it.isNotBlank() } ?: "document"
    val fileName = rawName.substringBefore('?').ifBlank { "document" }

    val ctx = this
    val activity = findActivity()
    if (activity != null) {
        activity.lifecycleScope.launch {
            val token = activity.resolveAuthToken()
            ctx.enqueueDownload(uri, fileName, token)
        }
    } else {
        ctx.enqueueDownload(uri, fileName, bearerToken = null)
    }
}

private suspend fun Context.resolveAuthToken(): String? = withContext(Dispatchers.IO) {
    runCatching {
        EntryPointAccessors.fromApplication(
            applicationContext,
            SessionManagerEntryPoint::class.java
        ).sessionManager().getToken()
    }.getOrNull()
}

private fun Context.enqueueDownload(uri: Uri, fileName: String, bearerToken: String?) {
    val request = DownloadManager.Request(uri).apply {
        setMimeType(mimeTypeForFileName(fileName))
        setTitle(fileName)
        setDescription(getString(R.string.app_name))
        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        setAllowedOverMetered(true)
        setAllowedOverRoaming(true)
        if (!bearerToken.isNullOrBlank()) {
            addRequestHeader("Authorization", "Bearer $bearerToken")
        }
    }

    runCatching {
        val dm = getSystemService(DownloadManager::class.java)
        val id = dm.enqueue(request)
        if (id == -1L) {
            showDownloadError()
        } else {
            Toast.makeText(
                this,
                getString(R.string.profile_document_download_started),
                Toast.LENGTH_LONG
            ).show()
        }
    }.onFailure {
        showDownloadError()
    }
}

private fun mimeTypeForFileName(fileName: String): String {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "pdf" -> "application/pdf"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        else -> "application/octet-stream"
    }
}

private fun Context.showDownloadError() {
    Toast.makeText(
        this,
        getString(R.string.profile_document_download_failed),
        Toast.LENGTH_SHORT
    ).show()
}

private fun Context.showNoAppError() {
    val message = getString(R.string.profile_document_action_not_available)
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

private fun Context.showEmailAttachmentError() {
    Toast.makeText(
        this,
        getString(R.string.profile_document_email_attachment_failed),
        Toast.LENGTH_LONG
    ).show()
}
