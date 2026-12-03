package com.mope.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import com.mope.app.R
import com.mope.app.data.model.Club
import com.mope.app.ui.components.EmptyHint
import com.mope.app.ui.components.GrooEmptyState
import com.mope.app.ui.components.clubKind
import com.mope.app.ui.components.focusLabel
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.components.RecommendCount
import com.mope.app.ui.components.recruitStatusLabel
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooMuted

@Composable
fun SavedScreen(clubs: List<Club>, savedIds: Set<String>, onToggleSave: (String) -> Unit, onClub: (String) -> Unit, onBrowse: () -> Unit = {}) {
    val saved = clubs.filter { it.id in savedIds }
    Column(Modifier.fillMaxSize().background(GrooBackground).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("찜한 모임", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        if (saved.isEmpty()) {
            GrooEmptyState(
                R.drawable.ic_bookmark,
                "아직 찜한 모임이 없어요",
                "마음에 드는 모임을 북마크해 두면\n이 화면에서 다시 찾을 수 있어요.",
                listOf(
                    EmptyHint(R.drawable.ic_bookmark, "북마크로 모아 두기", "발견과 모임 찾기 카드의 오른쪽 아이콘을 눌러 보세요."),
                    EmptyHint(R.drawable.ic_sparkles, "태그와 모집 상태도 같이", "취미·학술, 모집 중·모집 마감이 목록에 남아 있어요."),
                ),
                "모임 둘러보기",
                onBrowse,
            )
        }
        saved.forEach { club ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(com.mope.app.ui.theme.GrooWhite).clickable { onClub(club.id) }.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(coverFor(club.id)), club.name, Modifier.size(86.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(club.name, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${clubKind(club.category)} · ${focusLabel(club.focus)} · ${recruitStatusLabel(club.recruiting)}", color = GrooMuted, fontSize = 12.sp)
                    RecommendCount(club.recommendations)
                }
                androidx.compose.material3.Icon(
                    painterResource(R.drawable.ic_bookmark_filled), "찜 해제", tint = GrooBlue,
                    modifier = Modifier.quietClick { onToggleSave(club.id) },
                )
            }
        }
    }
}
