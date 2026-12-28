package dev.prateekthakur.paperlite.di

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.prateekthakur.paperlite.data.reminder.AlarmManagerReminderScheduler
import dev.prateekthakur.paperlite.data.repository.DocumentsRepositoryRoomImpl
import dev.prateekthakur.paperlite.data.repository.FileRepositoryImpl
import dev.prateekthakur.paperlite.data.repository.ReminderRepositoryRoomImpl
import dev.prateekthakur.paperlite.data.room.dao.ContentBlockDao
import dev.prateekthakur.paperlite.data.room.dao.DocumentDao
import dev.prateekthakur.paperlite.data.room.dao.ReminderDao
import dev.prateekthakur.paperlite.data.room.database.DocumentDatabase
import dev.prateekthakur.paperlite.domain.reminder.ReminderScheduler
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import dev.prateekthakur.paperlite.domain.repository.FileRepository
import dev.prateekthakur.paperlite.domain.repository.ReminderRepository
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