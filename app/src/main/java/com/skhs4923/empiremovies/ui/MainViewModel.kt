package com.skhs4923.empiremovies.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skhs4923.empiremovies.data.model.ContinueWatchingEntry
import com.skhs4923.empiremovies.data.model.DiscoverSection
import com.skhs4923.empiremovies.data.model.MovieDetails
import com.skhs4923.empiremovies.data.model.MovieItem
import com.skhs4923.empiremovies.data.remote.CatalogRepository
import com.skhs4923.empiremovies.sync.FirebaseLibrarySync
import com.skhs4923.empiremovies.updater.AppReleaseInfo
import com.skhs4923.empiremovies.updater.GitHubReleaseUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repo: CatalogRepository = CatalogRepository(),
    private val sync: FirebaseLibrarySync = FirebaseLibrarySync(),
    private val updater: GitHubReleaseUpdater = GitHubReleaseUpdater(),
) : ViewModel() {

    private val _sections = MutableStateFlow<List<DiscoverSection>>(emptyList())
    val sections: StateFlow<List<DiscoverSection>> = _sections.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MovieItem>>(emptyList())
    val searchResults: StateFlow<List<MovieItem>> = _searchResults.asStateFlow()

    private val _activePlayer = MutableStateFlow<MovieDetails?>(null)
    val activePlayer: StateFlow<MovieDetails?> = _activePlayer.asStateFlow()

    private val _continueWatching = MutableStateFlow<List<ContinueWatchingEntry>>(emptyList())
    val continueWatching: StateFlow<List<ContinueWatchingEntry>> = _continueWatching.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppReleaseInfo?>(null)
    val availableUpdate: StateFlow<AppReleaseInfo?> = _availableUpdate.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            runCatching { repo.loadDiscoverSections() }
                .onSuccess { _sections.value = it }
                .onFailure { _error.value = it.message ?: "Unable to load catalog." }
            _continueWatching.value = sync.fetchContinueWatching()
            _availableUpdate.value = updater.checkForUpdate()
            _loading.value = false
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _searchResults.value = repo.curatedPublicDomain
                return@launch
            }
            _loading.value = true
            runCatching { repo.searchArchive(query, 24) }
                .onSuccess { _searchResults.value = it }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun openAndPlay(item: MovieItem) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            runCatching { repo.resolveMovieDetails(item) }
                .onSuccess { _activePlayer.value = it }
                .onFailure { _error.value = it.message ?: "Failed to resolve streams." }
            _loading.value = false
        }
    }

    fun closePlayer() {
        _activePlayer.value = null
    }

    fun saveProgress(item: MovieItem, positionSec: Long, durationSec: Long) {
        viewModelScope.launch {
            sync.saveContinueWatching(item, positionSec, durationSec)
        }
    }

    fun addToWatchlist(item: MovieItem) {
        viewModelScope.launch {
            sync.addToWatchlist(item)
        }
    }

    fun resumePositionFor(movieId: String): Long =
        _continueWatching.value.firstOrNull { it.movieId == movieId }?.positionSec ?: 0L
}
