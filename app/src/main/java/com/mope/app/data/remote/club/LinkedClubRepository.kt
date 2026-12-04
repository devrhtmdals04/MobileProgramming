package com.mope.app.data.remote.club

import com.mope.app.data.model.Club
import com.mope.app.data.model.Promotion
import com.mope.app.data.repository.ClubRepository
import com.mope.app.data.repository.ClubAdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.combine

class LinkedClubRepository(private val directory: ClubRepository, private val admins: ClubAdminRepository,
    private val promotionFeed: () -> Flow<List<Promotion>>,
    private val includeLocalClubs: Boolean = false) : ClubRepository {
    override fun observeClubs(): Flow<List<Club>> = combine(directory.observeClubs(), admins.observeLinkedClubs()) { official, linked ->
        val changes = linked.associateBy { it.id }
        official.map { source ->
            val managed = changes[source.id]
            if (managed == null && includeLocalClubs) source.copy(adminId = "", recruiting = null)
            else if (managed == null) source else source.copy(description = managed.description,
                recruitment = managed.recruitment, adminId = managed.adminId, focus = managed.focus, recruiting = managed.recruiting)
        } + if (includeLocalClubs) linked.filter { club -> official.none { it.id == club.id } } else emptyList()
    }
    override suspend fun updateTags(clubId: String, focus: String?, recruiting: Boolean?) {
        admins.updateTags(clubId, focus, recruiting)
    }
    override fun observePromotions(): Flow<List<Promotion>> =
        combinePromotions(promotionFeed(), directory.observePromotions())
}

private fun Flow<List<Promotion>>.loadResults(): Flow<Result<List<Promotion>>?> =
    map<List<Promotion>, Result<List<Promotion>>?> { Result.success(it) }
        .catch { emit(Result.failure(it)) }
        .onStart { emit(null) }

internal fun combinePromotions(posts: Flow<List<Promotion>>, cards: Flow<List<Promotion>>): Flow<List<Promotion>> =
    combine(posts.loadResults(), cards.loadResults()) { postResult, cardResult ->
        val available = postResult?.getOrNull().orEmpty() + cardResult?.getOrNull().orEmpty()
        when {
            available.isNotEmpty() -> available
            postResult == null || cardResult == null -> null
            postResult.isFailure -> throw postResult.exceptionOrNull()!!
            cardResult.isFailure -> throw cardResult.exceptionOrNull()!!
            else -> emptyList()
        }
    }.filterNotNull()
