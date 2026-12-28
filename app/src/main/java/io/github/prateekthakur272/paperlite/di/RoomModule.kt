package io.github.prateekthakur272.paperlite.di

import android.app.Application
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.paperlite.data.room.dao.ContentBlockDao
import io.github.prateekthakur272.paperlite.data.room.dao.DocumentDao
import io.github.prateekthakur272.paperlite.data.room.dao.ReminderDao
import io.github.prateekthakur272.paperlite.data.room.database.DocumentDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RoomModule {

    @Provides
    @Singleton
    fun provideDocumentDatabase(context: Application): DocumentDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            DocumentDatabase::class.java,
            "document_database"
        )
            .addMigrations(
                DocumentDatabase.MIGRATION_2_3,
                DocumentDatabase.MIGRATION_3_4,
                DocumentDatabase.MIGRATION_4_5,
                DocumentDatabase.MIGRATION_5_6
            )
            .fallbackToDestructiveMigration(false)
            .build()
    }

    @Provides
    @Singleton
    fun provideDocumentDao(database: DocumentDatabase): DocumentDao = database.documentDao()

    @Provides
    @Singleton
    fun provideContentBlockDao(database: DocumentDatabase): ContentBlockDao = database.contentBlockDao()

    @Provides
    @Singleton
    fun provideReminderDao(database: DocumentDatabase): ReminderDao = database.reminderDao()
}