package com.catering.asparagus.domain.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstitutionStaffEaterTest {

    @Test
    fun isInstitutionStaffEater_whenGroupIdMatches_returnsTrue() {
        val eater = Eater(
            id = 1,
            name = "A",
            surname = "B",
            patronymic = "C",
            eaterGroupId = INSTITUTION_STAFF_EATER_GROUP_ID,
            menuTypesId = 1,
            active = true
        )
        assertTrue(eater.isInstitutionStaffEater())
    }

    @Test
    fun isInstitutionStaffEater_whenGroupIdDiffers_returnsFalse() {
        val eater = Eater(
            id = 1,
            name = "A",
            surname = "B",
            patronymic = "C",
            eaterGroupId = 2,
            menuTypesId = 1,
            active = true
        )
        assertFalse(eater.isInstitutionStaffEater())
    }
}
