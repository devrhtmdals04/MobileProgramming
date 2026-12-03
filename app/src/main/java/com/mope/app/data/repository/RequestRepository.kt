package com.mope.app.data.repository

import com.mope.app.data.model.MembershipApplication
import com.mope.app.data.model.RequestStatus
import com.mope.app.data.model.Promotion
import kotlinx.coroutines.flow.Flow

data class ClubComment(val authorId: String, val text: String)

data class SurveyResponses(val counts: Map<String, Long>, val joined: Set<String>)

interface RequestRepository : ClubRequestRepository {
    fun observeSurveyResponses(): Flow<SurveyResponses>
    suspend fun setSurveyResponse(surveyId: String, joined: Boolean)
    fun observePromotionFeed(): Flow<List<Promotion>>
    suspend fun publishPromotion(clubId: String, title: String, body: String, postId: String = newRequestId()): String
    suspend fun applyToClub(clubId: String, introduction: String): String
    fun observeComments(clubId: String): Flow<List<ClubComment>>
    suspend fun postComment(clubId: String, text: String)
    fun observeClubApplications(clubId: String): Flow<List<MembershipApplication>>
    suspend fun reviewMembership(id: String, status: RequestStatus)
    fun observeMyApplications(): Flow<List<MembershipApplication>>
}
