package com.mope.app.data

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import com.mope.app.BuildConfig
import com.mope.app.MainActivity
import com.mope.app.MopeApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.net.HttpURLConnection
import java.net.URL

@RunWith(AndroidJUnit4::class)
class ClubActionUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun ownerPublishesThenMemberReadsAppliesAndFindsHistory() {
        assumeTrue(BuildConfig.BACKEND == "emulator")
        val app = ui.activity.application as MopeApplication
        val auth = requireNotNull(app.authRepository)
        val name = "화면검증 ${System.currentTimeMillis()}"
        val id = "ssu-${System.currentTimeMillis() % 100000000 + 1}"
        val secondId = "ssu-" + (id.removePrefix("ssu-").toLong() + 1)
        val secondName = "반려검증 $name"
        val hiddenId = "mock-qa-$id"
        val hiddenName = "[모의] 사진반 $id"
        val ownerPhone = newTestPhone()
        val memberPhone = newTestPhone()
        fun login(phone: String) = runBlocking {
            val code = auth.testPhoneCode(phone)
            auth.verifyPhoneCode(code.id, code.code)
        }
        try {
            runBlocking {
                auth.signOut()
                login(ownerPhone)
                auth.completeProfile("관리자")
                val ownerId = auth.currentUser.first { it != null }!!.id
                seedClub(id, name, ownerId)
                seedClub(secondId, secondName, ownerId)
                seedClub(hiddenId, hiddenName, ownerId)
            }
            tap("동아리 이름, 관심 분야로 찾아보세요", scroll = true)
            tap(name, scroll = true)
            tap("홍보글 작성")
            awaitText("홍보글 등록")
            ui.onNode(hasSetTextAction() and hasText("최대 100자")).performTextReplacement("모집 $name")
            ui.onNode(hasSetTextAction() and hasText("모임 소개")).performTextReplacement("목요일에 만나요")
            tap("홍보글 등록", scroll = true)
            awaitText("홍보글을 등록했어요.")
            runBlocking { auth.signOut() }
            awaitText("전화번호 인증으로 가입하고 로그인해요.")
            login(memberPhone)
            val hiddenApplication = runBlocking {
                auth.completeProfile("회원")
                requireNotNull(app.clubRequestRepository).applyToClub(secondId, "두 번째 동아리의 모임에 참여하여 함께 활동하고 싶습니다.")
                requireNotNull(app.clubRequestRepository).applyToClub(hiddenId, "사진반 활동에 참여하고 싶습니다.")
            }
            tap("모집 $name", scroll = true)
            awaitText("목요일에 만나요")
            tap("찜하기", scroll = true)
            tap("댓글", scroll = true)
            fill("따뜻한 댓글을 남겨주세요", "첫 모임 기대해요")
            tap("등록", scroll = true)
            awaitText("나 · 첫 모임 기대해요")
            tap("소개", scroll = true)
            tap("댓글", scroll = true)
            awaitText("나 · 첫 모임 기대해요")
            tap("가입 신청하기")
            tap("신청서 제출하기", scroll = true)
            awaitText("필수 항목, 30자 이상 지원 동기, 일정 참여와 동의를 확인해 주세요.")
            fill("이름", "회원")
            fill("소속 학과", "컴퓨터학부")
            fill("010-0000-0000", "010-0000-0000")
            fill("함께하고 싶은 이유를 적어 주세요", "동아리 회원들과 매주 함께 모여 다양한 프로젝트를 진행하며 배우고 싶습니다.")
            tap("모집 일정에 참여할 수 있어요. *", scroll = true)
            tap("개인정보 수집·이용 및 동아리 제공에 동의해요. (필수)", scroll = true)
            fill("010-0000-0000", "문자")
            tap("신청서 제출하기", scroll = true)
            awaitText("연락처를 010 휴대전화 번호 또는 국가번호를 포함한 형식으로 입력해 주세요.")
            fill("문자", "010-0000-0000")
            val reason = "동아리 회원들과 매주 함께 모여 다양한 프로젝트를 진행하며 배우고 싶습니다."
            fill(reason, " ".repeat(30))
            tap("신청서 제출하기", scroll = true)
            awaitText("필수 항목, 30자 이상 지원 동기, 일정 참여와 동의를 확인해 주세요.")
            fill(" ".repeat(30), reason)
            val store = FirebaseFirestore.getInstance(FirebaseApp.getInstance("mope-emulator"))
            ui.onNodeWithText("신청서 제출하기").performScrollTo().performTouchInput { doubleClick() }
            try {
                runBlocking { store.disableNetwork().await() }
                tap("뒤로")
            } finally {
                runBlocking { store.enableNetwork().await() }
            }
            tap("가입 신청하기")
            // If the interruption preceded the commit, the form must allow a fresh submission.
            ui.waitUntil(15000) {
                ui.onAllNodesWithText("신청 접수").fetchSemanticsNodes().isNotEmpty() ||
                    ui.onAllNodesWithText("신청서 제출하기").fetchSemanticsNodes().isNotEmpty()
            }
            if (ui.onAllNodesWithText("신청서 제출하기").fetchSemanticsNodes().isNotEmpty()) {
                fill("이름", "회원")
                fill("소속 학과", "컴퓨터학부")
                fill("010-0000-0000", "010-0000-0000")
                fill("함께하고 싶은 이유를 적어 주세요", reason)
                tap("모집 일정에 참여할 수 있어요. *", scroll = true)
                tap("개인정보 수집·이용 및 동아리 제공에 동의해요. (필수)", scroll = true)
                tap("신청서 제출하기", scroll = true)
            }
            awaitText("신청 접수")
            runBlocking {
                val uid = requireNotNull(auth.currentUser.first()).id
                val documents = store.collection("membershipApplications")
                    .whereEqualTo("applicantId", uid).get(Source.SERVER).await().documents.filter { it.getString("clubId") == id }
                assertEquals(listOf("${id}__${uid}"), documents.map { it.id })
                assertEquals("pending", documents.single().getString("status"))
            }
            tap("뒤로")
            tap("뒤로")
            tap("마이")
            tap("내 가입 신청", scroll = true)
            ui.waitUntil(15000) { ui.onAllNodesWithText("신청 접수 · 이름: 회원", substring = true).fetchSemanticsNodes().isNotEmpty() }
            tap("뒤로")
            tap("발견")
            tap("동아리 이름, 관심 분야로 찾아보세요", scroll = true)
            tap(name, scroll = true)
            tap("질문하기")
            awaitText("궁금한 점을 남겨 주세요")
            ui.onNode(hasSetTextAction() and hasText("궁금한 점을 남겨 주세요")).performTextReplacement("활동 시간을 알려주세요")
            tap("보내기")
            awaitText("활동 시간을 알려주세요")
            tap("뒤로")
            tap("뒤로")
            tap("메시지")
            tap(name, scroll = true)
            awaitText("활동 시간을 알려주세요")
            awaitText(name)
            runBlocking { auth.signOut() }
            awaitText("전화번호 인증으로 가입하고 로그인해요.")
            login(ownerPhone)
            runBlocking { requireNotNull(app.clubRequestRepository).reviewMembership(hiddenApplication, com.mope.app.data.model.RequestStatus.APPROVED) }
            tap("동아리 이름, 관심 분야로 찾아보세요", scroll = true)
            tap(secondName, scroll = true)
            tap("가입 신청 심사")
            tap("가입 반려", scroll = true)
            ui.waitUntil(15000) { ui.onAllNodesWithText("가입 승인").fetchSemanticsNodes().isEmpty() }
            tap("뒤로")
            tap("뒤로")
            tap("뒤로")
            tap("모집 $name", scroll = true)
            ui.onNodeWithContentDescription("찜하기").assertExists()
            tap("댓글", scroll = true)
            awaitText("회원 · 첫 모임 기대해요")
            tap("가입 신청 심사")
            tap("가입 승인", scroll = true)
            ui.waitUntil(15000) { ui.onAllNodesWithText("가입 반려").fetchSemanticsNodes().isEmpty() }
            tap("뒤로")
            tap("모집 중", scroll = true)
            tap("모집 마감")
            awaitText("모집 마감")
            runBlocking { auth.signOut() }
            awaitText("전화번호 인증으로 가입하고 로그인해요.")
            login(memberPhone)
            tap("모집 $name", scroll = true)
            ui.onNodeWithContentDescription("찜 해제").assertExists()
            ui.onNode(hasText("모집 마감") and hasClickAction()).assertIsNotEnabled()
            tap("뒤로")
            tap("마이")
            tap("내 가입 신청", scroll = true)
            ui.waitUntil(15000) { ui.onAllNodesWithText("가입 승인 · 이름: 회원", substring = true).fetchSemanticsNodes().isNotEmpty() }
            tap("뒤로")
            tap("수요조사", scroll = true)
            tap("참여하기", scroll = true)
            awaitText("참여함")
            tap("뒤로")
            tap("수요조사", scroll = true)
            tap("참여함", scroll = true)
            ui.waitUntil(15000) { ui.onAllNodesWithText("참여함").fetchSemanticsNodes().isEmpty() }
            tap("뒤로")
            tap("발견")
            tap("알림", scroll = true)
            awaitText("$hiddenName 가입 신청이 승인됐어요.")
            awaitText("$secondName 가입 신청이 반려됐어요.")
            tap("$name 가입 신청이 승인됐어요.")
            awaitText(hiddenName)
            awaitText("가입 반려 · 두 번째 동아리의 모임에 참여하여 함께 활동하고 싶습니다.")
            awaitText("내 가입 신청")
            tap("뒤로")
            tap("뒤로")
            tap("마이")
            tap("동아리 개설 의견", scroll = true)
            fill("동아리 이름", "새 모임")
            fill("개설 목적 및 활동 계획", "매주 모여 프로젝트를 진행합니다.")
            tap("개설 요청 제출", scroll = true)
            awaitText("검토 대기")
        } finally { runBlocking { auth.signOut() } }
    }

    @Test fun cloudStudentSeesMockClubDecisions() {
        val args = androidx.test.platform.app.InstrumentationRegistry.getArguments()
        assumeTrue(BuildConfig.BACKEND == "firebase" && args.getString("cloudMockDecisions") == "true")
        check(BuildConfig.DEBUG && com.google.firebase.FirebaseApp.getInstance().options.projectId == "gru-campus")
        val auth = requireNotNull((ui.activity.application as MopeApplication).authRepository)
        val settings = com.google.firebase.auth.FirebaseAuth.getInstance().firebaseAuthSettings
        val code = requireNotNull(args.getString("testSmsCode"))
        require(code.matches(Regex("[0-9]{6}")))
        try {
            runBlocking {
                auth.signOut()
                settings.setAppVerificationDisabledForTesting(true)
                val challenge = auth.requestPhoneCode("+16505550101", null)
                    .first { it is com.mope.app.data.repository.PhoneCodeEvent.CodeSent }
                    as com.mope.app.data.repository.PhoneCodeEvent.CodeSent
                auth.verifyPhoneCode(challenge.verificationId, code)
            }
            tap("알림", scroll = true)
            awaitText("[모의] 캠퍼스 사진반 가입 신청이 승인됐어요.")
            awaitText("[모의] 코드 연구회 가입 신청이 반려됐어요.")
            tap("[모의] 코드 연구회 가입 신청이 반려됐어요.")
            awaitText("내 가입 신청")
            awaitText("[모의] 캠퍼스 사진반")
            awaitText("[모의] 코드 연구회")
            awaitText("가입 승인 · 개발 Firebase 전용 모의 회원 신청입니다.")
            awaitText("가입 반려 · 개발 Firebase 전용 모의 회원 신청입니다.")
            ui.onAllNodesWithText("[모의] 저녁 러닝반").assertCountEquals(0)
        } finally {
            try { runBlocking { auth.signOut() } }
            finally { settings.setAppVerificationDisabledForTesting(false) }
        }
    }

    // These phases use the documented local demo accounts. Run the seed command between them.
    @Test fun seededOwnerClosesRecruitment() {
        openSeededPhoto("+16505550102")
        awaitText("가입 신청 심사")
        awaitText("홍보글 작성")
        if (ui.onAllNodesWithText("모집 중").fetchSemanticsNodes().isNotEmpty()) {
            tap("모집 중", scroll = true)
            tap("모집 마감")
        }
        awaitText("모집 마감")
    }

    @Test fun seededMemberSeesClosedRecruitment() {
        openSeededPhoto("+16505550101")
        ui.onNode(hasText("모집 마감") and hasClickAction()).assertIsNotEnabled()
        ui.onAllNodesWithText("가입 신청 심사").assertCountEquals(0)
    }

    private fun openSeededPhoto(phone: String) {
        assumeTrue(BuildConfig.BACKEND == "emulator" &&
            androidx.test.platform.app.InstrumentationRegistry.getArguments().getString("seededDemo") == "true")
        val auth = requireNotNull((ui.activity.application as MopeApplication).authRepository)
        runBlocking { auth.signOut() }
        awaitText("전화번호 인증으로 가입하고 로그인해요.")
        runBlocking {
            val code = auth.testPhoneCode(phone)
            auth.verifyPhoneCode(code.id, code.code)
        }
        tap("동아리 이름, 관심 분야로 찾아보세요", scroll = true)
        tap("찰칵 사진부", scroll = true)
        awaitText("동아리 소개")
    }

    private fun awaitText(label: String) {
        ui.waitUntil(15000) { ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun tap(label: String, scroll: Boolean = false) {
        val matcher = hasText(label) or hasContentDescription(label)
        try {
            ui.waitUntil(15000) { ui.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        } catch (timeout: ComposeTimeoutException) {
            throw AssertionError("찾을 수 없는 항목: $label\n" + ui.onRoot().printToString(), timeout)
        }
        val node = ui.onAllNodes(matcher).onLast()
        if (scroll) node.performScrollTo()
        node.performClick()
    }

    private fun fill(placeholder: String, value: String) {
        ui.onNode(hasSetTextAction() and hasText(placeholder)).performScrollTo().performTextReplacement(value)
    }

    private fun seedClub(id: String, name: String, owner: String) {
        val fields = JSONObject()
        mapOf("name" to name, "adminId" to owner, "description" to "소개", "recruitment" to "모집",
            "category" to "학술", "sourceUrl" to "https://clubunion.ssu.ac.kr/clubs/${id.removePrefix("ssu-")}")
            .forEach { (key, value) -> fields.put(key, JSONObject().put("stringValue", value)) }
        val conn = URL("http://10.0.2.2:8080/v1/projects/demo-mope/databases/(default)/documents/clubs/$id")
            .openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "PATCH"
            conn.setRequestProperty("Authorization", "Bearer owner")
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.outputStream.use { it.write(JSONObject().put("fields", fields).toString().toByteArray()) }
            check(conn.responseCode == 200)
        } finally { conn.disconnect() }
    }
}
