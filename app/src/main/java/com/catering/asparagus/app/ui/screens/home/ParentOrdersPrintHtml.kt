package com.catering.asparagus.app.ui.screens.home

import java.util.Locale

data class ParentOrdersPrintDocument(
    val dateLabel: String,
    val mealName: String,
    val eatersCountLabel: String,
    val itemsCountLabel: String,
    val groups: List<ParentOrdersPrintGroup>,
)

data class ParentOrdersPrintGroup(
    val title: String,
    val eaterCount: Int,
    val eaters: List<ParentOrdersPrintEater>,
)

data class ParentOrdersPrintEater(
    val fullName: String,
    val subgroups: List<ParentManagementOrderSubgroup>,
)

fun buildParentOrdersPrintDocument(
    dateLabel: String,
    mealName: String,
    eatersCountLabel: String,
    itemsCountLabel: String,
    content: ParentManagementContent,
): ParentOrdersPrintDocument = ParentOrdersPrintDocument(
    dateLabel = dateLabel,
    mealName = mealName,
    eatersCountLabel = eatersCountLabel,
    itemsCountLabel = itemsCountLabel,
    groups = content.eaterGroups.map { section ->
        ParentOrdersPrintGroup(
            title = section.title,
            eaterCount = section.eaterCount,
            eaters = section.eaters.map { eater ->
                ParentOrdersPrintEater(
                    fullName = eater.fullName,
                    subgroups = eater.subgroups,
                )
            },
        )
    },
)

fun buildParentOrdersPrintHtml(document: ParentOrdersPrintDocument): String {
    val groupsHtml = buildString {
        document.groups.forEach { group ->
            append(
                """
                <section class="group">
                  <header class="group-header">
                    <span class="group-title">${group.title.uppercase(Locale.getDefault()).htmlEscaped()}</span>
                    <span class="group-count">${group.eaterCount}</span>
                  </header>
                  <div class="group-body">
                """.trimIndent()
            )
            group.eaters.forEach { eater ->
                append("""<div class="eater">""")
                append("""<p class="eater-name">${eater.fullName.htmlEscaped()}</p>""")
                eater.subgroups.forEach { subgroup ->
                    append("""<p class="subgroup-title">${subgroup.title.htmlEscaped()}</p>""")
                    append("""<ul class="item-list">""")
                    subgroup.itemNames.forEach { itemName ->
                        append("""<li>${itemName.htmlEscaped()}</li>""")
                    }
                    append("</ul>")
                }
                append("</div>")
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
          <title>${document.mealName.htmlEscaped()} — ${document.dateLabel.htmlEscaped()}</title>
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
              display: flex;
              flex-wrap: wrap;
              gap: 8px 16px;
              margin: 0;
              color: #333;
            }
            .report-meta span { font-weight: 600; }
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
              background: #2D7A32;
              color: #fff;
              padding: 8px 12px;
              font-weight: 700;
            }
            .group-body { padding: 10px 12px 4px; }
            .eater {
              break-inside: avoid-page;
              margin-bottom: 10px;
              padding-bottom: 8px;
              border-bottom: 1px solid #eee;
            }
            .eater:last-child { border-bottom: none; margin-bottom: 0; }
            .eater-name {
              font-weight: 700;
              margin: 0 0 6px;
            }
            .subgroup-title {
              color: #A24D4D;
              font-weight: 600;
              font-size: 10pt;
              margin: 0 0 4px;
            }
            .item-list {
              margin: 0 0 8px 18px;
              padding: 0;
            }
            .item-list li { margin-bottom: 2px; }
          </style>
        </head>
        <body>
          <header class="report-header">
            <h1 class="report-title">${document.mealName.htmlEscaped()}</h1>
            <p class="report-meta">
              <span>${document.dateLabel.htmlEscaped()}</span>
            </p>
          </header>
          <div class="summary-row">
            <div class="summary-card">
              <p class="summary-value">${document.eatersCountLabel.htmlEscaped()}</p>
            </div>
            <div class="summary-card">
              <p class="summary-value">${document.itemsCountLabel.htmlEscaped()}</p>
            </div>
          </div>
          $groupsHtml
        </body>
        </html>
    """.trimIndent()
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
