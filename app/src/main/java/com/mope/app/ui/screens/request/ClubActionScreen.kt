package com.mope.app.ui.screens.request

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mope.app.data.model.Club
import com.mope.app.data.model.ClubRequest
import com.mope.app.data.model.RequestStatus
import com.mope.app.data.repository.*
import com.mope.app.ui.components.Page
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@Composable
fun ClubActionScreen(clubId: String?, publish: Boolean, uid: String?, directory: ClubRepository,
    requests: RequestRepository, onBack: () -> Unit, onLogin: () -> Unit) {
    val heading = when {
        clubId == null -> "내 가입 신청"
        publish -> "홍보글 작성"
        else -> "동아리 가입 신청"
    }
    Page(heading) {
        TextButton(onClick = onBack) { Text("뒤로") }
        if (uid == null) {
            Text("로그인하면 이용할 수 있어요.")
            Button(onClick = onLogin) { Text("로그인") }
        } else key(uid, clubId, publish) {
            var retry by remember { mutableIntStateOf(0) }
            var loadError by remember(retry) { mutableStateOf(false) }
            val clubs by remember(directory, retry) {
                directory.observeClubs().catch { if (clubId == null) emit(emptyList()) else loadError = true }
            }.collectAsStateWithLifecycle(initialValue = null)
            val history by remember(requests, retry) {
                if (publish) flowOf(emptyList()) else requests.observeMyApplications().catch { loadError = true }
            }.collectAsStateWithLifecycle(initialValue = null)
            if (loadError) {
                Text("정보를 불러오지 못했어요. 연결을 확인해 주세요.")
                Button(onClick = { retry++ }) { Text("다시 시도") }
            } else if ((clubId != null && clubs == null) || history == null) {
                CircularProgressIndicator()
            } else if (clubId == null) {
                if (history.orEmpty().isEmpty()) Text("아직 가입 신청이 없어요.")
                history.orEmpty().forEach { application ->
                    Text(clubs.orEmpty().find { it.id == application.clubId }?.name ?: application.clubName ?: application.clubId,
                        style = MaterialTheme.typography.titleMedium)
                    Text(membershipStatus(application.status) + " · " + application.introduction)
                }
            } else {
                val club = clubs.orEmpty().find { it.id == clubId }
                val existing = history.orEmpty().find { it.clubId == clubId }
                when {
                    club == null -> Text("동아리를 찾을 수 없어요.")
                    existing != null && !publish -> { Text(club.name); Text(membershipStatus(existing.status)); Text(existing.introduction) }
                    publish && club.adminId != uid -> Text("이 동아리의 관리자만 홍보글을 작성할 수 있어요.")
                    !publish && club.adminId.isBlank() -> Text("관리자 연결 후 가입을 신청할 수 있어요.")
                    !publish && club.recruiting != true -> Text(com.mope.app.domain.recruitStatusLabel(club.recruiting))
                    else -> ClubActionForm(club, publish, requests, onBack)
                }
            }
        }
    }
}

@Composable
private fun ClubActionForm(club: Club, publish: Boolean, requests: RequestRepository, onBack: () -> Unit) {
    if (publish) PublishForm(club, requests, onBack) else ApplyForm(club, requests, onBack)
}

@Composable
private fun PublishForm(club: Club, requests: RequestRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var postId by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    Text(club.name, style = MaterialTheme.typography.titleLarge)
    if (!done) {
        com.mope.app.ui.components.GrooLabel("홍보글 제목")
        com.mope.app.ui.components.GrooTextField(title, { title = it }, "최대 100자", enabled = !busy)
        com.mope.app.ui.components.GrooLabel("홍보 내용")
        com.mope.app.ui.components.GrooTextField(body, { body = it }, "모임 소개", enabled = !busy, singleLine = false, minHeight = 132.dp)
        Text("${body.length} / 5000", style = MaterialTheme.typography.bodySmall)
        com.mope.app.ui.components.GrooButton(if (busy) "제출 중…" else "홍보글 등록", {
            if (busy) return@GrooButton
            if (title.isBlank() || title.length > 100 || body.isBlank() || body.length > 5000) {
                feedback = "필수 입력란과 글자 수를 확인해 주세요."
                return@GrooButton
            }
            busy = true
            feedback = ""
            scope.launch {
                try {
                    val id = postId ?: requests.newRequestId().also { postId = it }
                    requests.publishPromotion(club.id, title, body, id)
                    done = true
                } catch (e: CancellationException) { throw e }
                catch (e: RequestFailure) { feedback = requestFeedback(e, true) }
                finally { busy = false }
            }
        }, enabled = !busy)
    }
    FormNotice(done, publish = true, feedback, onBack)
}

