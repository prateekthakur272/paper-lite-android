package dev.prateekthakur.paperlite.data.room.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.prateekthakur.paperlite.data.room.dao.ContentBlockDao
import dev.prateekthakur.paperlite.data.room.dao.DocumentDao
import dev.prateekthakur.paperlite.data.room.dao.PageDao
import dev.prateekthakur.paperlite.data.room.entity.ContentBlockEntity
import dev.prateekthakur.paperlite.data.room.entity.DocumentEntity
import dev.prateekthakur.paperlite.data.room.entity.PageEntity

@Database(
    entities = [DocumentEntity::class, PageEntity::class, ContentBlockEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun documentDao(): DocumentDao

    abstract fun pageDao(): PageDao

    abstract fun contentBlockDao(): ContentBlockDao
}