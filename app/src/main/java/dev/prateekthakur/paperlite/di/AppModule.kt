package dev.prateekthakur.paperlite.di

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.prateekthakur.paperlite.data.repository.DocumentsRepositoryRoomImpl
import dev.prateekthakur.paperlite.data.repository.FileRepositoryImpl
import dev.prateekthakur.paperlite.data.room.dao.ContentBlockDao
import dev.prateekthakur.paperlite.data.room.dao.DocumentDao
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import dev.prateekthakur.paperlite.domain.repository.FileRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDocumentRepository(documentDao: DocumentDao, contentBlockDao: ContentBlockDao): DocumentRepository {
        return DocumentsRepositoryRoomImpl(documentDao, contentBlockDao)
    }


    @Provides
    @Singleton
    fun provideFileRepository(context: Application) : FileRepository {
        return FileRepositoryImpl(context)
    }
}