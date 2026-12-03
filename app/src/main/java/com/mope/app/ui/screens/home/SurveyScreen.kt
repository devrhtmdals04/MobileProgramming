package com.mope.app.ui.screens.home

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mope.app.data.repository.RequestRepository
import kotlinx.coroutines.flow.catch
import androidx.compose.runtime.rememberCoroutineScope
import com.mope.app.data.repository.RequestFailure
import kotlinx.coroutines.launch
import com.mope.app.R
import com.mope.app.ui.components.GrooHeader
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.GrooSearchField
import com.mope.app.ui.components.UnderlineTabs
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooBlueWash
import com.mope.app.ui.theme.GrooField
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooLineBlue
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooWhite

private data class Survey(val id: String, val kind: String, val field: String, val title: String, val body: String, val meta: String, val icon: Int)

private val surveys = listOf(
    Survey("photo", "중앙동아리", "사진·영상", "사진·영상 동아리", "함께 출사하고 영상을 만들 동아리, 관심 있나요? 원하는 활동을 알려주세요.", "사진·영상 · 초보자도 참여 가능", R.drawable.ic_camera),
    Survey("music", "중앙동아리", "음악·공연", "음악·공연 동아리", "보컬·기타·드럼, 함께 연주하고 싶은 악기와 공연 활동을 알려주세요.", "음악·공연 · 악기 경험 무관", R.drawable.ic_music),
    Survey("code", "중앙동아리", "개발·창업", "개발·창업 동아리", "아이디어를 서비스로 만드는 모임, 어떤 프로젝트를 함께하고 싶나요?", "개발·창업 · 입문자도 참여 가능", R.drawable.ic_code),
)

private val kindTabs = listOf("전체", "중앙동아리", "과/단과대 동아리", "소모임")

@Composable
fun SurveyScreen(repository: RequestRepository?, onBack: () -> Unit, onSuggest: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableIntStateOf(1) }
    var retry by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val responses = repository?.let {
        remember(it, retry) { it.observeSurveyResponses().catch { error = true } }
            .collectAsStateWithLifecycle(null).value
    }
    val selected = kindTabs[kind]
    val shown = surveys.filter { survey ->
        (selected == "전체" || survey.kind == selected) &&
            (query.isBlank() || survey.title.contains(query) || survey.field.contains(query) || survey.body.contains(query))
    }.sortedByDescending { responses?.counts?.get(it.id) ?: 0L }
    Column(Modifier.fillMaxSize().background(GrooBackground)) {
        GrooHeader("수요조사", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(horizontal = 24.dp).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GrooSearchField(query, { query = it }, "관심 분야나 동아리 이름으로 검색")
                UnderlineTabs(kindTabs, kind) { kind = it }
            }
            Column(Modifier.padding(horizontal = 24.dp).padding(top = 26.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("진행 중인 수요조사", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${shown.size}", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Text("응답순", color = GrooMuted, fontSize = 11.sp)
                }
                if (error) Text("응답을 확인하지 못했어요. 다시 시도", modifier = Modifier.clickable { error = false; retry++ })
                else if (repository == null) Text("로그인하면 수요조사에 참여할 수 있어요.")
                else if (responses == null) Text("응답을 불러오는 중이에요.")
                if (shown.isEmpty()) Text("해당하는 수요조사가 없어요.", color = GrooMuted, fontSize = 13.sp)
                shown.forEach { survey ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(
                            Modifier.size(width = 108.dp, height = 112.dp).clip(RoundedCornerShape(12.dp)).background(GrooField),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(GrooWhite), contentAlignment = Alignment.Center) {
                                GrooIcon(survey.icon, null, 22.dp, GrooBlue)
                            }
                            Text(survey.field, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(survey.title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                val done = responses?.joined?.contains(survey.id) == true
                                Text(
                                    if (done) "참여함" else "참여하기",
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(GrooBlueWash).clickable(enabled = responses != null && !busy && !error) {
                                        busy = true
                                        scope.launch {
                                            try { repository?.setSurveyResponse(survey.id, !done) }
                                            catch (e: RequestFailure) { error = true }
                                            finally { busy = false }
                                        }
                                    }.padding(horizontal = 9.dp, vertical = 4.dp),
                                    color = GrooBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                )
                            }
                            Text(survey.body, color = GrooInk, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 20.sp)
                            Text(survey.meta + (responses?.let { " · 응답 ${it.counts[survey.id] ?: 0}명" } ?: ""), color = GrooMuted, fontSize = 11.sp)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(GrooLineBlue))
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(GrooBlueWash).clickable(onClick = onSuggest).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("원하는 동아리와 활동을 알려주세요.\n여러분의 의견이 새로운 모임의 시작이에요.", color = GrooMuted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                    GrooIcon(R.drawable.ic_arrow_right, null, 18.dp, GrooBlue)
                }
            }
        }
    }
}
