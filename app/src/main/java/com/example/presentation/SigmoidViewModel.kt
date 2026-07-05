package com.example.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.*
import com.example.domain.usecase.CastVoteUseCase
import com.example.domain.usecase.GetCommentsUseCase
import com.example.domain.usecase.GetMarketByIdUseCase
import com.example.domain.usecase.GetMarketsUseCase
import com.example.domain.usecase.GetSubmissionsUseCase
import com.example.domain.usecase.GetUserProfileUseCase
import com.example.domain.usecase.GetVotesUseCase
import com.example.domain.usecase.PopulateInitialDataUseCase
import com.example.domain.usecase.SubmitMarketUseCase
import com.example.domain.usecase.UpdateSubmissionStateUseCase
import com.example.domain.usecase.AddCommentUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Tab {
    object Home : Tab
    object Explore : Tab
    object Profile : Tab
    object SubmissionStatus : Tab
    object AllPredictions : Tab
}

sealed interface NetworkState {
    object Idle : NetworkState
    object Loading : NetworkState
    object Success : NetworkState
    data class Error(val message: String) : NetworkState
}

data class WizardDraft(
    val category: MarketCategory = MarketCategory.POLITICS,
    val question: String = "",
    val outcomeType: OutcomeType = OutcomeType.BINARY, // BINARY | MULTIPLE
    val outcomes: List<String> = listOf("Yes", "No"),
    val closesOnDisplay: String = "Select date and time",
    val criteria: String = "Calculated based on verified public reports.",
    val source: String = "Official consensus portal metrics."
)

