package com.example.worder.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.worder.data.CategoryDto
import com.example.worder.data.CategoryRepository
import com.example.worder.data.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState
    data class Success(
        val categories: List<CategoryDto>,
        val hasMore: Boolean,
        val isLoadingMore: Boolean,
        val isRefreshing: Boolean = false,
        val notice: String? = null
    ) : CategoriesUiState
    data class Error(val message: String) : CategoriesUiState
}

class CategoriesViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = CategoryRepository(app)
    private val _state = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)
    val state: StateFlow<CategoriesUiState> = _state.asStateFlow()
    private val _language = MutableStateFlow("Английский")
    val language: StateFlow<String> = _language.asStateFlow()
    private var observeJob: Job? = null
    private var requestJob: Job? = null
    private var currentLanguage = "Английский"

    init {
        viewModelScope.launch {
            SettingsRepository(app).settings.map { it.language }.distinctUntilChanged().collect { language ->
                currentLanguage = language
                _language.value = language
                requestJob?.cancel()
                observeJob?.cancel()
                _state.value = CategoriesUiState.Loading
                observeJob = viewModelScope.launch {
                    repository.observe(language).collect { categories ->
                        // Updates caused by Database Inspector automatically flow to Compose.
                        val current = _state.value
                        val page = repository.pagination(language)
                        _state.value = CategoriesUiState.Success(
                            categories = categories,
                            hasMore = page?.hasMore ?: false,
                            isLoadingMore = (current as? CategoriesUiState.Success)?.isLoadingMore == true,
                            isRefreshing = (current as? CategoriesUiState.Success)?.isRefreshing == true,
                            notice = (current as? CategoriesUiState.Success)?.notice
                        )
                    }
                }
                requestJob = viewModelScope.launch {
                    if (!repository.hasCachedData(language)) refreshInternal(language, showSpinner = true)
                }
            }
        }
    }

    fun refresh() {
        if (requestJob?.isActive == true) return
        val language = currentLanguage
        requestJob = viewModelScope.launch { refreshInternal(language, showSpinner = false) }
    }

    fun loadFirstPage() {
        if (requestJob?.isActive == true) return
        val language = currentLanguage
        requestJob = viewModelScope.launch {
            if (!repository.hasCachedData(language)) refreshInternal(language, showSpinner = true)
        }
    }

    private suspend fun refreshInternal(language: String, showSpinner: Boolean) {
        val old = _state.value
        if (showSpinner && old !is CategoriesUiState.Success) _state.value = CategoriesUiState.Loading
        else if (old is CategoriesUiState.Success) _state.value = old.copy(isRefreshing = true, notice = null)
        try {
            repository.refresh(language)
            // Flow supplies actual content, not a separate snapshot.
            val current = _state.value
            if (current is CategoriesUiState.Success) {
                _state.value = current.copy(isRefreshing = false, notice = null)
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            val current = _state.value
            _state.value = if (current is CategoriesUiState.Success && current.categories.isNotEmpty())
                current.copy(isRefreshing = false, notice = "Не удалось обновить: ${e.message}. Показаны сохранённые данные")
            else CategoriesUiState.Error(e.message ?: "Нет сети и сохранённых категорий")
        }
    }

    fun loadMore() {
        val old = _state.value as? CategoriesUiState.Success ?: return
        if (!old.hasMore || old.isLoadingMore || old.isRefreshing || requestJob?.isActive == true) return
        val language = currentLanguage
        _state.value = old.copy(isLoadingMore = true, notice = null)
        requestJob = viewModelScope.launch {
            try {
                repository.loadMore(language)
                val current = _state.value as? CategoriesUiState.Success ?: return@launch
                val page = repository.pagination(language)
                _state.value = current.copy(isLoadingMore = false, hasMore = page?.hasMore ?: false)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val current = _state.value as? CategoriesUiState.Success ?: return@launch
                _state.value = current.copy(isLoadingMore = false, notice = "Не удалось загрузить ещё: ${e.message}")
            }
        }
    }
}
