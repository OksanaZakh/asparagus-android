package com.catering.asparagus.app.domain.util

object SemanticVersion {

    fun compare(left: String, right: String): Int {
        val leftParts = parse(left)
        val rightParts = parse(right)
        val maxLength = maxOf(leftParts.size, rightParts.size)
        for (index in 0 until maxLength) {
            val leftValue = leftParts.getOrElse(index) { 0 }
            val rightValue = rightParts.getOrElse(index) { 0 }
            if (leftValue != rightValue) {
                return leftValue.compareTo(rightValue)
            }
        }
        return 0
    }

    fun isLessThan(current: String, required: String): Boolean = compare(current, required) < 0

    private fun parse(version: String): List<Int> =
        version.split(".")
            .map { segment -> segment.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
}
