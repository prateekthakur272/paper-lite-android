package dev.prateekthakur.paperlite.di

import android.app.Application
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.prateekthakur.paperlite.data.room.dao.ContentBlockDao
import dev.prateekthakur.paperlite.data.room.dao.DocumentDao
import dev.prateekthakur.paperlite.data.room.database.DocumentDatabase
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
        ).fallbackToDestructiveMigration(false).build()
    }

    @Provides
    @Singleton
    fun provideDocumentDao(database: DocumentDatabase): DocumentDao = database.documentDao()

    @Provides
    @Singleton
    fun provideContentBlockDao(database: DocumentDatabase): ContentBlockDao = database.contentBlockDao()
}