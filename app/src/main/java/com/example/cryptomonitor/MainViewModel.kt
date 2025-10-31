package com.example.cryptomonitor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptomonitor.model.Coin
import com.example.cryptomonitor.network.RetrofitClient
import com.example.cryptomonitor.data.FavoritesDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map

data class UiState(val isLoading: Boolean = false, val coins: List<Coin> = emptyList(), val query: String = "", val showFavoritesOnly: Boolean = false)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(UiState(isLoading = true))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _selected = MutableStateFlow<Coin?>(null)
    val selectedCoin: StateFlow<Coin?> = _selected.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    init {
        // load favorites from DataStore
        viewModelScope.launch {
            FavoritesDataStore.getFavoritesFlow(getApplication()).collect { favs ->
                _favorites.value = favs
            }
        }
        refresh()
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val markets = RetrofitClient.api.getMarkets()
                _uiState.value = UiState(isLoading = false, coins = markets)
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = UiState(isLoading = false, coins = emptyList())
            }
        }
    }

    fun selectCoin(coin: Coin) {
        _selected.value = if (_selected.value?.id == coin.id) null else coin
    }

    fun toggleFavorite(coin: Coin) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(coin.id)) current.remove(coin.id) else current.add(coin.id)
        _favorites.value = current
        viewModelScope.launch {
            FavoritesDataStore.saveFavorites(getApplication(), current)
        }
    }

    fun setQuery(q: String) {
        _uiState.value = _uiState.value.copy(query = q)
    }

    fun setShowFavoritesOnly(show: Boolean) {
        _uiState.value = _uiState.value.copy(showFavoritesOnly = show)
    }

    // Expose filtered list (derived)
    val filteredCoins = combine(_uiState, _favorites) { ui, favs ->
        var list = ui.coins
        if (ui.query.isNotBlank()) {
            val q = ui.query.lowercase()
            list = list.filter { it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q) }
        }
        if (ui.showFavoritesOnly) {
            list = list.filter { favs.contains(it.id) }
        }
        list.map { coin -> coin.copy(isFavorite = favs.contains(coin.id)) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
}
