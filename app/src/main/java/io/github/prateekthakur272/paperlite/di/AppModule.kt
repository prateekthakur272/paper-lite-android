package io.github.prateekthakur272.paperlite.di

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.paperlite.data.reminder.AlarmManagerReminderScheduler
import io.github.prateekthakur272.paperlite.data.repository.DocumentsRepositoryRoomImpl
import io.github.prateekthakur272.paperlite.data.repository.FileRepositoryImpl
import io.github.prateekthakur272.paperlite.data.repository.ReminderRepositoryRoomImpl
import io.github.prateekthakur272.paperlite.data.room.dao.ContentBlockDao
import io.github.prateekthakur272.paperlite.data.room.dao.DocumentDao
import io.github.prateekthakur272.paperlite.data.room.dao.ReminderDao
import io.github.prateekthakur272.paperlite.data.room.database.DocumentDatabase
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import io.github.prateekthakur272.paperlite.domain.repository.DocumentRepository
import io.github.prateekthakur272.paperlite.domain.repository.FileRepository
import io.github.prateekthakur272.paperlite.domain.repository.ReminderRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDocumentRepository(
        database: DocumentDatabase,
        documentDao: DocumentDao,
        contentBlockDao: ContentBlockDao
    ): DocumentRepository {
        return DocumentsRepositoryRoomImpl(database, documentDao, contentBlockDao)
    }

    @Provides
    @Singleton
    fun provideFileRepository(context: Application): FileRepository {
        return FileRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideReminderScheduler(context: Application): ReminderScheduler {
        return AlarmManagerReminderScheduler(context)
    }

    @Provides
    @Singleton
    fun provideReminderRepository(reminderDao: ReminderDao): ReminderRepository {
        return ReminderRepositoryRoomImpl(reminderDao)
    }
}