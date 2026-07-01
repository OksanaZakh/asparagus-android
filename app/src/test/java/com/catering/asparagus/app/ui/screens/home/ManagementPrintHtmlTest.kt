package com.catering.asparagus.app.ui.screens.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManagementPrintHtmlTest {

    @Test
    fun buildManagementPrintHtml_singleDay_includesSummaryAndDishRows() {
        val document = ManagementPrintDocument(
            title = "Статистика замовлень",
            periodLabel = "01.06.2026 - 01.06.2026",
            totalOrdersLabel = "Страв: 3",
            totalCostLabel = "Вартість: 30,00 грн",
            sections = listOf(
                ManagementEatingSection(
                    eatingId = 1,
                    title = "Сніданок",
                    orderedTotal = 3,
                    priceTotalCents = 3_000,
                    groups = listOf(
                        ManagementDishTypeGroup(
                            dishTypeName = "Основна • Основне",
                            items = listOf(
                                ManagementDishRow(
                                    id = 1,
                                    name = "Каша",
                                    ordered = 3,
                                    portionOutput = "200 г",
                                    menuTypeId = 1,
                                )
                            ),
                        )
                    ),
                    isDimmed = false,
                )
            ),
            isMultiDay = false,
            ordersUnitLabel = "шт",
            noOrdersInSectionLabel = "Немає замовлень",
        )

        val html = buildManagementPrintHtml(document)

        assertTrue(html.contains("Статистика замовлень"))
        assertTrue(html.contains("01.06.2026 - 01.06.2026"))
        assertTrue(html.contains("Страв: 3"))
        assertTrue(html.contains("СНІДАНОК"))
        assertTrue(html.contains("Каша"))
        assertTrue(html.contains("200 г"))
    }

    @Test
    fun buildManagementPrintHtml_multiDay_includesDayHeaders() {
        val document = ManagementPrintDocument(
            title = "Статистика замовлень",
            periodLabel = "02.06.2026 - 03.06.2026",
            totalOrdersLabel = "Страв: 5",
            totalCostLabel = "Вартість: 50,00 грн",
            sections = listOf(
                ManagementEatingSection(
                    eatingId = 1,
                    title = "Сніданок",
                    orderedTotal = 5,
                    priceTotalCents = 5_000,
                    groups = emptyList(),
                    dayBreakdown = listOf(
                        ManagementDayBreakdown(
                            date = "2026-06-02",
                            dateLabel = "02.06.2026",
                            orderedTotal = 2,
                            priceTotalCents = 2_000,
                            groups = listOf(
                                ManagementDishTypeGroup(
                                    dishTypeName = "Основна • Основне",
                                    items = listOf(
                                        ManagementDishRow(
                                            id = 1,
                                            name = "Каша",
                                            ordered = 2,
                                            portionOutput = "200 г",
                                            menuTypeId = 1,
                                        )
                                    ),
                                )
                            ),
                        ),
                        ManagementDayBreakdown(
                            date = "2026-06-03",
                            dateLabel = "03.06.2026",
                            orderedTotal = 3,
                            priceTotalCents = 3_000,
                            groups = listOf(
                                ManagementDishTypeGroup(
                                    dishTypeName = "Основна • Основне",
                                    items = listOf(
                                        ManagementDishRow(
                                            id = 2,
                                            name = "Сирники",
                                            ordered = 3,
                                            portionOutput = "150 г",
                                            menuTypeId = 1,
                                        )
                                    ),
                                )
                            ),
                        ),
                    ),
                    isDimmed = false,
                )
            ),
            isMultiDay = true,
            ordersUnitLabel = "шт",
            noOrdersInSectionLabel = "Немає замовлень",
        )

        val html = buildManagementPrintHtml(document)

        assertTrue(html.contains("02.06.2026"))
        assertTrue(html.contains("03.06.2026"))
        assertTrue(html.contains("Каша"))
        assertTrue(html.contains("Сирники"))
    }

    @Test
    fun buildManagementPrintHtml_escapesUnsafeCharacters() {
        val document = ManagementPrintDocument(
            title = "Stats <script>",
            periodLabel = "01.06.2026",
            totalOrdersLabel = "Страв: 1",
            totalCostLabel = "Вартість: 10,00 грн",
            sections = listOf(
                ManagementEatingSection(
                    eatingId = 1,
                    title = "Meal & Co",
                    orderedTotal = 1,
                    priceTotalCents = 1_000,
                    groups = listOf(
                        ManagementDishTypeGroup(
                            dishTypeName = "Type \"A\"",
                            items = listOf(
                                ManagementDishRow(
                                    id = 1,
                                    name = "Item <b>",
                                    ordered = 1,
                                    portionOutput = "",
                                    menuTypeId = 1,
                                )
                            ),
                        )
                    ),
                    isDimmed = false,
                )
            ),
            isMultiDay = false,
            ordersUnitLabel = "шт",
            noOrdersInSectionLabel = "Немає замовлень",
        )

        val html = buildManagementPrintHtml(document)

        assertTrue(html.contains("Stats &lt;script&gt;"))
        assertTrue(html.contains("MEAL &amp; CO"))
        assertTrue(html.contains("Type &quot;A&quot;"))
        assertTrue(html.contains("Item &lt;b&gt;"))
        assertFalse(html.contains("<script>"))
    }
}
