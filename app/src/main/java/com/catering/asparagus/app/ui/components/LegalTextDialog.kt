package com.catering.asparagus.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import com.catering.asparagus.app.R

private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
private val PHONE_REGEX = Regex("\\+?\\d[\\d\\s()-]{7,}\\d")

@Composable
fun LegalTextDialog(
    title: String,
    text: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val linkStyle = SpanStyle(
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline
    )
    val annotatedText = remember(text, linkStyle) {
        buildLinkedLegalText(text, linkStyle) { uri -> openUri(context, uri) }
    }

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.background,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_ok))
            }
        },
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = annotatedText, style = MaterialTheme.typography.bodyMedium)
            }
        }
    )
}

/** Робить адреси е-пошти та номери телефонів у тексті клікабельними. */
private fun buildLinkedLegalText(
    text: String,
    linkStyle: SpanStyle,
    onLinkClick: (String) -> Unit
): AnnotatedString {
    val links = (
        EMAIL_REGEX.findAll(text).map { it to "mailto:${it.value}" } +
            PHONE_REGEX.findAll(text).map { it to "tel:${it.value.filter { ch -> ch.isDigit() || ch == '+' }}" }
        )
        .sortedBy { (match, _) -> match.range.first }

    return buildAnnotatedString {
        var index = 0
        for ((match, uri) in links) {
            if (match.range.first < index) continue
            append(text.substring(index, match.range.first))
            withLink(
                LinkAnnotation.Clickable(
                    tag = uri,
                    styles = TextLinkStyles(style = linkStyle),
                    linkInteractionListener = { onLinkClick(uri) }
                )
            ) { append(match.value) }
            index = match.range.last + 1
        }
        append(text.substring(index))
    }
}

private fun openUri(context: Context, uri: String) {
    val intent = when {
        uri.startsWith("tel:") -> Intent(Intent.ACTION_DIAL, uri.toUri())
        else -> Intent(Intent.ACTION_SENDTO, uri.toUri())
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // На пристрої немає застосунку пошти/телефону — просто ігноруємо натискання.
    }
}
