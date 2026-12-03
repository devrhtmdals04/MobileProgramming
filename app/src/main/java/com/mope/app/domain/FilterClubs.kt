package com.mope.app.domain

import com.mope.app.data.model.Club

fun filterClubs(clubs: List<Club>, query: String, category: String?): List<Club> {
    val keyword = query.trim()
    return clubs.filter { club ->
        (category == null || club.category == category) && club.matchesKeyword(keyword)
    }
}

private fun Club.matchesKeyword(keyword: String): Boolean {
    if (keyword.isEmpty()) return true
    val fields = listOf(name, description, recruitment) + tagLabels()
    return fields.any { it.contains(keyword, ignoreCase = true) }
}

private fun Club.tagLabels(): List<String> = listOf(
    when (category) {
        "문화" -> "중앙동아리"
        "학술" -> "과/단과대 동아리"
        "운동" -> "소모임"
        else -> category
    },
    if (focus == "학술") "학술동아리" else "취미동아리",
    if (recruiting) "모집 중" else "모집 마감",
)
