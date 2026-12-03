package com.mope.app.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.activity.compose.BackHandler
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.mope.app.ui.components.recruitStatusLabel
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
    onSearch: () -> Unit = {},
    onSurvey: () -> Unit = {},
) {
    var kind by rememberSaveable { mutableIntStateOf(0) }
    var sort by rememberSaveable { mutableStateOf("추천순") }
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showNotifications) { showNotifications = false }
    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().background(GrooBackground).verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().height(57.dp).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("그루", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 25.sp)
            Box(Modifier.padding(horizontal = 8.dp).size(width = 1.dp, height = 14.dp).background(GrooLine))
            Text("숭실대학교", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            GrooIcon(R.drawable.ic_chevron_down, null, 14.dp, GrooInk)
            Box(Modifier.weight(1f))
            GrooIcon(R.drawable.ic_bell, "알림", 22.dp, GrooInk, Modifier.quietClick { showNotifications = true })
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
                    val count = posts?.count { post -> clubs.find { it.id == post.clubId }?.recruiting != false }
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
    AnimatedVisibility(visible = showNotifications, enter = fadeIn(tween(200)), exit = fadeOut(tween(180))) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f)).quietClick { showNotifications = false })
    }
    AnimatedVisibility(
        visible = showNotifications,
        modifier = Modifier.align(Alignment.CenterEnd),
        enter = slideInHorizontally(tween(280)) { it },
        exit = slideOutHorizontally(tween(220)) { it },
    ) {
        NotificationPanel { showNotifications = false }
    }
    }
}

@Composable
private fun NotificationPanel(onClose: () -> Unit) {
    Column(Modifier.fillMaxHeight().width(312.dp).background(GrooWhite)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 22.dp, end = 12.dp, top = 18.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("알림", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            GrooIcon(R.drawable.ic_circle_x, "닫기", 20.dp, GrooMuted, Modifier.quietClick(onClick = onClose))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(GrooLine))
        Box(Modifier.fillMaxSize().padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
            Text("알림이 없어요.", color = GrooMuted, fontSize = 14.sp)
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
            GrooBadge(recruitStatusLabel(club?.recruiting ?: true), closed = club?.recruiting == false, modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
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
                GrooBadge(recruitStatusLabel(club.recruiting), closed = !club.recruiting)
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
