package com.mope.app.ui.screens.club

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mope.app.data.model.Club
import com.mope.app.data.model.Promotion
import com.mope.app.data.repository.ClubRepository
import com.mope.app.ui.components.LoadState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ClubDetail(val club: Club, val promotion: Promotion? = null)
class ClubViewModel(private val repository: ClubRepository, private val id: String, private val isPromotion: Boolean) : ViewModel() {
    fun updateTags(clubId: String, focus: String, recruiting: Boolean, editorId: String?) {
        if (editorId.isNullOrBlank()) return
        viewModelScope.launch {
            val club = repository.observeClubs().first().find { it.id == clubId } ?: return@launch
            val post = if (isPromotion) repository.observePromotions().first().find { it.id == id } else null
            val author = post?.authorId?.takeIf { it.isNotBlank() }
                ?: if (!isPromotion) club.adminId.takeIf { it.isNotBlank() } else null
            if (editorId != author) return@launch
            repository.updateTags(clubId, focus, recruiting)
        }
    }
    private val refresh = MutableStateFlow(0)
    fun retry() { refresh.value++ }
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state = refresh.flatMapLatest {
        val posts = if (isPromotion) repository.observePromotions() else flowOf(emptyList())
        combine(repository.observeClubs(), posts) { clubs, promotions ->
            val post = promotions.find { it.id == id }
            val clubId = if (isPromotion) post?.clubId else id
            val club = clubs.find { it.id == clubId }
            if (club == null) LoadState.Empty else LoadState.Content(ClubDetail(club, post))
        }.onStart { emit(LoadState.Loading) }
            .catch { emit(LoadState.Error("상세 정보를 불러오지 못했어요. 연결을 확인해 주세요.")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoadState.Loading)
}
