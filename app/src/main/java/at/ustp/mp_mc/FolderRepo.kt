package at.ustp.mp_mc

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FolderRepo(private val dao: FolderDao) {

    // READ: converts the database rows into the ArtFolder objects the UI uses
    val folders: Flow<List<ArtFolder>> =
        dao.observeFolders().map { list ->
            list.map { f ->
                ArtFolder(
                    name = f.folder.name,
                    items = f.items.sortedBy { it.id }.map { it.toArt() }
                )
            }
        }

    // CREATE
    suspend fun createFolder(name: String) {
        if (dao.idByName(name) == null) dao.insertFolder(FolderEntity(name = name))
    }

    suspend fun addToFolder(folderName: String, art: Art) {
        val id = dao.idByName(folderName) ?: return
        if (dao.countItem(id, art.title) > 0) return       // no duplicates in one folder
        dao.insertItem(art.toEntity(id))
    }

    // create the folder and put the artwork in it in ONE coroutine
    suspend fun createFolderWith(name: String, art: Art) {
        createFolder(name)
        addToFolder(name, art)
    }

    // UPDATE
    suspend fun renameFolder(oldName: String, newName: String) {
        val id = dao.idByName(oldName) ?: return
        val taken = dao.idByName(newName)
        if (taken != null && taken != id) return           // another folder already has this name
        dao.rename(id, newName)
    }

    // DELETE
    suspend fun deleteFolder(name: String) {
        dao.idByName(name)?.let { dao.deleteFolder(it) }
    }

    suspend fun removeFromFolder(folderName: String, art: Art) {
        val id = dao.idByName(folderName) ?: return
        dao.removeItem(id, art.title)
    }
}

// ---- conversion Art <-> database row

private fun Art.toEntity(folderId: Int) = FolderItemEntity(
    folderId = folderId,
    artId = id,
    title = title,
    artist = artist,
    imageUrl = imageUrl,
    epochs = date.joinToString(",") { it.name }
)

private fun FolderItemEntity.toArt() = Art(
    id = artId,
    title = title,
    date = epochs.split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { runCatching { ArtEpochs.valueOf(it) }.getOrNull() },
    artist = artist,
    imageUrl = imageUrl
)
