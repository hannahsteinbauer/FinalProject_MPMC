package at.ustp.mp_mc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// A folder with its artworks, in the shape the UI needs
data class ArtFolder(val name: String, val items: List<Art> = emptyList())

class MainViewModel(
    val artRepo: ArtRepo,
    val folderRepo: FolderRepo
) : ViewModel() {

    private val _randomArt = MutableStateFlow<Art?>(null)
    val dataRandomArt: StateFlow<Art?> = _randomArt

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error

    // READ: comes straight from the database and updates itself
    val folders: StateFlow<List<ArtFolder>> = folderRepo.folders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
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

    // CREATE
    fun createFolder(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { folderRepo.createFolder(clean) }
    }

    fun createFolderWith(name: String, art: Art) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { folderRepo.createFolderWith(clean, art) }
    }

    fun addToFolder(folderName: String, art: Art) {
        viewModelScope.launch { folderRepo.addToFolder(folderName.trim(), art) }
    }

    // UPDATE
    fun renameFolder(oldName: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { folderRepo.renameFolder(oldName, clean) }
    }

    // DELETE
    fun deleteFolder(name: String) {
        viewModelScope.launch { folderRepo.deleteFolder(name) }
    }

    fun removeFromFolder(folderName: String, art: Art) {
        viewModelScope.launch { folderRepo.removeFromFolder(folderName, art) }
    }

    companion object {
        class Factory(
            val artRepo: ArtRepo,
            val folderRepo: FolderRepo
        ) : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(artRepo, folderRepo) as T
            }
        }
    }
}
