package com.catering.asparagus.app.ui.screens.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentOrdersPrintHtmlTest {

    @Test
    fun buildParentOrdersPrintHtml_includesHeaderSummaryAndGroupedItems() {
        val document = ParentOrdersPrintDocument(
            dateLabel = "22.06.2026",
            mealName = "Сніданок",
            eatersCountLabel = "Їдоків: 1",
            itemsCountLabel = "Позицій: 2",
            groups = listOf(
                ParentOrdersPrintGroup(
                    title = "1 КЛАС",
                    eaterCount = 1,
                    eaters = listOf(
                        ParentOrdersPrintEater(
                            fullName = "Іваненко Марія",
                            subgroups = listOf(
                                ParentManagementOrderSubgroup(
                                    title = "Напій",
                                    itemNames = listOf("Чай чорний"),
                                ),
                                ParentManagementOrderSubgroup(
                                    title = "Основна",
                                    itemNames = listOf("Тост з маслом"),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )

        val html = buildParentOrdersPrintHtml(document)

        assertTrue(html.contains("Сніданок"))
        assertTrue(html.contains("22.06.2026"))
        assertTrue(html.contains("Їдоків: 1"))
        assertTrue(html.contains("Позицій: 2"))
        assertTrue(html.contains("1 КЛАС"))
        assertTrue(html.contains("Іваненко Марія"))
        assertTrue(html.contains("Напій"))
        assertTrue(html.contains("Чай чорний"))
        assertTrue(html.contains("Основна"))
        assertTrue(html.contains("Тост з маслом"))
    }

    @Test
    fun buildParentOrdersPrintHtml_escapesUnsafeCharacters() {
        val document = ParentOrdersPrintDocument(
            dateLabel = "22.06.2026",
            mealName = "Meal <script>",
            eatersCountLabel = "Їдоків: 1",
            itemsCountLabel = "Позицій: 1",
            groups = listOf(
                ParentOrdersPrintGroup(
                    title = "Group & Co",
                    eaterCount = 1,
                    eaters = listOf(
                        ParentOrdersPrintEater(
                            fullName = "Test \"User\"",
                            subgroups = listOf(
                                ParentManagementOrderSubgroup(
                                    title = "Cat",
                                    itemNames = listOf("Item <b>bold</b>"),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )

        val html = buildParentOrdersPrintHtml(document)

        assertTrue(html.contains("Meal &lt;script&gt;"))
        assertTrue(html.contains("GROUP &amp; CO"))
        assertTrue(html.contains("Test &quot;User&quot;"))
        assertTrue(html.contains("Item &lt;b&gt;bold&lt;/b&gt;"))
        assertFalse(html.contains("<script>"))
    }
}
