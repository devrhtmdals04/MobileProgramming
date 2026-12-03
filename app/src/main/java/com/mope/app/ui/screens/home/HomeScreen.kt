package com.mope.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mope.app.data.repository.RequestRepository
import kotlinx.coroutines.flow.catch
import com.mope.app.data.model.RequestStatus
import com.mope.app.R
import com.mope.app.data.model.Club
import com.mope.app.data.model.Promotion
import com.mope.app.data.mock.MockData
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.GrooSearchField
import com.mope.app.ui.components.SortMenu
import com.mope.app.ui.components.compareKorean
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.components.RecommendCount
import com.mope.app.ui.components.LoadState
import com.mope.app.ui.components.StateContent
import com.mope.app.ui.components.UnderlineTabs
import com.mope.app.ui.components.clubKind
import com.mope.app.ui.components.focusLabel
import com.mope.app.domain.recruitStatusLabel
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooBlueWash
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooLine
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooWhite
import com.mope.app.ui.theme.MopeTheme

private val kinds = listOf("전체", "중앙동아리", "과/단과대 동아리", "소모임")

fun coverFor(id: String): Int = when (id) {
    "photo", "p1" -> R.drawable.img_feed_photo
    "code", "p2" -> R.drawable.img_feed_code
    "run" -> R.drawable.img_feed_run
    else -> R.drawable.img_feed_band
}

