package at.ustp.mp_mc

import at.ustp.mp_mc.db.FavoriteDao
import at.ustp.mp_mc.db.FavoriteEntity

class FavouriteRepo(val dao: FavoriteDao) {
    private fun toEntity(favourite: Favourite): FavoriteEntity {
        return FavoriteEntity(
            id = favourite.id,
            name = favourite.art.title,
            tags = favourite.art.date.joinToString(",") { it.name },
            artist = favourite.art.artist,
            imageUrl = favourite.art.imageUrl
        )
    }

    private fun fromEntity(entity: FavoriteEntity): Favourite {
        return Favourite(
            id = entity.id,
            art = Art(
                title = entity.name,
                date = entity.tags.split(",")
                    .filter { it.isNotBlank() }
                    .mapNotNull { runCatching { ArtEpochs.valueOf(it.trim()) }.getOrNull() },
                artist = entity.artist,
                imageUrl = entity.imageUrl
            )
        )
    }


    suspend fun getFavourites() : List<Favourite> {
        return dao.getAll().map {fromEntity(it)}
    }

    suspend fun unFavourArt(id : Int) {
        dao.deleteById(id)
    }

    suspend fun favourArt(art: Art) {
        dao.insertAll(listOf(toEntity(Favourite(0, art))))
    }
}