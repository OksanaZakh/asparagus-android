package com.catering.asparagus.app.domain.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstitutionStaffEaterTest {

    @Test
    fun isInstitutionStaffEater_whenEaterGroupHasStaffFlag_returnsTrue() {
        val groups = listOf(
            EaterGroup(id = 10, name = "Персонал", schoolId = 5, staff = 1),
            EaterGroup(id = 3, name = "1-A", schoolId = 5, staff = 0)
        )
        val eater = Eater(
            id = 1,
            name = "A",
            surname = "B",
            patronymic = "C",
            eaterGroupId = 10,
            menuTypesId = 1,
            active = true
        )
        assertTrue(eater.isInstitutionStaffEater(groups))
    }

    @Test
    fun isInstitutionStaffEater_whenEaterInNonStaffGroup_returnsFalse() {
        val groups = listOf(
            EaterGroup(id = 10, name = "Персонал", schoolId = 5, staff = 1),
            EaterGroup(id = 3, name = "1-A", schoolId = 5, staff = 0)
        )
        val eater = Eater(
            id = 1,
            name = "A",
            surname = "B",
            patronymic = "C",
            eaterGroupId = 3,
            menuTypesId = 1,
            active = true
        )
        assertFalse(eater.isInstitutionStaffEater(groups))
    }

    @Test
    fun isInstitutionStaffEater_whenGroupsEmpty_returnsFalse() {
        val eater = Eater(
            id = 1,
            name = "A",
            surname = "B",
            patronymic = "C",
            eaterGroupId = 10,
            menuTypesId = 1,
            active = true
        )
        assertFalse(eater.isInstitutionStaffEater(emptyList()))
    }
}
