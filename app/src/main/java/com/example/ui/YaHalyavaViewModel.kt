package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminPreferencesRepository
import com.example.data.local.YaHalyavaRepository
import com.example.data.model.AdPlacementEntity
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface RecoveryUiState {
    data object Idle : RecoveryUiState
    data class CodeGenerated(val email: String, val generatedCode: String) : RecoveryUiState
    data object Completed : RecoveryUiState
    data class Error(val messageKey: String) : RecoveryUiState
}

class YaHalyavaViewModel(
    private val repository: YaHalyavaRepository,
    private val adminPrefs: AdminPreferencesRepository
) : ViewModel() {

    val language: StateFlow<PortalLanguage> = adminPrefs.portalLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortalLanguage.DE)

    val adminEmail: StateFlow<String> = adminPrefs.adminEmail
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AdminPreferencesRepository.DEFAULT_ADMIN_EMAIL
        )

    private val _selectedCategory = MutableStateFlow(DealCategory.ALL)
    val selectedCategory: StateFlow<DealCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _authErrorKey = MutableStateFlow<String?>(null)
    val authErrorKey: StateFlow<String?> = _authErrorKey.asStateFlow()

    private val _recoveryState = MutableStateFlow<RecoveryUiState>(RecoveryUiState.Idle)
    val recoveryState: StateFlow<RecoveryUiState> = _recoveryState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val filteredDeals: StateFlow<List<DealEntity>> = combine(
        repository.publishedDeals,
        _selectedCategory,
        _searchQuery
    ) { deals, category, query ->
        val trimmed = query.trim()
        deals.filter { deal ->
            val matchesCategory = category == DealCategory.ALL || deal.category == category.name
            val matchesQuery = trimmed.isEmpty() ||
                deal.title.contains(trimmed, ignoreCase = true) ||
                deal.summary.contains(trimmed, ignoreCase = true) ||
                deal.brandName.contains(trimmed, ignoreCase = true) ||
                deal.promoCode.contains(trimmed, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredDeals: StateFlow<List<DealEntity>> = repository.publishedDeals
        .combine(MutableStateFlow(Unit)) { deals, _ -> deals.filter { it.isFeatured } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedDeals: StateFlow<List<DealEntity>> = repository.bookmarkedDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDealsForAdmin: StateFlow<List<DealEntity>> = repository.allDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAds: StateFlow<List<AdPlacementEntity>> = repository.activeAds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAdsForAdmin: StateFlow<List<AdPlacementEntity>> = repository.allAds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observeDeal(dealId: Long): Flow<DealEntity?> = repository.observeDeal(dealId)

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == PortalLanguage.DE) PortalLanguage.RU else PortalLanguage.DE
            adminPrefs.setLanguage(next)
        }
    }

    fun setLanguage(lang: PortalLanguage) {
        viewModelScope.launch {
            adminPrefs.setLanguage(lang)
        }
    }

    fun selectCategory(category: DealCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmark(deal: DealEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(deal.id, deal.isBookmarked)
        }
    }

    fun recordDealView(dealId: Long) {
        viewModelScope.launch {
            repository.incrementDealViews(dealId)
        }
    }

    fun recordAdClick(adId: Long) {
        viewModelScope.launch {
            repository.incrementAdClicks(adId)
        }
    }

    fun loginAdmin(email: String, password: String) {
        viewModelScope.launch {
            _authErrorKey.value = null
            val ok = adminPrefs.verifyCredentials(email, password)
            if (ok) {
                _isAdminAuthenticated.value = true
            } else {
                _authErrorKey.value = "INVALID_CREDENTIALS"
            }
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
    }

    fun clearAuthError() {
        _authErrorKey.value = null
    }

    fun startPasswordRecovery(email: String) {
        viewModelScope.launch {
            val result = adminPrefs.initiatePasswordRecovery(email)
            result.onSuccess { code ->
                _recoveryState.value = RecoveryUiState.CodeGenerated(email.trim(), code)
            }.onFailure { err ->
                _recoveryState.value = RecoveryUiState.Error(err.message ?: "EMAIL_MISMATCH")
            }
        }
    }

    fun confirmPasswordRecovery(email: String, code: String, newPassword: String) {
        viewModelScope.launch {
            val result = adminPrefs.completePasswordRecovery(email, code, newPassword)
            result.onSuccess {
                _recoveryState.value = RecoveryUiState.Completed
                _isAdminAuthenticated.value = true
            }.onFailure { err ->
                _recoveryState.value = RecoveryUiState.Error(err.message ?: "INVALID_CODE")
            }
        }
    }

    fun resetRecoveryState() {
        _recoveryState.value = RecoveryUiState.Idle
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = adminPrefs.changePassword(currentPassword, newPassword)
            result.onSuccess {
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message)
            }
        }
    }

    fun updateAdminEmail(newEmail: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = adminPrefs.updateAdminEmail(newEmail)
            result.onSuccess {
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message)
            }
        }
    }

    fun saveDeal(deal: DealEntity) {
        viewModelScope.launch {
            repository.saveDeal(deal)
        }
    }

    fun deleteDeal(id: Long) {
        viewModelScope.launch {
            repository.deleteDeal(id)
        }
    }

    fun saveAd(ad: AdPlacementEntity) {
        viewModelScope.launch {
            repository.saveAd(ad)
        }
    }

    fun deleteAd(id: Long) {
        viewModelScope.launch {
            repository.deleteAd(id)
        }
    }

    fun postStatusMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(
        private val repository: YaHalyavaRepository,
        private val adminPrefs: AdminPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return YaHalyavaViewModel(repository, adminPrefs) as T
        }
    }
}
