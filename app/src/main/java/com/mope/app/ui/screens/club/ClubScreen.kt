package com.mope.app.ui.screens.club

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import com.mope.app.data.repository.RequestRepository
import com.mope.app.data.repository.RequestFailure
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mope.app.R
import com.mope.app.data.mock.MockData
import com.mope.app.ui.components.GrooBadge
import com.mope.app.ui.components.GrooButton
import com.mope.app.ui.components.GrooHeader
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.GrooOutlineButton
import com.mope.app.ui.components.GrooTextField
import com.mope.app.ui.components.LoadState
import com.mope.app.ui.components.StateContent
import com.mope.app.ui.components.focusLabel
import com.mope.app.domain.recruitStatusLabel
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.components.RecommendCount
import com.mope.app.ui.screens.home.coverFor
import com.mope.app.ui.theme.GrooAdmin
import com.mope.app.ui.theme.GrooAdminBg
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooField
import com.mope.app.ui.theme.GrooInfo
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooLine
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooPlaceholder
import com.mope.app.ui.theme.GrooSky
import com.mope.app.ui.theme.GrooWhite
import com.mope.app.ui.theme.MopeTheme



@Composable
fun ClubScreen(
    state: LoadState<DetailContent>,
    onBack: () -> Unit,
    onChat: (String) -> Unit,
    onApply: (String) -> Unit,
    onAdminRequest: ((String) -> Unit)? = null,
    currentUid: String? = null,
    onPublish: ((String) -> Unit)? = null,
    onRetry: () -> Unit = onBack,
    savedIds: Set<String> = emptySet(),
    onToggleSave: (String) -> Unit = {},
    tagUpdateFailed: Boolean = false,
    onReview: ((String) -> Unit)? = null,
    comments: @Composable (String) -> Unit = { Text("로그인 후 댓글을 이용할 수 있어요.") },
    onUpdateTags: (String, String?, Boolean?) -> Unit = { _, _, _ -> },
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(GrooBackground)) {
        when (state) {
            LoadState.Loading -> Column(Modifier.padding(24.dp)) { androidx.compose.material3.CircularProgressIndicator(color = GrooBlue) }
            LoadState.Empty -> Text("아직 표시할 내용이 없어요.", Modifier.padding(24.dp), color = GrooMuted)
            is LoadState.Error -> Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(state.message, color = com.mope.app.ui.theme.GrooError)
                GrooButton("다시 시도", onRetry)
            }
            is LoadState.Content -> {
            val content = state.value
            if (content is PromotionOnly) {
                GrooHeader("홍보글", onBack)
                Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(content.post.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(content.post.body)
                    Text("동아리 정보를 불러올 수 없어요.")
                    GrooOutlineButton("다시 시도", onRetry)
                }
                return@Column
            }
            val detail = content as ClubDetail
            val title = detail.promotion?.title ?: detail.club.name
            val body = detail.promotion?.body ?: detail.club.description
            val linked = detail.club.adminId.isNotBlank()
            val isAdmin = currentUid == detail.club.adminId && onPublish != null
            val canEditTags = isAdmin
            val saved = detail.club.id in savedIds
            GrooHeader("동아리 소개", onBack, "공유") {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "${detail.club.name} · $title")
                }
                context.startActivity(Intent.createChooser(send, "공유"))
            }
            ClubDetailBody(
                detail, title, body, linked, saved,
                onToggleSave = { onToggleSave(detail.club.id) },
                onChat = { onChat(detail.club.id) },
                onOpenSource = { uriHandler.openUri(it) },
                onAdminRequest = if (detail.club.adminId.isBlank() && onAdminRequest != null) {
                    { onAdminRequest(detail.club.id) }
                } else {
                    null
                },
                onUpdateTags = { focus, recruiting -> onUpdateTags(detail.club.id, focus, recruiting) },
                comments = { comments(detail.club.id) },
                canEditTags = canEditTags,
                modifier = Modifier.weight(1f),
            )
            Column(Modifier.background(GrooWhite).padding(horizontal = 20.dp, vertical = 14.dp)) {
                if (tagUpdateFailed) Text("변경을 저장하지 못했어요. 다시 선택해 주세요.")
                if (isAdmin) {
                    onReview?.let { GrooOutlineButton("가입 신청 심사", { it(detail.club.id) }) }
                    GrooButton("홍보글 작성", { onPublish!!(detail.club.id) })
                }
                else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GrooOutlineButton(if (linked) "질문하기" else "문의 준비 중", { if (linked) onChat(detail.club.id) }, Modifier.weight(0.4f), enabled = linked)
                    GrooButton(if (!linked) "가입 준비 중" else if (detail.club.recruiting == true) "가입 신청하기" else recruitStatusLabel(detail.club.recruiting), { if (linked) onApply(detail.club.id) }, Modifier.weight(0.6f), enabled = linked && detail.club.recruiting == true)
                }
                if (!linked) Text("이 동아리는 아직 그루 운영자 계정과 연결되지 않았어요.", color = GrooMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
        }
    }
}

