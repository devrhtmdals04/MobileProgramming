package com.mope.app.data

import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.mope.app.MainActivity
import com.mope.app.MopeApplication
import com.mope.app.data.mock.MockClubRepository
import com.mope.app.data.model.*
import com.mope.app.data.repository.RequestRepository
import com.mope.app.ui.components.LoadState
import com.mope.app.ui.screens.home.HomeScreen
import com.mope.app.ui.screens.request.ClubActionScreen
import com.mope.app.ui.screens.request.MembershipReview
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.*
import org.junit.Rule
import org.junit.Test

class ClubRegressionUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private val club = Club("test", "테스트 모임", "학술", "소개", "매주", "owner", recruiting = true)
    private val backend: RequestRepository
        get() {
            org.junit.Assume.assumeTrue(com.mope.app.BuildConfig.BACKEND == "emulator")
            return requireNotNull((ui.activity.application as MopeApplication).clubRequestRepository)
        }

    @Test fun applicationControlsStayLockedUntilSubmissionReturns() {
        val submitted = CompletableDeferred<Unit>()
        val requests = object : RequestRepository by backend {
            override fun observeMyApplications() = flowOf(emptyList<MembershipApplication>())
            override suspend fun applyToClub(clubId: String, introduction: String): String {
                submitted.await()
                return "application"
            }
        }
        val directory = object : com.mope.app.data.repository.ClubRepository by MockClubRepository() {
            override fun observeClubs() = flowOf(listOf(club))
        }
        ui.activityRule.scenario.onActivity { it.setContent { ClubActionScreen(club.id, false, "member", directory, requests, {}, {}) } }
        fun fill(label: String, value: String) = ui.onNode(hasSetTextAction() and hasText(label)).performScrollTo().performTextReplacement(value)
        fill("이름", "회원")
        fill("소속 학과", "컴퓨터학부")
        fill("010-0000-0000", "01012345678")
        fill("함께하고 싶은 이유를 적어 주세요", "동아리 회원들과 매주 함께 모여 다양한 프로젝트를 진행하며 배우고 싶습니다.")
        val schedule = ui.onNodeWithText("매주 일정에 참여할 수 있어요. *")
        val consent = ui.onNodeWithText("개인정보 수집·이용 및 동아리 제공에 동의해요. (필수)")
        schedule.performScrollTo().performClick()
        consent.performScrollTo().performClick()
        ui.onNodeWithText("신청서 제출하기").performScrollTo().performClick()
        schedule.assertIsNotEnabled()
        consent.assertIsNotEnabled()
        ui.onNodeWithContentDescription("학년 선택").assertIsNotEnabled()
        submitted.complete(Unit)
    }

    @Test fun reviewHidesStaleDecisionsThroughRetry() {
        val failure = CompletableDeferred<Unit>()
        val refreshed = CompletableDeferred<Unit>()
        val pending = MembershipApplication("id", club.id, "user", "지원 내용", RequestStatus.PENDING)
        var attempts = 0
        val requests = object : RequestRepository by backend {
            override fun observeClubApplications(clubId: String) = flow {
                if (++attempts == 1) {
                    emit(listOf(pending))
                    failure.await()
                    error("연결 오류")
                }
                refreshed.await()
                emit(listOf(pending.copy(status = RequestStatus.APPROVED)))
            }
        }
        ui.activityRule.scenario.onActivity { it.setContent { MembershipReview(club.id, requests) {} } }
        ui.onNodeWithText("가입 반려").assertExists()
        failure.complete(Unit)
        ui.onNodeWithText("다시 시도").assertExists()
        ui.onNodeWithText("가입 반려").assertDoesNotExist()
        ui.onNodeWithText("다시 시도").performClick()
        ui.onNodeWithText("가입 승인").assertDoesNotExist()
        ui.onNodeWithText("가입 반려").assertDoesNotExist()
        refreshed.complete(Unit)
        ui.onNodeWithText("가입 승인").assertExists()
        ui.onNodeWithText("가입 반려").assertDoesNotExist()
    }

    @Test fun homeShowsCountOnlyAfterDirectoryArrives() {
        val clubs = mutableStateOf(emptyList<Club>())
        val posts = listOf(Promotion("post", club.id, "모집", "본문"))
        ui.activityRule.scenario.onActivity { it.setContent { HomeScreen(LoadState.Content(posts), {}, {}, clubs.value) } }
        ui.onNodeWithText("지금 모집 중인 모임을 만나보세요").assertExists()
        ui.onNodeWithText("지금 모집 중인 0개의 모임을 만나보세요").assertDoesNotExist()
        ui.runOnIdle { clubs.value = listOf(club) }
        ui.onNodeWithText("지금 모집 중인 1개의 모임을 만나보세요").assertExists()
    }
}
