package at.ustp.mp_mc.db

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query


@Entity(tableName = "favorite")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val name: String,
    val tags: String,
    val artist: String,
    val imageUrl: String?
)

@Dao
interface FavoriteDao {
    @Insert
    suspend fun insertAll(favorites: List<FavoriteEntity>)

    @Query("Delete From favorite Where id = :id")
    suspend fun deleteById(id: Int)

    @Query("Select * From favorite")
    suspend fun getAll() : List<FavoriteEntity>
}