@Composable
private fun ColumnScope.ClubDetailBody(
    detail: ClubDetail,
    title: String,
    body: String,
    linked: Boolean,
    saved: Boolean,
    onToggleSave: () -> Unit,
    onChat: () -> Unit,
    onOpenSource: (String) -> Unit,
    onAdminRequest: (() -> Unit)?,
    onUpdateTags: (String?, Boolean?) -> Unit,
    comments: @Composable () -> Unit,
    canEditTags: Boolean,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier.verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(240.dp)) {
            Image(
                painterResource(if (detail.club.id == "photo") R.drawable.img_detail else coverFor(detail.club.id)),
                title,
                Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Text(
                "1 / 1",
                Modifier.align(Alignment.BottomEnd).padding(16.dp).clip(RoundedCornerShape(100.dp))
                    .background(GrooInk.copy(alpha = 0.7f)).padding(horizontal = 10.dp, vertical = 5.dp),
                color = GrooWhite, fontSize = 10.sp,
            )
        }
        Column(
            Modifier.padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GrooBadge(detail.club.kind, GrooField, GrooMuted)
                    val focus = focusLabel(detail.club.focus)
                    val status = recruitStatusLabel(detail.club.recruiting)
                    val open = detail.club.recruiting == true
                    if (canEditTags) {
                        TagChoice(focus, listOf("취미동아리", "학술동아리"), GrooField, GrooMuted) { label ->
                            onUpdateTags(if (label == "학술동아리") "학술" else "취미", null)
                        }
                        TagChoice(status, listOf("모집 중", "모집 마감"), if (open) GrooSky else GrooField, if (open) GrooBlue else GrooMuted) { label ->
                            onUpdateTags(null, label == "모집 중")
                        }
                    } else {
                        GrooBadge(focus, GrooField, GrooMuted)
                        GrooBadge(status, if (open) GrooSky else GrooField, if (open) GrooBlue else GrooMuted)
                    }
                }
                Text(title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 36.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(GrooSky), contentAlignment = Alignment.Center) {
                        GrooIcon(R.drawable.ic_camera, null, 21.dp, GrooBlue)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(detail.club.name, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(detail.club.recruitment, color = GrooMuted, fontSize = 12.sp)
                        RecommendCount(detail.club.recommendations)
                    }
                    GrooIcon(
                        if (saved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                        if (saved) "찜 해제" else "찜하기", 22.dp,
                        if (saved) GrooBlue else GrooMuted,
                        Modifier.quietClick(onClick = onToggleSave),
                    )
                }
            }
            DetailTabs(tab) { tab = it }
            when (tab) {
                0 -> IntroSection(detail, body, linked, onChat, onOpenSource, onAdminRequest)
                1 -> RecruitSection(detail, body)
                else -> comments()
            }
        }
    }
}

@Composable
private fun TagChoice(label: String, options: List<String>, background: Color, content: Color, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.clip(RoundedCornerShape(8.dp)).background(background).clickable { open = true }
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, color = content, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1, softWrap = false)
            GrooIcon(R.drawable.ic_chevron_down, "태그 변경", 12.dp, content)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = GrooWhite) {
            options.forEach { option ->
                val active = option == label
                DropdownMenuItem(
                    text = {
                        Text(option, color = if (active) GrooBlue else GrooInk, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                    },
                    onClick = { onSelect(option); open = false },
                )
            }
        }
    }
}

@Composable
private fun DetailTabs(selected: Int, onSelect: (Int) -> Unit) {
    val labels = listOf("소개", "모집 정보", "댓글")
    Column {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            labels.forEachIndexed { index, label ->
                DetailTab(label, selected == index) { onSelect(index) }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(GrooLine))
    }
}