data class FilterState(
    val category: MarketCategory? = null, // null means "All"
    val sortBy: SortOption = SortOption.MOST_ACTIVE,
    val timeRange: TimeRange = TimeRange.ALL_TIME
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SigmoidViewModel(
    private val getMarketsUseCase: GetMarketsUseCase,
    private val getMarketByIdUseCase: GetMarketByIdUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val getVotesUseCase: GetVotesUseCase,
    private val getSubmissionsUseCase: GetSubmissionsUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val castVoteUseCase: CastVoteUseCase,
    private val submitMarketUseCase: SubmitMarketUseCase,
    private val updateSubmissionStateUseCase: UpdateSubmissionStateUseCase,
    private val addCommentUseCase: AddCommentUseCase,
    private val populateInitialDataUseCase: PopulateInitialDataUseCase
) : ViewModel() {

    // Seeding & Setup Status
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized = _isInitialized.asStateFlow()

    // Network Sync / Error State
    private val _networkState = MutableStateFlow<NetworkState>(NetworkState.Idle)
    val networkState = _networkState.asStateFlow()

    // Navigation & View State
    private val _activeTab = MutableStateFlow<Tab>(Tab.SubmissionStatus)
    val activeTab = _activeTab.asStateFlow()

    private val _selectedMarketId = MutableStateFlow<Int?>(null)
    val selectedMarketId = _selectedMarketId.asStateFlow()

    // Interactive State Simulator (using robust ApprovalState enum)
    private val _activeApprovalState = MutableStateFlow(ApprovalState.REJECTED)
    val activeApprovalState = _activeApprovalState.asStateFlow()

    // Search and Filter States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isSearchFocused = MutableStateFlow(false)
    val isSearchFocused = _isSearchFocused.asStateFlow()

    private val _exploreCategory = MutableStateFlow<MarketCategory?>(null) // null = All
    val exploreCategory = _exploreCategory.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    // Creation Wizard Draft State
    private val _wizardStep = MutableStateFlow(1)
    val wizardStep = _wizardStep.asStateFlow()

    private val _wizardDraft = MutableStateFlow(WizardDraft())
    val wizardDraft = _wizardDraft.asStateFlow()

    // Theme state
    private val _isDarkTheme = MutableStateFlow<Boolean?>(null)
    val isDarkTheme = _isDarkTheme.asStateFlow()

    fun toggleTheme(currentDark: Boolean) {
        _isDarkTheme.value = !currentDark
    }

    // Toast/Notification flow
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            populateInitialDataUseCase()
            _isInitialized.value = true
        }
    }

    // Core Domain Streams
    val markets: StateFlow<List<Market>> = getMarketsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val submissions: StateFlow<List<Submission>> = getSubmissionsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val votes: StateFlow<List<Vote>> = getVotesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = getUserProfileUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile("Emeka Okafor", "@emeka", 72, listOf(55, 62, 58, 72, 72), listOf("Apr", "May", "Jun", "Jul", "Today")))

    // Dynamically computed comments for the currently selected market
    val activeMarketComments: StateFlow<List<Comment>> = _selectedMarketId
        .flatMapLatest { marketId ->
            if (marketId != null) getCommentsUseCase(marketId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered markets logic
    val filteredMarkets: StateFlow<List<Market>> = combine(
        markets,
        _searchQuery,
        _exploreCategory,
        _filterState
    ) { rawMarkets, query, expCat, filters ->
        var list = rawMarkets

        // Category tabs filter on Explore
        if (expCat != null) {
            list = list.filter { 
                it.category.equals(expCat.displayName, ignoreCase = true) ||
                it.category.equals(expCat.apiValue, ignoreCase = true) ||
                it.category.equals(expCat.name, ignoreCase = true)
            }
        }

        // Search text query
        if (query.isNotBlank()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
            }
        }

        // Custom Filters overlay
        if (filters.category != null) {
            val filterCat = filters.category
            list = list.filter { 
                it.category.equals(filterCat.displayName, ignoreCase = true) ||
                it.category.equals(filterCat.apiValue, ignoreCase = true) ||
                it.category.equals(filterCat.name, ignoreCase = true)
            }
        }

        // Sorting
        when (filters.sortBy) {
            SortOption.MOST_ACTIVE, SortOption.MOST_VOTES -> list = list.sortedByDescending { it.totalVotes }
            SortOption.ENDING_SOON -> list = list.sortedBy { it.timeLeft }
            SortOption.NEWEST -> list = list.sortedByDescending { it.id }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Action Handlers ---

    fun navigateTo(tab: Tab) {
        _activeTab.value = tab
        _selectedMarketId.value = null
    }

    fun selectMarket(marketId: Int) {
        _selectedMarketId.value = marketId
    }

    fun clearMarketSelection() {
        _selectedMarketId.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // --- Network API Sync and DB Caching (SSOT) ---

    fun refreshMarkets(forceError: Boolean = false, forceEmpty: Boolean = false, latencyMs: Long = 1000L) {
        viewModelScope.launch {
            _networkState.value = NetworkState.Loading
            try {
                getMarketsUseCase.repository.syncMarkets(forceError, forceEmpty, latencyMs)
                _networkState.value = NetworkState.Success
            } catch (e: Exception) {
                _networkState.value = NetworkState.Error(e.message ?: "Something went wrong")
                showToast("Sync failed: ${e.message}")
            }
        }
    }

    fun clearMarkets() {
        viewModelScope.launch {
            getMarketsUseCase.repository.clearCache()
            _networkState.value = NetworkState.Success
            showToast("Local cache cleared!")
        }
    }

    fun resetMarkets() {
        viewModelScope.launch {
            _networkState.value = NetworkState.Loading
            try {
                getMarketsUseCase.repository.clearCache()
                populateInitialDataUseCase()
                _networkState.value = NetworkState.Success
                showToast("Database reset with initial markets!")
            } catch (e: Exception) {
                _networkState.value = NetworkState.Error(e.message ?: "Failed to reset")
            }
        }
    }

    // --- Search & Filter Actions ---

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchFocus(isFocused: Boolean) {
        _isSearchFocused.value = isFocused
    }

    fun setExploreCategory(category: MarketCategory?) {
        _exploreCategory.value = category
    }

    fun updateFilters(category: MarketCategory?, sortBy: SortOption, timeRange: TimeRange) {
        _filterState.value = FilterState(category, sortBy, timeRange)
    }

    fun resetFilters() {
        _filterState.value = FilterState()
    }

    // --- Creation Wizard Actions ---

    fun startWizard() {
        _wizardStep.value = 1
        _wizardDraft.value = WizardDraft()
    }

    fun setWizardStep(step: Int) {
        _wizardStep.value = step
    }

    fun updateWizardCategory(category: MarketCategory) {
        _wizardDraft.value = _wizardDraft.value.copy(category = category)
    }

    fun updateWizardQuestion(question: String) {
        _wizardDraft.value = _wizardDraft.value.copy(question = question)
    }

    fun updateWizardOutcomeType(type: OutcomeType) {
        val outcomes = if (type == OutcomeType.BINARY) listOf("Yes", "No") else listOf("Yes", "No", "Maybe")
        _wizardDraft.value = _wizardDraft.value.copy(outcomeType = type, outcomes = outcomes)
    }

    fun updateWizardOutcomeText(index: Int, text: String) {
        val currentOutcomes = _wizardDraft.value.outcomes.toMutableList()
        if (index in currentOutcomes.indices) {
            currentOutcomes[index] = text
            _wizardDraft.value = _wizardDraft.value.copy(outcomes = currentOutcomes)
        }
    }

    fun addWizardOutcome() {
        val currentOutcomes = _wizardDraft.value.outcomes.toMutableList()
        if (currentOutcomes.size < 4) {
            currentOutcomes.add("Option ${currentOutcomes.size + 1}")
            _wizardDraft.value = _wizardDraft.value.copy(outcomes = currentOutcomes)
        }
    }

    fun removeWizardOutcome(index: Int) {
        val currentOutcomes = _wizardDraft.value.outcomes.toMutableList()
        if (currentOutcomes.size > 2 && index in currentOutcomes.indices) {
            currentOutcomes.removeAt(index)
            _wizardDraft.value = _wizardDraft.value.copy(outcomes = currentOutcomes)
        }
    }

    fun updateWizardRules(closesOn: String, source: String, criteria: String) {
        _wizardDraft.value = _wizardDraft.value.copy(
            closesOnDisplay = closesOn,
            source = source,
            criteria = criteria
        )
    }

    fun submitWizardDraft() {
        viewModelScope.launch {
            val draft = _wizardDraft.value
            val newSubmission = Submission(
                title = draft.question.ifBlank { "Will Nigeria's inflation rate be below 15% by Dec 31, 2026?" },
                category = draft.category.displayName,
                closesOnDisplay = draft.closesOnDisplay,
                source = draft.source,
                criteria = draft.criteria,
                stateIndex = ApprovalState.SUBMITTED.index, // Starts at "Submitted" state
                outcomes = draft.outcomes
            )
            submitMarketUseCase(newSubmission)
            
            // Set the interactive simulator state to SUBMITTED
            _activeApprovalState.value = ApprovalState.SUBMITTED
            
            _activeTab.value = Tab.SubmissionStatus
            _selectedMarketId.value = null
            showToast("Market submission created and placed under review!")
        }
    }

    // --- Simulator Actions ---

    fun changeApprovalSimulatorState(state: ApprovalState) {
        _activeApprovalState.value = state
        viewModelScope.launch {
            // Sync with DB submission if one exists
            val currentSubmissions = submissions.value
            if (currentSubmissions.isNotEmpty()) {
                val latestId = currentSubmissions.first().id
                updateSubmissionStateUseCase(latestId, state.index)
            }
        }
    }

    // --- Core Casting Votes & Comments Actions ---

    fun castVote(marketId: Int, optionText: String, reasoning: String) {
        viewModelScope.launch {
            val vote = Vote(
                marketId = marketId,
                option = optionText,
                reasoning = reasoning,
                date = "Just now",
                status = "Active"
            )
            castVoteUseCase(vote)

            val comment = Comment(
                marketId = marketId,
                user = "Emeka Okafor",
                handle = "@emeka",
                avatar = "https://api.dicebear.com/7.x/adventurer/svg?seed=Emeka",
                voted = optionText,
                time = "Just now",
                text = reasoning.ifBlank { "Placed forecast vote." }
            )
            addCommentUseCase(comment)
            showToast("Vote successfully registered!")
        }
    }

    class Factory(
        private val getMarketsUseCase: GetMarketsUseCase,
        private val getMarketByIdUseCase: GetMarketByIdUseCase,
        private val getCommentsUseCase: GetCommentsUseCase,
        private val getVotesUseCase: GetVotesUseCase,
        private val getSubmissionsUseCase: GetSubmissionsUseCase,
        private val getUserProfileUseCase: GetUserProfileUseCase,
        private val castVoteUseCase: CastVoteUseCase,
        private val submitMarketUseCase: SubmitMarketUseCase,
        private val updateSubmissionStateUseCase: UpdateSubmissionStateUseCase,
        private val addCommentUseCase: AddCommentUseCase,
        private val populateInitialDataUseCase: PopulateInitialDataUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SigmoidViewModel(
                getMarketsUseCase,
                getMarketByIdUseCase,
                getCommentsUseCase,
                getVotesUseCase,
                getSubmissionsUseCase,
                getUserProfileUseCase,
                castVoteUseCase,
                submitMarketUseCase,
                updateSubmissionStateUseCase,
                addCommentUseCase,
                populateInitialDataUseCase
            ) as T
        }
    }
}
