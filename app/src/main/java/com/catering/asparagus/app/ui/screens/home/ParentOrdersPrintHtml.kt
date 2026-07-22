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
                    <span class="group-title">${group.title.uppercase(Locale.getDefault()).htmlEscaped()} (${group.eaterCount})</span>
                  </header>
                  <table class="orders-table">
                    <colgroup>
                      <col class="col-eater">
                      <col class="col-category">
                      <col class="col-position">
                    </colgroup>
                    <thead>
                      <tr>
                        <th>Дитина</th>
                        <th>Категорія</th>
                        <th>Позиція</th>
                      </tr>
                    </thead>
                    <tbody>
                """.trimIndent()
            )
            group.eaters.forEach { eater ->
                val rows = eater.subgroups.ifEmpty {
                    listOf(ParentManagementOrderSubgroup(title = "", itemNames = emptyList()))
                }
                rows.forEachIndexed { index, subgroup ->
                    append("<tr>")
                    if (index == 0) {
                        append(
                            """<td class="eater-name-cell" rowspan="${rows.size}">${eater.fullName.htmlEscaped()}</td>"""
                        )
                    }
                    append("""<td class="category-cell">${subgroup.title.htmlEscaped()}</td>""")
                    append(
                        """<td class="position-cell">${subgroup.itemNames.joinToString(", ").htmlEscaped()}</td>"""
                    )
                    append("</tr>")
                }
            }
            append("</tbody></table></section>")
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
              margin-bottom: 12px;
            }
            .report-date {
              font-size: 20pt;
              font-weight: 700;
              margin: 0 0 4px;
              color: #111;
            }
            .report-meta {
              display: flex;
              flex-wrap: wrap;
              gap: 8px 20px;
              margin: 0;
              color: #555;
              font-size: 10pt;
            }
            .meal-title {
              font-size: 14pt;
              font-weight: 700;
              color: #2D7A32;
              margin: 0 0 14px;
            }
            .group {
              break-inside: avoid-page;
              margin-bottom: 14px;
              border: 1px solid #d0d0d0;
              border-radius: 10px;
              overflow: hidden;
            }
            .group-header {
              background: #2D7A32;
              color: #fff;
              padding: 8px 12px;
              font-weight: 700;
            }
            .orders-table {
              width: 100%;
              border-collapse: collapse;
              table-layout: fixed;
            }
            .col-eater { width: 30%; }
            .col-category { width: 25%; }
            .col-position { width: 45%; }
            .orders-table th {
              background: #eee;
              color: #555;
              text-transform: uppercase;
              font-size: 8.5pt;
              font-weight: 700;
              text-align: left;
              padding: 8px 10px;
              border: 1px solid #ddd;
            }
            .orders-table td {
              padding: 8px 10px;
              border: 1px solid #ddd;
              vertical-align: top;
              font-size: 10pt;
            }
            .eater-name-cell { font-weight: 600; }
            .category-cell { color: #A24D4D; font-weight: 600; }
          </style>
        </head>
        <body>
          <header class="report-header">
            <h1 class="report-date">${document.dateLabel.htmlEscaped()}</h1>
            <p class="report-meta">
              <span>${document.eatersCountLabel.htmlEscaped()}</span>
              <span>${document.itemsCountLabel.htmlEscaped()}</span>
            </p>
          </header>
          <h2 class="meal-title">${document.mealName.htmlEscaped()}</h2>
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
