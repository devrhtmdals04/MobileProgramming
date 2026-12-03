package com.mope.app.ui.screens.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mope.app.R
import com.mope.app.data.model.Club
import com.mope.app.data.mock.MockData
import com.mope.app.ui.components.GrooBadge
import com.mope.app.ui.components.GrooHeader
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.GrooSearchField
import com.mope.app.ui.components.LoadState
import com.mope.app.ui.components.SortMenu
import com.mope.app.ui.components.compareKorean
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.components.RecommendCount
import com.mope.app.ui.components.StateContent
import com.mope.app.ui.components.UnderlineTabs
import com.mope.app.ui.components.categoryForKind
import com.mope.app.ui.components.clubKind
import com.mope.app.ui.components.focusLabel
import com.mope.app.domain.recruitStatusLabel
import com.mope.app.ui.screens.home.coverFor
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooBlueChip
import com.mope.app.ui.theme.GrooBlueWash
import com.mope.app.ui.theme.GrooField
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooLine
import com.mope.app.ui.theme.GrooLineBlue
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooWhite
import com.mope.app.ui.theme.MopeTheme

private val kindTabs = listOf("전체", "중앙동아리", "과/단과대 동아리", "소모임")
private val searchCovers = listOf(R.drawable.img_search_1, R.drawable.img_search_2, R.drawable.img_search_3)

@Composable
fun SearchScreen(
    state: LoadState<List<Club>>,
    query: String,
    category: String?,
    onQuery: (String) -> Unit,
    onCategory: (String?) -> Unit,
    onRetry: () -> Unit,
    onClub: (String) -> Unit,
    categories: List<String> = listOf("문화", "학술", "운동"),
    onBack: () -> Unit = {},
    savedIds: Set<String> = emptySet(),
    onToggleSave: (String) -> Unit = {},
    onSurvey: () -> Unit = {},
) {
    var beginnerOnly by rememberSaveable { mutableStateOf(false) }
    var detailOpen by rememberSaveable { mutableStateOf(false) }
    var focus by rememberSaveable { mutableStateOf("") }
    var recruitFilter by rememberSaveable { mutableStateOf("전체") }
    var sort by rememberSaveable { mutableStateOf("관련도순") }
    val selectedKind = kindTabs.indexOfFirst { categoryForKind(it) == category }.let { if (it < 0) 0 else it }
    val detailCount = (if (category != null) 1 else 0) + (if (focus.isNotEmpty()) 1 else 0) + (if (recruitFilter != "전체") 1 else 0)
    fun resetFilters() {
        beginnerOnly = false
        focus = ""
        recruitFilter = "전체"
        onQuery("")
        onCategory(null)
    }
    Column(Modifier.fillMaxSize().background(GrooBackground)) {
        GrooHeader("모임 찾기", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(horizontal = 24.dp).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GrooSearchField(query, onQuery, "이름, 취미동아리, 모집 중처럼 찾아보세요")
                UnderlineTabs(kindTabs, selectedKind) { index -> onCategory(categoryForKind(kindTabs[index])) }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pill("모집 중", recruitFilter == "모집 중") { recruitFilter = if (recruitFilter == "모집 중") "전체" else "모집 중" }
                    Pill("초보 가능", beginnerOnly) { beginnerOnly = !beginnerOnly }
                    GrooIcon(
                        R.drawable.ic_sliders,
                        "세부검색",
                        18.dp,
                        if (detailOpen || detailCount > 0) GrooBlue else GrooMuted,
                        Modifier.quietClick { detailOpen = !detailOpen },
                    )
                }
                if (detailOpen) TagSearch(kindTabs[selectedKind], focus, recruitFilter, onCategory, { focus = it }, { recruitFilter = it }, ::resetFilters)
            }
            Column(Modifier.padding(horizontal = 20.dp).padding(top = 18.dp, bottom = 28.dp)) {
                if (state == LoadState.Empty && (query.isNotBlank() || category != null)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("검색 결과가 없어요. 다른 키워드나 분류로 찾아보세요.", color = GrooMuted, fontSize = 13.sp)
                        Text("검색 조건 초기화", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.clickable { resetFilters() })
                    }
                } else StateContent(state, onRetry) { clubs ->
                    val shown = clubs.filter { club ->
                        (focus.isEmpty() || club.focus == focus) &&
                            (recruitFilter == "전체" || club.recruiting == (recruitFilter == "모집 중")) &&
                            (!beginnerOnly || club.recruitment.contains("초보") || club.description.contains("초보"))
                    }
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("검색 결과", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${shown.size}", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        SortMenu(listOf("관련도순", "추천순", "이름순"), sort) { sort = it }
                    }
                    val ordered = when (sort) {
                        "이름순" -> shown.sortedWith { left, right -> compareKorean(left.name, right.name) }
                        "추천순" -> shown.sortedByDescending { it.recommendations }
                        else -> shown.sortedByDescending { relevance(it, query) }
                    }
                    if (ordered.isEmpty()) Text("조건에 맞는 모임이 없어요.", color = GrooMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp))
                    ordered.forEachIndexed { index, club ->
                        SearchResult(club, searchCovers.getOrElse(index) { coverFor(club.id) }, club.id in savedIds, { onToggleSave(club.id) }) { onClub(club.id) }
                        if (index != ordered.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(GrooLine))
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 18.dp).clip(RoundedCornerShape(12.dp)).background(GrooBlueWash).clickable(onClick = onSurvey).padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("더 가벼운 만남을 찾나요?\n사진 소모임도 둘러보세요.", color = GrooMuted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                        GrooIcon(R.drawable.ic_arrow_right, null, 18.dp, GrooBlue)
                    }
                }
            }
        }
    }
}

