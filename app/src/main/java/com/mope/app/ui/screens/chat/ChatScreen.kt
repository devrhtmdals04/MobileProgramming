package com.mope.app.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mope.app.R
import com.mope.app.ui.components.EmptyHint
import com.mope.app.ui.components.GrooEmptyState
import com.mope.app.ui.components.GrooHeader
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooBlueWash
import com.mope.app.ui.theme.GrooError
import com.mope.app.ui.theme.GrooField
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooLine
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooPlaceholder
import com.mope.app.ui.theme.GrooWhite
import com.mope.app.ui.theme.MopeTheme
import java.util.Calendar

@Composable
fun ChatListScreen(rooms: List<Pair<String, String>> = emptyList(), onOpen: (String) -> Unit = {}, onBrowse: () -> Unit = {}) {
    BoxWithConstraints(Modifier.fillMaxWidth().background(GrooBackground)) {
        val scrollable = maxHeight != Dp.Infinity
        Column(
            Modifier.fillMaxWidth()
                .then(if (scrollable) Modifier.fillMaxHeight().verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
        Text("메시지", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        if (rooms.isEmpty()) {
            GrooEmptyState(
                R.drawable.ic_message,
                "아직 대화가 없어요",
                "동아리에 질문을 남기면\n관리자와의 대화가 여기에 모여요.",
                listOf(
                    EmptyHint(R.drawable.ic_message, "소개 화면에서 질문하기", "동아리 소개 아래의 질문하기를 누르면 대화가 시작돼요."),
                    EmptyHint(R.drawable.ic_bell, "답변은 이 목록으로", "새 대화가 생기면 동아리 이름과 함께 보여 드려요."),
                ),
                "모임 둘러보기",
                onBrowse,
            )
        }
        rooms.forEach { (id, name) ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(GrooBlueWash).clickable { onOpen(id) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(GrooWhite), contentAlignment = Alignment.Center) {
                    GrooIcon(R.drawable.ic_message, null, 22.dp, GrooBlue)
                }
                Column(Modifier.weight(1f)) {
                    Text(name, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("관리자와의 대화", color = GrooMuted, fontSize = 11.sp)
                }
            }
        }
        }
    }
}

@Composable
fun ChatScreen(clubId: String, onBack: () -> Unit) {
    LiveChatScreen(
        ChatRoomUiState(connection = ChatConnection.FAILED, error = ChatUiError("채팅방 생성과 메시지 송수신은 아직 연결되지 않았습니다.")),
        ChatRoomActions({}, {}, {}, {}, {}),
        onBack,
        {},
        clubName = clubId,
    )
}

@Composable
fun LiveChatScreen(
    state: ChatRoomUiState,
    actions: ChatRoomActions,
    onBack: () -> Unit,
    onLogin: () -> Unit,
    clubName: String = "동아리",
    subtitle: String = "모집 문의",
) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.timeline.size) {
        if (state.timeline.isNotEmpty()) listState.animateScrollToItem(state.timeline.lastIndex)
    }
    Column(Modifier.fillMaxSize().background(GrooBackground).imePadding()) {
        GrooHeader("관리자에게 질문", onBack)
        Row(
            Modifier.padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 16.dp).fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)).background(GrooBlueWash).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(GrooWhite), contentAlignment = Alignment.Center) {
                GrooIcon(R.drawable.ic_camera, null, 22.dp, GrooBlue)
            }
            Column {
                Text(clubName, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = GrooMuted, fontSize = 11.sp)
            }
        }
        if (state.connection in listOf(ChatConnection.RESTORING, ChatConnection.CONNECTING)) {
            CircularProgressIndicator(Modifier.padding(24.dp), color = GrooBlue)
        }
        state.error?.let { error ->
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(error.message, color = GrooError, fontSize = 13.sp)
                Text(
                    if (error.requiresSignIn) "로그인" else "다시 연결",
                    color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.clickable(onClick = if (error.requiresSignIn) onLogin else actions.onRetryConnection),
                )
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            if (state.connection == ChatConnection.READY && state.timeline.isEmpty()) {
                item { Text("첫 메시지를 보내 보세요.", color = GrooMuted, fontSize = 13.sp) }
            }
            items(state.timeline, key = { it.id }) { item ->
                item.createdAtMillis?.let { millis ->
                    Text(formatDay(millis), color = GrooPlaceholder, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (item.isMine) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    if (item.isMine) Text(formatClock(item.createdAtMillis), color = GrooPlaceholder, fontSize = 9.sp, modifier = Modifier.padding(end = 6.dp))
                    Column(
                        Modifier.widthIn(max = 274.dp).clip(bubbleShape(item.isMine)).background(if (item.isMine) GrooBlue else GrooWhite)
                            .border(1.dp, if (item.isMine) GrooBlue else GrooLine, bubbleShape(item.isMine)).padding(14.dp),
                    ) {
                        Text(item.text, color = if (item.isMine) GrooWhite else GrooInk, fontSize = 13.sp, lineHeight = 22.sp)
                        if (item.delivery == ChatDelivery.SENDING) Text("전송 중…", color = GrooWhite.copy(alpha = 0.8f), fontSize = 10.sp)
                        if (item.delivery == ChatDelivery.FAILED) {
                            Text(item.error?.message ?: "전송하지 못했어요.", color = GrooError, fontSize = 11.sp)
                            Text("다시 보내기", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.clickable { actions.onRetryMessage(item.id) })
                            Text("전송 취소", color = GrooMuted, fontSize = 12.sp, modifier = Modifier.clickable { actions.onDismissMessage(item.id) })
                        }
                    }
                    if (!item.isMine) Text(formatClock(item.createdAtMillis), color = GrooPlaceholder, fontSize = 9.sp, modifier = Modifier.padding(start = 6.dp))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    GrooIcon(R.drawable.ic_lock, null, 12.dp, GrooPlaceholder)
                    Text("  이 대화는 나와 동아리 관리자만 볼 수 있어요.", color = GrooPlaceholder, fontSize = 10.sp)
                }
            }
        }
        if (state.connection == ChatConnection.READY) {
            Column(Modifier.background(GrooWhite).padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(12.dp)).background(GrooField).padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        state.draft,
                        actions.onDraftChange,
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(color = GrooInk, fontSize = 13.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(GrooBlue),
                        decorationBox = { inner ->
                            Box {
                                if (state.draft.isEmpty()) Text("궁금한 점을 남겨 주세요", color = GrooPlaceholder, fontSize = 13.sp)
                                inner()
                            }
                        },
                    )
                    Box(
                        Modifier.padding(start = 10.dp).size(36.dp).clip(CircleShape).background(if (state.canSend) GrooBlue else GrooBlue.copy(alpha = 0.4f))
                            .quietClick(enabled = state.canSend, onClick = actions.onSend),
                        contentAlignment = Alignment.Center,
                    ) {
                        GrooIcon(R.drawable.ic_arrow_up, "보내기", 20.dp, GrooWhite)
                    }
                }
                state.inputError?.let { Text(it.message, color = GrooError, fontSize = 11.sp) }
                Text("${state.draft.length} / 1,000", color = GrooPlaceholder, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
            }
        }
    }
}

private fun bubbleShape(mine: Boolean) = RoundedCornerShape(
    topStart = if (mine) 16.dp else 3.dp,
    topEnd = if (mine) 3.dp else 16.dp,
    bottomStart = 16.dp,
    bottomEnd = 16.dp,
)

private fun formatClock(millis: Long?): String {
    if (millis == null) return ""
    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
    val hour = calendar.get(Calendar.HOUR).let { if (it == 0) 12 else it }
    val minute = calendar.get(Calendar.MINUTE).toString().padStart(2, '0')
    val half = if (calendar.get(Calendar.AM_PM) == Calendar.AM) "오전" else "오후"
    return "$half $hour:$minute"
}

private fun formatDay(millis: Long): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
    val week = listOf("일요일", "월요일", "화요일", "수요일", "목요일", "금요일", "토요일")[calendar.get(Calendar.DAY_OF_WEEK) - 1]
    return "${calendar.get(Calendar.YEAR)}년 ${calendar.get(Calendar.MONTH) + 1}월 ${calendar.get(Calendar.DAY_OF_MONTH)}일 $week"
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun ChatPreview() = MopeTheme { ChatScreen("photo", {}) }
