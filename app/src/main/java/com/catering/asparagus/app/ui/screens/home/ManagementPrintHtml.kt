package com.catering.asparagus.app.ui.screens.home

import java.text.NumberFormat
import java.util.Locale

data class ManagementPrintDocument(
    val title: String,
    val periodLabel: String,
    val totalOrdersLabel: String,
    val totalCostLabel: String,
    val sections: List<ManagementEatingSection>,
    val isMultiDay: Boolean,
    val ordersUnitLabel: String,
    val noOrdersInSectionLabel: String,
)

fun buildManagementPrintDocument(
    title: String,
    periodLabel: String,
    totalOrdersLabel: String,
    totalCostLabel: String,
    content: ManagementContent,
    ordersUnitLabel: String,
    noOrdersInSectionLabel: String,
): ManagementPrintDocument = ManagementPrintDocument(
    title = title,
    periodLabel = periodLabel,
    totalOrdersLabel = totalOrdersLabel,
    totalCostLabel = totalCostLabel,
    sections = content.sections,
    isMultiDay = content.isMultiDay,
    ordersUnitLabel = ordersUnitLabel,
    noOrdersInSectionLabel = noOrdersInSectionLabel,
)

fun buildManagementPrintHtml(document: ManagementPrintDocument): String {
    val sectionsHtml = buildString {
        document.sections.forEach { section ->
            append(
                """
                <section class="group">
                  <header class="group-header">
                    <span class="group-title">${section.title.uppercase(Locale.getDefault()).htmlEscaped()}</span>
                    <span class="group-count">${section.orderedTotal} ${document.ordersUnitLabel.htmlEscaped()} • ${formatManagementMoney(section.priceTotalCents).htmlEscaped()}</span>
                  </header>
                  <div class="group-body">
                """.trimIndent()
            )
            if (document.isMultiDay) {
                section.dayBreakdown.forEach { day ->
                    appendDayBlock(document, day)
                }
            } else {
                appendGroupsBlock(document, section.groups)
            }
            append("</div></section>")
        }
    }

    return """
        <!DOCTYPE html>
        <html lang="uk">
        <head>
          <meta charset="UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <title>${document.title.htmlEscaped()} — ${document.periodLabel.htmlEscaped()}</title>
          <style>
            @page { size: A4; margin: 12mm; }
            * { box-sizing: border-box; }
            body {
              font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
              font-size: 11pt;
              line-height: 1.4;
              color: #111;
              margin: 0;
              padding: 0;
            }
            .report-header {
              border-bottom: 2px solid #2D7A32;
              padding-bottom: 10px;
              margin-bottom: 14px;
            }
            .report-title {
              font-size: 18pt;
              font-weight: 700;
              margin: 0 0 4px;
              color: #2D7A32;
            }
            .report-meta {
              margin: 0;
              color: #333;
              font-weight: 600;
            }
            .summary-row {
              display: flex;
              gap: 12px;
              margin-bottom: 16px;
            }
            .summary-card {
              flex: 1;
              border: 1px solid #d0d0d0;
              border-radius: 8px;
              padding: 10px 12px;
              background: #fafafa;
            }
            .summary-value {
              font-size: 14pt;
              font-weight: 700;
              margin: 0;
            }
            .group {
              break-inside: avoid-page;
              margin-bottom: 14px;
              border: 1px solid #d0d0d0;
              border-radius: 10px;
              overflow: hidden;
            }
            .group-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              gap: 8px;
              background: #2D7A32;
              color: #fff;
              padding: 8px 12px;
              font-weight: 700;
            }
            .group-body { padding: 10px 12px 4px; }
            .day-block {
              break-inside: avoid-page;
              margin-bottom: 12px;
              padding-bottom: 8px;
              border-bottom: 1px solid #eee;
            }
            .day-block:last-child { border-bottom: none; margin-bottom: 0; }
            .day-title {
              font-weight: 700;
              margin: 0 0 6px;
              color: #333;
            }
            .day-stats {
              margin: 0 0 8px;
              color: #555;
              font-size: 10pt;
            }
            .dish-type-title {
              color: #A24D4D;
              font-weight: 600;
              font-size: 10pt;
              margin: 0 0 4px;
            }
            .item-row {
              display: flex;
              justify-content: space-between;
              gap: 12px;
              margin: 0 0 4px;
              padding-left: 8px;
            }
            .item-name { font-weight: 600; }
            .item-meta { color: #666; font-size: 10pt; }
            .empty-note {
              color: #666;
              font-style: italic;
              margin: 0 0 8px;
            }
          </style>
        </head>
        <body>
          <header class="report-header">
            <h1 class="report-title">${document.title.htmlEscaped()}</h1>
            <p class="report-meta">${document.periodLabel.htmlEscaped()}</p>
          </header>
          <div class="summary-row">
            <div class="summary-card">
              <p class="summary-value">${document.totalOrdersLabel.htmlEscaped()}</p>
            </div>
            <div class="summary-card">
              <p class="summary-value">${document.totalCostLabel.htmlEscaped()}</p>
            </div>
          </div>
          $sectionsHtml
        </body>
        </html>
    """.trimIndent()
}

private fun StringBuilder.appendDayBlock(
    document: ManagementPrintDocument,
    day: ManagementDayBreakdown,
) {
    append("""<div class="day-block">""")
    append("""<p class="day-title">${day.dateLabel.htmlEscaped()}</p>""")
    append(
        """<p class="day-stats">${day.orderedTotal} ${document.ordersUnitLabel.htmlEscaped()} • ${formatManagementMoney(day.priceTotalCents).htmlEscaped()}</p>"""
    )
    appendGroupsBlock(document, day.groups)
    append("</div>")
}

private fun StringBuilder.appendGroupsBlock(
    document: ManagementPrintDocument,
    groups: List<ManagementDishTypeGroup>,
) {
    if (groups.isEmpty()) {
        append("""<p class="empty-note">${document.noOrdersInSectionLabel.htmlEscaped()}</p>""")
        return
    }
    groups.forEach { group ->
        append("""<p class="dish-type-title">${group.dishTypeName.htmlEscaped()}</p>""")
        group.items.forEach { item ->
            append("""<div class="item-row">""")
            append("""<div>""")
            append("""<p class="item-name">${item.name.htmlEscaped()}</p>""")
            if (item.portionOutput.isNotBlank()) {
                append("""<p class="item-meta">${item.portionOutput.htmlEscaped()}</p>""")
            }
            append("</div>")
            append(
                """<span>${item.ordered} ${document.ordersUnitLabel.htmlEscaped()}</span>"""
            )
            append("</div>")
        }
    }
}

fun formatManagementMoney(cents: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("uk", "UA"))
    formatter.maximumFractionDigits = 2
    return formatter.format(cents / 100.0)
}

private fun String.htmlEscaped(): String = buildString(length) {
    for (ch in this@htmlEscaped) {
        when (ch) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            '\'' -> append("&#39;")
            else -> append(ch)
        }
    }
}
