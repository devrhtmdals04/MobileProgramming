package com.mope.app.domain

import com.mope.app.data.mock.MockData
import org.junit.Assert.*
import org.junit.Test

class FilterClubsTest {
    @Test fun blankQueryReturnsAllClubs() {
        assertEquals(MockData.clubs, filterClubs(MockData.clubs, "  ", null))
    }
    @Test fun searchesDescriptionAndTrimsWhitespace() {
        assertEquals(listOf("code"), filterClubs(MockData.clubs, " 프로젝트 ", null).map { it.id })
    }
    @Test fun combinesCategoryAndName() {
        assertTrue(filterClubs(MockData.clubs, "사진", "운동").isEmpty())
        assertEquals(listOf("photo"), filterClubs(MockData.clubs, "사진", "문화").map { it.id })
    }
    @Test fun matchesTagLabels() {
        assertEquals(listOf("code"), filterClubs(MockData.clubs, "학술동아리", null).map { it.id })
        assertEquals(listOf("photo", "run"), filterClubs(MockData.clubs, "취미동아리", null).map { it.id })
        assertEquals(listOf("run"), filterClubs(MockData.clubs, "모집 마감", null).map { it.id })
        assertEquals(listOf("photo"), filterClubs(MockData.clubs, "중앙동아리", null).map { it.id })
    }
    @Test fun unknownRecruitmentIsNeitherOpenNorClosed() {
        val unknown = MockData.clubs.first().copy(recruiting = null, description = "지난 학기 모집 중 안내")
        assertTrue(filterClubs(listOf(unknown), "모집 중", null).isEmpty())
        assertTrue(filterClubs(listOf(unknown), "모집 마감", null).isEmpty())
        assertEquals(listOf(unknown), filterClubs(listOf(unknown), "모집 여부 미확인", null))
    }
    @Test fun officialDivisionIsIndependentOfClubKind() {
        val academic = MockData.clubs[1].copy(kind = "중앙동아리")
        val sports = MockData.clubs[2].copy(category = "체육", kind = "중앙동아리")
        val clubs = listOf(academic, sports)
        assertEquals(clubs, filterClubs(clubs, "", "중앙동아리"))
        assertEquals(listOf(sports), filterClubs(clubs, "체육", "중앙동아리"))
        assertTrue(filterClubs(clubs, "", "과/단과대 동아리").isEmpty())
    }

    @Test fun matchesLatinLettersIgnoringCase() {
        val clubs = listOf(MockData.clubs.first().copy(name = "Photo Club"))
        assertEquals(clubs, filterClubs(clubs, "PHOTO", null))
    }
}
