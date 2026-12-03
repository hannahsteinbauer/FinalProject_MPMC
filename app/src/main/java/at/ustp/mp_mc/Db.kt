package at.ustp.mp_mc

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import at.ustp.mp_mc.db.FavoriteDao
import at.ustp.mp_mc.db.FavoriteEntity



@Database(
    entities = [FavoriteEntity::class], version = 4
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao
}

fun newAppDatabase(context: Context): AppDatabase {
    return Room.databaseBuilder<AppDatabase>(
        context.applicationContext, name = "app-db"
    ).setDriver(AndroidSQLiteDriver()).fallbackToDestructiveMigration().build()
}
