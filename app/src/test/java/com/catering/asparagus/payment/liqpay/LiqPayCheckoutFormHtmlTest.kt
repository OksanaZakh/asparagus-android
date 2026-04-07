package com.catering.asparagus.payment.liqpay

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
}
