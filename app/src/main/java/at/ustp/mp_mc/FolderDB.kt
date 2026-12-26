package at.ustp.mp_mc

import android.content.Context
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.Transaction
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

// ------------------------------------------------------------ Tables

@Entity(
    tableName = "folders",
    indices = [Index(value = ["name"], unique = true)]
)
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(
    tableName = "folder_items",
    foreignKeys = [ForeignKey(
        entity = FolderEntity::class,
        parentColumns = ["id"],
        childColumns = ["folderId"],
        onDelete = ForeignKey.CASCADE      // deleting a folder deletes its items too
    )],
    indices = [Index("folderId")]
)
data class FolderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val folderId: Int,
    val artId: Int,
    val title: String,
    val artist: String,
    val imageUrl: String?,
    val epochs: String                     // e.g. "BAROQUE,MODERN"
)

data class FolderWithItems(
    @Embedded val folder: FolderEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["folderId"])
    val items: List<FolderItemEntity>
)

// ------------------------------------------------------------ DAO

@Dao
interface FolderDao {
    // READ (Room re-emits automatically after every change)
    @Transaction
    @Query("SELECT * FROM folders ORDER BY name COLLATE NOCASE")
    fun observeFolders(): Flow<List<FolderWithItems>>

    @Query("SELECT id FROM folders WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun idByName(name: String): Int?

    // CREATE
    @Insert
    suspend fun insertFolder(folder: FolderEntity): Long

    @Insert
    suspend fun insertItem(item: FolderItemEntity)

    // UPDATE
    @Query("UPDATE folders SET name = :newName WHERE id = :id")
    suspend fun rename(id: Int, newName: String)

    // DELETE
    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteFolder(id: Int)

    @Query("DELETE FROM folder_items WHERE folderId = :folderId AND title = :title")
    suspend fun removeItem(folderId: Int, title: String)

    @Query("SELECT COUNT(*) FROM folder_items WHERE folderId = :folderId AND title = :title")
    suspend fun countItem(folderId: Int, title: String): Int
}

// ------------------------------------------------------------ Database

@Database(
    entities = [FolderEntity::class, FolderItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FolderDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
}

/** One single database instance for the whole app (survives Activity recreation). */
object FolderDbProvider {
    @Volatile
    private var instance: FolderDatabase? = null

    fun get(context: Context): FolderDatabase =
        instance ?: synchronized(this) {
            instance ?: build(context.applicationContext).also { instance = it }
        }

    private fun build(appContext: Context): FolderDatabase {
        // same style as newAppDatabase() in Db.kt: same driver, no extra dependency
        return Room.databaseBuilder<FolderDatabase>(
            appContext, name = "artelier_folders.db"
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}
