package com.catering.asparagus.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.catering.asparagus.ui.theme.GreenPrimary

@Composable
fun PrivacyAgreementView(
    isAgreed: Boolean,
    onToggle: (Boolean) -> Unit,
    rulesUrl: String,
    policyUrl: String
) {
    val uriHandler = LocalUriHandler.current
    val annotated = remember(rulesUrl, policyUrl) {
        buildAnnotatedString {
            append("Погоджуюсь з ")
            pushStringAnnotation(tag = "RULES", annotation = rulesUrl)
            pushStyle(SpanStyle(color = GreenPrimary, textDecoration = TextDecoration.Underline))
            append("правилами конфіденційності")
            pop()
            pop()
            append(" і ")
            pushStringAnnotation(tag = "POLICY", annotation = policyUrl)
            pushStyle(SpanStyle(color = GreenPrimary, textDecoration = TextDecoration.Underline))
            append("політикою приватності")
            pop()
            pop()
            append(".")
        }
    }

    Row {
        Checkbox(checked = isAgreed, onCheckedChange = onToggle)
        Spacer(modifier = Modifier.width(6.dp))
        ClickableText(
            text = annotated,
            style = MaterialTheme.typography.bodySmall,
            onClick = { offset ->
                annotated.getStringAnnotations(start = offset, end = offset)
                    .firstOrNull()?.let { annotation ->
                        uriHandler.openUri(annotation.item)
                    }
            }
        )
    }
}