@Composable
fun HomeScreen(
    state: LoadState<List<Promotion>>,
    onRetry: () -> Unit,
    onPromotion: (String) -> Unit,
    clubs: List<Club> = emptyList(),
    greeting: String = "방문자",
    savedIds: Set<String> = emptySet(),
    onToggleSave: (String) -> Unit = {},
    onNotifications: () -> Unit = {},
    onSearch: () -> Unit = {},
    onSurvey: () -> Unit = {},
) {
    var kind by rememberSaveable { mutableIntStateOf(0) }
    var sort by rememberSaveable { mutableStateOf("추천순") }
    Column(Modifier.fillMaxSize().background(GrooBackground).verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().height(57.dp).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("그루", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 25.sp)
            Box(Modifier.padding(horizontal = 8.dp).size(width = 1.dp, height = 14.dp).background(GrooLine))
            Text("숭실대학교", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            GrooIcon(R.drawable.ic_chevron_down, null, 14.dp, GrooInk)
            Box(Modifier.weight(1f))
            GrooIcon(R.drawable.ic_bell, "알림", 22.dp, GrooInk, Modifier.quietClick(onClick = onNotifications))
        }
        Column(Modifier.padding(horizontal = 24.dp).padding(top = 14.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${greeting}님, 반가워요!", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("학교생활이 더 즐거워질,\n나의 모임 찾기", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 35.sp)
            }
            GrooSearchField("", {}, "동아리 이름, 관심 분야로 찾아보세요", onClick = onSearch)
            UnderlineTabs(kinds, kind) { kind = it }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(GrooBlueWash).clickable(onClick = onSurvey).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("새로운 취향이 자라는 가을", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    val posts = (state as? LoadState.Content)?.value
                    val count = posts?.map { it.clubId }?.distinct()?.count { id -> clubs.any { it.id == id && it.recruiting == true } }
                    Text(if (count == null) "지금 모집 중인 모임을 만나보세요" else "지금 모집 중인 ${count}개의 모임을 만나보세요", color = GrooBlue, fontSize = 11.sp)
                }
                GrooIcon(R.drawable.ic_sprout, null, 31.dp, GrooBlue)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("지금, 함께할 모임", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                SortMenu(listOf("추천순", "이름순"), sort) { sort = it }
            }
            StateContent(state, onRetry) { posts ->
                val selected = kinds[kind]
                val visible = posts.filter { selected == "전체" || clubKind(clubs.find { club -> club.id == it.clubId }?.category ?: "") == selected }
                    .let { list ->
                        if (sort == "이름순") list.sortedWith { left, right ->
                            val leftName = clubs.find { it.id == left.clubId }?.name ?: left.title
                            val rightName = clubs.find { it.id == right.clubId }?.name ?: right.title
                            compareKorean(leftName, rightName)
                        } else list.sortedByDescending { post -> clubs.find { it.id == post.clubId }?.recommendations ?: 0 }
                    }
                if (visible.isEmpty()) Text("이 구분의 모임이 아직 없어요.", color = GrooMuted, fontSize = 13.sp)
                visible.forEach { post ->
                    val club = clubs.find { it.id == post.clubId }
                    val compact = clubKind(club?.category ?: "") == "소모임" || clubKind(club?.category ?: "") == "과/단과대 동아리"
                    if (compact && club != null) CompactCard(club, post, onPromotion)
                    else FeatureCard(post, club, post.clubId in savedIds, { onToggleSave(post.clubId) }) { onPromotion(post.id) }
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(post: Promotion, club: Club?, saved: Boolean, onSave: () -> Unit, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(1.dp, GrooLine, RoundedCornerShape(18.dp)).background(GrooWhite),
    ) {
        Box(Modifier.fillMaxWidth().height(180.dp)) {
            Image(
                painterResource(coverFor(post.clubId)), post.title,
                Modifier.fillMaxSize().clickable(onClick = onClick),
                contentScale = ContentScale.Crop,
            )
            GrooBadge(recruitStatusLabel(club?.recruiting), closed = club?.recruiting != true, modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
            Box(
                Modifier.align(Alignment.TopEnd).padding(12.dp).size(40.dp).clip(CircleShape).background(GrooWhite).quietClick(onClick = onSave),
                contentAlignment = Alignment.Center,
            ) {
                GrooIcon(if (saved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark, if (saved) "찜 해제" else "찜하기", 17.dp, if (saved) GrooBlue else GrooInk)
            }
        }
        Column(Modifier.clickable(onClick = onClick).padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("${club?.let { "${clubKind(it.category)} · ${focusLabel(it.focus)}" } ?: "모임"} · ${club?.name ?: post.clubId}", color = GrooMuted, fontSize = 11.sp)
            Text(post.title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 25.sp)
            Text(post.body, color = GrooMuted, fontSize = 11.sp)
            RecommendCount(club?.recommendations ?: 0)
        }
    }
}

@Composable
private fun CompactCard(club: Club, post: Promotion, onPromotion: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(1.dp, GrooLine, RoundedCornerShape(18.dp)).background(GrooWhite)
            .clickable { onPromotion(post.id) }.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        Image(painterResource(coverFor(club.id)), club.name, Modifier.size(width = 86.dp, height = 94.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("${clubKind(club.category)} · ${focusLabel(club.focus)} · ${club.name}", color = GrooMuted, fontSize = 11.sp)
            Text(post.title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                GrooBadge(recruitStatusLabel(club.recruiting), closed = club.recruiting != true)
                RecommendCount(club.recommendations)
            }
        }
    }
}

@Composable
private fun GrooBadge(text: String, modifier: Modifier = Modifier, closed: Boolean = false) {
    Text(
        text,
        modifier.clip(RoundedCornerShape(8.dp)).background(if (closed) GrooLine else GrooBlueWash).padding(horizontal = 9.dp, vertical = 4.dp),
        color = if (closed) GrooMuted else GrooBlue,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        maxLines = 1,
        softWrap = false,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun HomePreview() = MopeTheme {
    HomeScreen(LoadState.Content(MockData.promotions), {}, {}, MockData.clubs, "지우")
}

@Composable
fun MembershipNotifications(repository: RequestRepository, clubs: List<Club>, onHistory: () -> Unit) {
    var retry by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    val applications by remember(repository, retry) {
        repository.observeMyApplications().catch { failed = true }
    }.collectAsStateWithLifecycle(null)
    val decisions = applications.orEmpty().filter { it.status != RequestStatus.PENDING }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            failed -> Text("알림을 불러오지 못했어요. 다시 시도", Modifier.clickable { failed = false; retry++ })
            applications == null -> Text("알림을 불러오는 중이에요.")
            decisions.isEmpty() -> Text("아직 가입 심사 결과가 없어요.")
            else -> decisions.forEach { application ->
                val name = clubs.find { it.id == application.clubId }?.name ?: application.clubId
                val result = if (application.status == RequestStatus.APPROVED) "승인" else "반려"
                Text("$name 가입 신청이 ${result}됐어요.", Modifier.fillMaxWidth().clickable(onClick = onHistory).padding(8.dp))
            }
        }
    }
}
