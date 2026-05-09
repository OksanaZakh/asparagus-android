package com.catering.asparagus.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.catering.asparagus.app.ui.theme.GreenPrimary

import androidx.compose.ui.res.stringResource
import com.catering.asparagus.app.R

@Composable
fun PrivacyAgreementView(
    isAgreed: Boolean,
    onToggle: (Boolean) -> Unit,
    onRulesClick: () -> Unit,
    onPolicyClick: () -> Unit
) {
    val startText = stringResource(R.string.auth_privacy_agreement_start)
    val termsText = stringResource(R.string.auth_privacy_agreement_terms)
    val andText = stringResource(R.string.auth_privacy_agreement_and_text)
    val policyText = stringResource(R.string.auth_privacy_agreement_policy_text)

    val annotated = remember {
        buildAnnotatedString {
            append(startText)
            append(" ")
            pushStringAnnotation(tag = "RULES", annotation = "rules")
            pushStyle(SpanStyle(color = GreenPrimary, textDecoration = TextDecoration.Underline))
            append(termsText)
            pop()
            pop()
            append(" ")
            append(andText)
            append(" ")
            pushStringAnnotation(tag = "POLICY", annotation = "policy")
            pushStyle(SpanStyle(color = GreenPrimary, textDecoration = TextDecoration.Underline))
            append(policyText)
            pop()
            pop()
        }
    }

    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Checkbox(checked = isAgreed, onCheckedChange = onToggle)
        Spacer(modifier = Modifier.width(6.dp))
        ClickableText(
            text = annotated,
            style = MaterialTheme.typography.bodySmall,
            onClick = { offset ->
                annotated.getStringAnnotations(start = offset, end = offset)
                    .firstOrNull()?.let { annotation ->
                        when (annotation.tag) {
                            "RULES" -> onRulesClick()
                            "POLICY" -> onPolicyClick()
                        }
                    }
            }
        )
    }
}