@Composable
private fun ApplyForm(club: Club, requests: RequestRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf("") }
    var department by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("1학년") }
    var phone by rememberSaveable { mutableStateOf("") }
    var motivation by rememberSaveable { mutableStateOf("") }
    var schedule by rememberSaveable { mutableStateOf(false) }
    var agreed by rememberSaveable { mutableStateOf(false) }
    var yearMenu by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    val years = listOf("1학년", "2학년", "3학년", "4학년", "대학원")
    val introduction = listOf(
        "이름: $name", "학과: $department", "학년: $year", "연락처: $phone",
        "정기 모임: 참여 가능", "지원 동기: ${motivation.trim()}",
    ).joinToString("\n")
    if (done) {
        FormNotice(true, false, feedback, onBack)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("${club.name}에 나를 소개해 주세요", style = MaterialTheme.typography.headlineMedium)
        Text("작성한 내용은 ${club.name} 관리자에게만 전달돼요.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        com.mope.app.ui.components.GrooLabel("이름 *")
        com.mope.app.ui.components.GrooTextField(name, { name = it }, "이름", enabled = !busy)
        com.mope.app.ui.components.GrooLabel("소속 학과 *")
        com.mope.app.ui.components.GrooTextField(department, { department = it }, "소속 학과", enabled = !busy)
        com.mope.app.ui.components.GrooLabel("학년 *")
        Box {
            com.mope.app.ui.components.GrooTextField(year, {}, year, enabled = false)
            Box(Modifier.matchParentSize().semantics { contentDescription = "학년 선택" }.clickable(enabled = !busy) { yearMenu = true })
            DropdownMenu(yearMenu, { yearMenu = false }) {
                years.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { year = item; yearMenu = false }) }
            }
        }
        com.mope.app.ui.components.GrooLabel("연락처 *")
        com.mope.app.ui.components.GrooTextField(phone, { phone = it }, "010-0000-0000", enabled = !busy)
        Text("가입 안내와 첫 모임 공지에만 사용돼요.", style = MaterialTheme.typography.bodySmall)
        com.mope.app.ui.components.GrooLabel("지원 동기 *")
        com.mope.app.ui.components.GrooTextField(motivation, { if (it.length <= 500) motivation = it }, "함께하고 싶은 이유를 적어 주세요", enabled = !busy, singleLine = false, minHeight = 132.dp)
        Text("최소 30자 이상 작성해 주세요.          ${motivation.trim().length} / 500", style = MaterialTheme.typography.bodySmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.clickable(enabled = !busy) { schedule = !schedule }) {
            com.mope.app.ui.components.GrooIcon(com.mope.app.R.drawable.ic_circle_check, null, 20.dp, if (schedule) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
            Text("${club.recruitment} 일정에 참여할 수 있어요. *", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.clickable(enabled = !busy) { agreed = !agreed }) {
            com.mope.app.ui.components.GrooIcon(com.mope.app.R.drawable.ic_square_check, null, 19.dp, if (agreed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
            Text("개인정보 수집·이용 및 동아리 제공에 동의해요. (필수)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            com.mope.app.ui.components.GrooIcon(com.mope.app.R.drawable.ic_chevron_right, null, 16.dp, MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("신청서 전체 ${introduction.length} / 1,000자", style = MaterialTheme.typography.bodySmall)
        Text("수집 항목: 이름, 소속, 연락처 및 지원 내용\n이용 목적: 가입 심사 및 결과 안내", style = MaterialTheme.typography.bodySmall)
        if (feedback.isNotEmpty()) Text(feedback, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Text("결과는 마이의 내 가입 신청에서 확인할 수 있어요.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        com.mope.app.ui.components.GrooButton(if (busy) "제출 중…" else "신청서 제출하기", {
            if (busy) return@GrooButton
            if (name.isBlank() || department.isBlank() || phone.isBlank() || motivation.trim().length !in 30..500 || !schedule || !agreed) {
                feedback = "필수 항목, 30자 이상 지원 동기, 일정 참여와 동의를 확인해 주세요."
                return@GrooButton
            }
            if (com.mope.app.domain.AuthInput.normalizedPhoneOrNull(phone) == null) {
                feedback = "연락처를 010 휴대전화 번호 또는 국가번호를 포함한 형식으로 입력해 주세요."
                return@GrooButton
            }
            if (introduction.length > 1000) {
                feedback = "신청서 전체를 1,000자 이내로 작성해 주세요."
                return@GrooButton
            }
            busy = true
            feedback = ""
            scope.launch {
                try {
                    requests.applyToClub(club.id, introduction)
                    done = true
                } catch (e: CancellationException) { throw e }
                catch (e: RequestFailure) { feedback = requestFeedback(e, false) }
                finally { busy = false }
            }
        }, enabled = !busy, leading = {
            com.mope.app.ui.components.GrooIcon(com.mope.app.R.drawable.ic_arrow_right, null, 19.dp, androidx.compose.ui.graphics.Color.White)
        })
    }
}

@Composable
private fun FormNotice(done: Boolean, publish: Boolean, feedback: String, onBack: () -> Unit) {
    if (done || feedback.isNotEmpty()) Text(if (done) {
        if (publish) "홍보글을 등록했어요." else "가입 신청이 접수됐어요."
    } else feedback, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    if (done) TextButton(onClick = onBack) { Text("동아리로 돌아가기") }
}

private fun requestFeedback(e: RequestFailure, publish: Boolean) = when (e.reason) {
    RequestFailureReason.CONFLICT -> if (publish) "같은 요청으로 등록된 글이 있어요. 홈에서 확인해 주세요." else "이미 신청했어요. 내 가입 신청에서 확인해 주세요."
    RequestFailureReason.PERMISSION_DENIED -> "권한이 없어 제출할 수 없어요. 로그인 계정을 확인해 주세요."
    RequestFailureReason.NOT_FOUND -> "등록된 동아리를 찾을 수 없어요."
    else -> "제출을 확인하지 못했어요. 연결을 확인하고 다시 시도해 주세요."
}

@Composable
fun PendingClubRequests(requests: ClubRequestRepository) {
    var retry by remember { mutableIntStateOf(0) }
    var failed by remember(retry) { mutableStateOf(false) }
    val pending by remember(requests, retry) {
        requests.observePendingRequests().catch { failed = true }
    }.collectAsStateWithLifecycle(initialValue = null)
    var selected by remember { mutableStateOf<ClubRequest?>(null) }
    var approve by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Text("동아리 개설 요청 검토", style = MaterialTheme.typography.titleLarge)
    when {
        failed -> TextButton(onClick = { retry++ }) { Text("대기 요청 다시 불러오기") }
        pending == null -> CircularProgressIndicator()
        pending.orEmpty().isEmpty() -> Text("검토할 개설 요청이 없어요.")
        else -> pending.orEmpty().forEach { request ->
            Text(request.name, style = MaterialTheme.typography.titleMedium)
            Text(request.purpose)
            Button(onClick = { selected = request; approve = true }, enabled = !busy) { Text("개설 요청 승인") }
            OutlinedButton(onClick = { selected = request; approve = false }, enabled = !busy) { Text("개설 요청 반려") }
        }
    }
    if (notice.isNotEmpty()) Text(notice, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    selected?.let { request ->
        val action = if (approve) "승인" else "반려"
        AlertDialog(onDismissRequest = { selected = null }, title = { Text("${request.name} 개설 요청을 ${action}할까요?") },
            text = { Text("처리 결과는 신청자의 내역에 표시되며 다시 변경할 수 없어요.") },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("취소") } },
            confirmButton = { Button(onClick = {
                val status = if (approve) RequestStatus.APPROVED else RequestStatus.REJECTED
                selected = null
                busy = true
                scope.launch {
                    try {
                        requests.reviewRequest(request.id, status)
                        notice = "${request.name} 개설 요청을 처리했어요."
                    } catch (e: RequestFailure) {
                        notice = if (e.reason == RequestFailureReason.CONFLICT) "이미 처리된 요청이에요." else "처리하지 못했어요. 연결과 운영 권한을 확인해 주세요."
                    } finally { busy = false }
                }
            }) { Text(action) } })
    }
}


private fun membershipStatus(status: RequestStatus) = when (status) {
    RequestStatus.PENDING -> "신청 접수"
    RequestStatus.APPROVED -> "가입 승인"
    RequestStatus.REJECTED -> "가입 반려"
}

@Composable
fun MembershipReview(clubId: String, requests: RequestRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var retry by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val applications = key(requests, clubId, retry) {
        remember { requests.observeClubApplications(clubId).catch { error = true } }
            .collectAsStateWithLifecycle(initialValue = null).value
    }
    Page("가입 신청 심사") {
        TextButton(onClick = onBack) { Text("뒤로") }
        if (error) {
            Text("가입 신청을 확인하지 못했어요.")
            TextButton(onClick = { error = false; retry++ }) { Text("다시 시도") }
            return@Page
        } else if (applications == null) CircularProgressIndicator()
        else if (applications.orEmpty().isEmpty()) Text("접수된 신청이 없어요.")
        applications.orEmpty().forEach { application ->
            Text(application.introduction)
            Text(membershipStatus(application.status))
            if (application.status == RequestStatus.PENDING) {
                Row {
                    listOf(RequestStatus.APPROVED, RequestStatus.REJECTED).forEach { decision ->
                        TextButton(enabled = !busy, onClick = {
                            busy = true
                            scope.launch {
                                try { requests.reviewMembership(application.id, decision) }
                                catch (e: RequestFailure) { error = true }
                                finally { busy = false }
                            }
                        }) { Text(membershipStatus(decision)) }
                    }
                }
            }
            HorizontalDivider()
        }
    }
}
