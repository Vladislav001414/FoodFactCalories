package com.example.foodfactcalories.presentation.food

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.repository.ScannedFoodRepository
import com.example.foodfactcalories.presentation.util.UiError
import com.example.foodfactcalories.presentation.util.toUiError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FoodScreenVM @Inject constructor(
    private val foodRepository: FoodRepository,
    private val scannedFoodRepository: ScannedFoodRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {


    private val route = savedStateHandle.toRoute<FoodRoute>()
    val mealType: MealType? = route.mealType
    val date: LocalDate? = route.dateIso?.let { LocalDate.parse(it) }
    private val _searchQuery = MutableStateFlow("")
    private val _selectedTab = MutableStateFlow(FoodTab.API)
    private val _isSearchingOnline = MutableStateFlow(false)
    private val searchedApiQueries = mutableSetOf<String>()

    private val _errorEvents = Channel<UiError>(Channel.BUFFERED)
    val errorEvents = _errorEvents.receiveAsFlow()

    private val _retryTrigger = MutableStateFlow(0)




    val uiState: StateFlow<FoodScreenUiState> = _retryTrigger.flatMapLatest { _ ->
        combine(
            _selectedTab,
            _searchQuery,
            _isSearchingOnline,
            foodRepository.getFoodList(),
            scannedFoodRepository.getScannedFoodList()
        ) { tab, query, isSearchOnline, foodListApi, scannedFoodList ->

            val cleanQuery = query.trim()

            val filteredApi = if (cleanQuery.isEmpty()) foodListApi
            else foodListApi.filter { it.name.contains(cleanQuery, ignoreCase = true) }

            val filteredScanned = if (cleanQuery.isEmpty()) scannedFoodList
            else scannedFoodList.filter { it.name.contains(cleanQuery, ignoreCase = true) }

            FoodScreenUiState.Success(
                selectedTab = tab,
                searchQuery = query,
                isSearchingOnline = isSearchOnline,
                apiFood = filteredApi,
                scannedFood = filteredScanned
            ) as FoodScreenUiState
        }
            .catch { exception ->
                if (exception is kotlin.coroutines.cancellation.CancellationException) throw exception
                emit(FoodScreenUiState.Error(UiError.UNKNOWN))
            }
    }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FoodScreenUiState.IsLoading
    )

    init {
        observeEmptySearchResults()
    }



    @OptIn(FlowPreview::class)
    private fun observeEmptySearchResults() {
        viewModelScope.launch {
            _searchQuery
                .map { it.trim() }
                .debounce(800L.milliseconds)
                .distinctUntilChanged()
                .collect { query ->
                    val currentState = uiState.value as? FoodScreenUiState.Success ?: return@collect
                    val normalized = query.lowercase()

                    if (currentState.selectedTab == FoodTab.API &&
                        normalized.length >= 3 &&
                        currentState.apiFood.isEmpty() &&
                        normalized !in searchedApiQueries
                    ) {
                        performOnlineSearch(query)

                    }
                }
        }
    }


    fun searchOnline(rawQuery: String = _searchQuery.value) {
        val cleanQuery = rawQuery.trim()
        val normalized = cleanQuery.lowercase()
        if (cleanQuery.isEmpty() || normalized in searchedApiQueries || _isSearchingOnline.value) return

        viewModelScope.launch {
            performOnlineSearch(cleanQuery)
        }
    }

    private suspend fun performOnlineSearch(cleanQuery: String) {
        val normalized = cleanQuery.lowercase()
        searchedApiQueries.add(normalized)
        _isSearchingOnline.value = true
        try {
            _selectedTab.value = FoodTab.API
            foodRepository.searchAndCacheFromApi(query = cleanQuery)
        }
        catch (e: CancellationException) {
            searchedApiQueries.remove(normalized)
            throw e
        } catch (e: Exception) {
        searchedApiQueries.remove(normalized)
            _errorEvents.send(e.toUiError())
    }
        finally {
            _isSearchingOnline.value = false
        }
    }

    fun onRetry() {
        _retryTrigger.update { it + 1 }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun selectTab(tab: FoodTab) {
        _selectedTab.value = tab
    }

}