@Composable
private fun DetailTab(label: String, active: Boolean, onClick: () -> Unit) {
    var textWidth by remember(label) { mutableIntStateOf(0) }
    Column(Modifier.quietClick(onClick = onClick)) {
        Text(
            label,
            color = if (active) GrooBlue else GrooMuted,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { textWidth = it.size.width },
        )
        Box(
            Modifier.padding(top = 8.dp)
                .width(with(LocalDensity.current) { textWidth.toDp() })
                .height(3.dp)
                .background(if (active) GrooBlue else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(3.dp)),
        )
    }
}

@Composable
private fun IntroSection(
    detail: ClubDetail,
    body: String,
    linked: Boolean,
    onChat: () -> Unit,
    onOpenSource: (String) -> Unit,
    onAdminRequest: (() -> Unit)?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(detail.club.name, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp)
            Text(body, color = GrooInk, fontSize = 14.sp, lineHeight = 24.sp)
            Text(detail.club.description, color = GrooMuted, fontSize = 13.sp, lineHeight = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GrooBadge(focusLabel(detail.club.focus), GrooField, GrooMuted)
                if (detail.club.recruitment.contains("초보")) GrooBadge("초보 환영", GrooField, GrooMuted)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("${detail.club.name}에서는 이렇게 만나요", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            ActivityRow(R.drawable.ic_camera, "함께하는 정기 모임", detail.club.recruitment)
            ActivityRow(R.drawable.ic_images, "모임의 이야기", detail.club.description)
            ActivityRow(R.drawable.ic_sparkles, "모집 안내", body)
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GrooWhite).clickable(enabled = linked, onClick = onChat).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GrooIcon(R.drawable.ic_message, null, 22.dp, GrooBlue)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("궁금한 점은 관리자에게 물어보세요", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(if (linked) "${detail.club.name} 관리자 · 보통 하루 안에 답변해요" else "관리자 계정 연동 전", color = GrooMuted, fontSize = 12.sp)
            }
            GrooIcon(R.drawable.ic_chevron_right, null, 18.dp, GrooMuted)
        }
        detail.club.sourceUrl?.let { url ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("출처: 숭실대학교 동아리연합회 · 공식 공개 목록", color = GrooMuted, fontSize = 12.sp)
                GrooOutlineButton("공식 동아리 소개 보기", { onOpenSource(url) })
                if (onAdminRequest != null) GrooOutlineButton("이 동아리 관리 권한 신청", onAdminRequest)
            }
        }
    }
}

@Composable
private fun RecruitSection(detail: ClubDetail, body: String) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GrooInfo).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("이번 모집 안내", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Fact("모임 구분", detail.club.kind)
        Fact("활동 성격", focusLabel(detail.club.focus))
        Fact("모집 상태", recruitStatusLabel(detail.club.recruiting))
        Fact("모집 안내", detail.club.recruitment)
        Fact("활동 소개", detail.club.description)
        Fact("홍보 내용", body)
    }
}

@Composable
private fun ActivityRow(icon: Int, title: String, body: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(GrooSky), contentAlignment = Alignment.Center) {
            GrooIcon(icon, null, 18.dp, GrooBlue)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(body, color = GrooMuted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, color = GrooMuted, fontSize = 12.sp, modifier = Modifier.width(72.dp))
        Text(value, color = GrooInk, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
fun ClubComments(clubId: String, uid: String, repository: RequestRepository) {
    var draft by rememberSaveable(clubId, uid) { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val comments by remember(clubId, uid, retry) {
        repository.observeComments(clubId).catch { error = "댓글을 불러오지 못했어요." }
    }.collectAsStateWithLifecycle(initialValue = null)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        comments?.let { items ->
            Text("함께 나누는 이야기 ${items.size}")
            items.forEach { Text((if (it.authorId == uid) "나" else "회원") + " · " + it.text) }
        }
        if (error.isNotEmpty()) {
            Text(error)
            GrooOutlineButton("다시 불러오기", { error = ""; retry++ })
        }
        GrooTextField(draft, { if (it.length <= 500) draft = it }, "따뜻한 댓글을 남겨주세요", enabled = !busy)
        GrooButton("등록", {
            busy = true
            scope.launch {
                try { repository.postComment(clubId, draft); draft = ""; error = "" }
                catch (e: RequestFailure) { error = "댓글을 등록하지 못했어요. 다시 시도해 주세요." }
                finally { busy = false }
            }
        }, enabled = !busy && draft.isNotBlank())
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1400)
@Composable
private fun ClubPreview() = MopeTheme {
    ClubScreen(LoadState.Content(ClubDetail(MockData.clubs.first(), MockData.promotions.first())), {}, {}, {})
}
