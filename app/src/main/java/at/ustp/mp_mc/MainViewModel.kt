package at.ustp.mp_mc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class MainViewModel(
    val favouriteRepo: FavouriteRepo,
    val artRepo: ArtRepo
) : ViewModel() {

    private val _favourites = MutableStateFlow(listOf<Favourite>())
    val dataFavourites: StateFlow<List<Favourite>> = _favourites

    private val _randomArt = MutableStateFlow<Art?>(null)
    val dataRandomArt: StateFlow<Art?> = _randomArt

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error

    init {
        viewModelScope.launch {
            _favourites.value = favouriteRepo.getFavourites()
        }
        loadRandomArt()
    }

    fun loadRandomArt() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = false
            val art = artRepo.getRandomArt()
            if (art != null) _randomArt.value = art else _error.value = true
            _loading.value = false
        }
    }

    private suspend fun refreshFavourites() {
        _favourites.value = favouriteRepo.getFavourites()
    }

    fun addFavArt(art: Art) {
        viewModelScope.launch {
            if (_favourites.value.any { it.art.title == art.title }) return@launch
            favouriteRepo.favourArt(art)
            refreshFavourites()
        }
    }

    fun unFavArt(id: Int) {
        viewModelScope.launch {
            favouriteRepo.unFavourArt(id)
            refreshFavourites()
        }
    }

    companion object {
        class Factory(
            val favouriteRepo: FavouriteRepo,
            val artRepo: ArtRepo
        ) : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(favouriteRepo, artRepo) as T
            }
        }
    }
}