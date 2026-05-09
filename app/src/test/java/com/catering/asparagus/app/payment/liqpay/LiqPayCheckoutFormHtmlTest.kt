package com.catering.asparagus.app.payment.liqpay

import org.junit.Assert.assertTrue
import org.junit.Test

class LiqPayCheckoutFormHtmlTest {

    @Test
    fun buildAutoSubmitPostForm_containsPostFieldsAndAction() {
        val html = LiqPayCheckoutFormHtml.buildAutoSubmitPostForm(
            checkoutUrl = "https://www.liqpay.ua/api/3/checkout",
            data = "abc+def",
            signature = "sig=\"1\""
        )
        assertTrue(html.contains("method=\"POST\""))
        assertTrue(html.contains("name=\"data\""))
        assertTrue(html.contains("name=\"signature\""))
        assertTrue(html.contains("https://www.liqpay.ua/api/3/checkout"))
    }

    @Test
    fun buildAutoSubmitPostForm_escapesCriticalAttributeChars() {
        val html = LiqPayCheckoutFormHtml.buildAutoSubmitPostForm(
            checkoutUrl = "https://example.com/pay?x='1'&y=\"2\"<tag>",
            data = "a&b'\"<c>",
            signature = "sig'&\"<x>"
        )

        assertTrue(html.contains("https://example.com/pay?x=&#39;1&#39;&amp;y=&quot;2&quot;&lt;tag&gt;"))
        assertTrue(html.contains("value=\"a&amp;b&#39;&quot;&lt;c&gt;\""))
        assertTrue(html.contains("value=\"sig&#39;&amp;&quot;&lt;x&gt;\""))
    }
}
