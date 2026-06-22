package com.catering.asparagus.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SemanticVersionTest {

    @Test
    fun compare_equalVersions_returnsZero() {
        assertEquals(0, SemanticVersion.compare("1.0.2", "1.0.2"))
    }

    @Test
    fun compare_patchDifference_returnsExpectedSign() {
        assertTrue(SemanticVersion.compare("1.0.1", "1.0.2") < 0)
        assertTrue(SemanticVersion.compare("1.0.3", "1.0.2") > 0)
    }

    @Test
    fun compare_minorDifference_returnsExpectedSign() {
        assertTrue(SemanticVersion.compare("1.0.0", "1.1.0") < 0)
        assertTrue(SemanticVersion.compare("1.2.0", "1.1.0") > 0)
    }

    @Test
    fun compare_missingSegments_treatedAsZero() {
        assertEquals(0, SemanticVersion.compare("1.0", "1.0.0"))
    }

    @Test
    fun isLessThan_currentBehindRequired_returnsTrue() {
        assertTrue(SemanticVersion.isLessThan("1.0.0", "1.0.1"))
    }

    @Test
    fun isLessThan_currentAheadOfRequired_returnsFalse() {
        assertFalse(SemanticVersion.isLessThan("1.0.2", "1.0.0"))
    }
}
