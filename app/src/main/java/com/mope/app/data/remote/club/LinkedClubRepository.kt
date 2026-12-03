package com.mope.app.data.remote.club

import com.mope.app.data.model.Club
import com.mope.app.data.model.Promotion
import com.mope.app.data.repository.ClubRepository
import com.mope.app.data.repository.ClubAdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class LinkedClubRepository(private val directory: ClubRepository, private val admins: ClubAdminRepository,
    private val promotionFeed: () -> Flow<List<Promotion>>,
    private val includeLocalClubs: Boolean = false) : ClubRepository {
    private val tagOverrides = MutableStateFlow<Map<String, Pair<String, Boolean>>>(emptyMap())
    override fun observeClubs(): Flow<List<Club>> = combine(directory.observeClubs(), admins.observeLinkedClubs(), tagOverrides) { official, linked, tags ->
        val changes = linked.associateBy { it.id }
        val merged = official.map { source ->
            val managed = changes[source.id]
            if (managed == null) source else source.copy(description = managed.description,
                recruitment = managed.recruitment, adminId = managed.adminId)
        } + if (includeLocalClubs) linked.filter { club -> official.none { it.id == club.id } } else emptyList()
        merged.map { club ->
            val tag = tags[club.id] ?: return@map club
            club.copy(focus = tag.first, recruiting = tag.second)
        }
    }
    override suspend fun updateTags(clubId: String, focus: String, recruiting: Boolean) {
        tagOverrides.value = tagOverrides.value + (clubId to (focus to recruiting))
    }
    override fun observePromotions(): Flow<List<Promotion>> =
        combine(promotionFeed(), directory.observePromotions()) { posts, directoryCards ->
            posts + directoryCards
        }
}
