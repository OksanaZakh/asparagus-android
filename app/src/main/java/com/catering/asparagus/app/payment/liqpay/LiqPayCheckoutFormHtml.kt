package com.catering.asparagus.app.payment.liqpay

/**
 * Builds a minimal HTML page that auto-submits LiqPay's expected POST form
 * ([checkoutUrl], [data], [signature]). Kept pure for testability.
 */
internal object LiqPayCheckoutFormHtml {

    fun buildAutoSubmitPostForm(checkoutUrl: String, data: String, signature: String): String {
        val escData = htmlEscapeAttr(data)
        val escSig = htmlEscapeAttr(signature)
        val escAction = htmlEscapeAttr(checkoutUrl)
        return """
            <!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width"></head>
            <body onload="document.getElementById('f').submit()">
            <form id="f" method="POST" action="$escAction">
            <input type="hidden" name="data" value="$escData"/>
            <input type="hidden" name="signature" value="$escSig"/>
            </form>
            </body></html>
        """.trimIndent()
    }

    private fun htmlEscapeAttr(value: String): String =
        value.replace("&", "&amp;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
}
