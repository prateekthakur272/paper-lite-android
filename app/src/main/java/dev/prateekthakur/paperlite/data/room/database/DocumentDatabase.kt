package dev.prateekthakur.paperlite.data.room.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.prateekthakur.paperlite.data.room.dao.ContentBlockDao
import dev.prateekthakur.paperlite.data.room.dao.DocumentDao
import dev.prateekthakur.paperlite.data.room.entity.ContentBlockEntity
import dev.prateekthakur.paperlite.data.room.entity.DocumentEntity

@Database(
    entities = [DocumentEntity::class, ContentBlockEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DocumentDatabase : RoomDatabase() {

    abstract fun documentDao(): DocumentDao

    abstract fun contentBlockDao(): ContentBlockDao
}