package com.mope.app.ui.screens.club

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mope.app.data.model.Club
import com.mope.app.data.model.Promotion
import com.mope.app.data.repository.ClubRepository
import com.mope.app.ui.components.LoadState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface DetailContent
data class PromotionOnly(val post: Promotion) : DetailContent
data class ClubDetail(val club: Club, val promotion: Promotion? = null) : DetailContent
class ClubViewModel(private val repository: ClubRepository, private val id: String, private val isPromotion: Boolean) : ViewModel() {
    private val tagFailure = MutableStateFlow(false)
    val tagUpdateFailed = tagFailure.asStateFlow()

    fun updateTags(clubId: String, focus: String?, recruiting: Boolean?, editorId: String?) {
        if (editorId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                repository.updateTags(clubId, focus, recruiting)
                tagFailure.value = false
            } catch (e: com.mope.app.data.repository.RequestFailure) {
                tagFailure.value = true
            }
        }
    }
    private val refresh = MutableStateFlow(0)
    fun retry() { refresh.value++ }
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state = refresh.flatMapLatest {
        val posts = if (isPromotion) repository.observePromotions() else flowOf(emptyList())
        val directory = repository.observeClubs().catch {
            if (isPromotion) emit(emptyList()) else throw it
        }
        combine(directory, posts) { clubs, promotions ->
            val post = promotions.find { it.id == id }
            val clubId = if (isPromotion) post?.clubId else id
            val club = clubs.find { it.id == clubId }
            when {
                club != null -> LoadState.Content(ClubDetail(club, post))
                post != null -> LoadState.Content(PromotionOnly(post))
                else -> LoadState.Empty
            }
        }.onStart { emit(LoadState.Loading) }
            .catch { emit(LoadState.Error("상세 정보를 불러오지 못했어요. 연결을 확인해 주세요.")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoadState.Loading)
}
