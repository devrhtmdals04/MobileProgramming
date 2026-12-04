package com.mope.app.ui

import com.mope.app.data.mock.MockClubRepository
import com.mope.app.data.model.Club
import com.mope.app.data.repository.ClubRepository
import com.mope.app.ui.components.LoadState
import com.mope.app.ui.screens.club.ClubViewModel
import com.mope.app.ui.screens.club.PromotionOnly
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ClubDetailFallbackTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun failedDirectoryStillShowsSelectedPost() = runTest {
        val repository = object : ClubRepository by MockClubRepository() {
            override fun observeClubs(): Flow<List<Club>> = flow { error("offline") }
        }
        val post = repository.observePromotions().first().first()
        val vm = ClubViewModel(repository, post.id, true)
        assertEquals(LoadState.Content(PromotionOnly(post)), vm.state.first { it != LoadState.Loading })
    }
}