private fun relevance(club: Club, query: String): Int {
    val keyword = query.trim()
    if (keyword.isEmpty()) return 0
    return when {
        club.name.equals(keyword, ignoreCase = true) -> 4
        club.name.startsWith(keyword, ignoreCase = true) -> 3
        club.name.contains(keyword, ignoreCase = true) -> 2
        tagLabels(club).any { it.equals(keyword, ignoreCase = true) } -> 2
        tagLabels(club).any { it.contains(keyword, ignoreCase = true) } -> 1
        club.description.contains(keyword, ignoreCase = true) -> 1
        else -> 0
    }
}

private fun tagLabels(club: Club) = listOf(clubKind(club.category), focusLabel(club.focus), recruitStatusLabel(club.recruiting))

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagSearch(
    kind: String,
    focus: String,
    recruitFilter: String,
    onKind: (String?) -> Unit,
    onFocus: (String) -> Unit,
    onRecruit: (String) -> Unit,
    onReset: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).border(1.dp, GrooLine, RoundedCornerShape(16.dp))
            .background(GrooWhite).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("태그로 찾기", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        TagGroup("모임 구분", kindTabs, kind) { onKind(categoryForKind(it)) }
        TagGroup("활동 성격", listOf("전체", "취미동아리", "학술동아리"), if (focus.isEmpty()) "전체" else focusLabel(focus)) {
            onFocus(when (it) {
                "학술동아리" -> "학술"
                "취미동아리" -> "취미"
                else -> ""
            })
        }
        TagGroup("모집 상태", listOf("전체", "모집 중", "모집 마감"), recruitFilter, onRecruit)
        Text("조건 초기화", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onReset))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagGroup(title: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = GrooMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            options.forEach { option -> Pill(option, option == selected) { onSelect(option) } }
        }
    }
}

@Composable
private fun SearchResult(club: Club, image: Int, saved: Boolean, onSave: () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(image), club.name,
            Modifier.size(92.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    club.name,
                    color = GrooInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).clickable(onClick = onClick),
                )
                GrooIcon(
                    if (saved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                    if (saved) "찜 해제" else "찜하기",
                    18.dp,
                    if (saved) GrooBlue else GrooMuted,
                    Modifier.padding(start = 10.dp).quietClick(onClick = onSave),
                )
            }
            Column(Modifier.clickable(onClick = onClick), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(club.description, color = GrooInk, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 19.sp, maxLines = 2)
                Text("${clubKind(club.category)} · ${focusLabel(club.focus)} · ${club.recruitment}", color = GrooMuted, fontSize = 12.sp)
                RecommendCount(club.recommendations)
                GrooBadge(recruitStatusLabel(club.recruiting), if (club.recruiting == true) GrooBlueChip else GrooField, if (club.recruiting == true) GrooBlue else GrooMuted)
            }
        }
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(100.dp)
    Text(
        if (selected) "✓ $text" else text,
        modifier = Modifier.clip(shape).then(
            if (selected) Modifier.background(GrooBlueChip) else Modifier.border(1.dp, GrooLineBlue, shape),
        ).clickable(onClick = onClick).padding(horizontal = 11.dp, vertical = 9.dp),
        color = if (selected) GrooBlue else GrooMuted,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        fontSize = 11.sp,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun SearchPreview() = MopeTheme {
    SearchScreen(LoadState.Content(MockData.clubs), "사진", "문화", {}, {}, {}, {})
}
