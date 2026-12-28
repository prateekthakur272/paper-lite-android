package io.github.prateekthakur272.paperlite.data.room.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.prateekthakur272.paperlite.data.room.dao.ContentBlockDao
import io.github.prateekthakur272.paperlite.data.room.dao.DocumentDao
import io.github.prateekthakur272.paperlite.data.room.dao.ReminderDao
import io.github.prateekthakur272.paperlite.data.room.entity.ContentBlockEntity
import io.github.prateekthakur272.paperlite.data.room.entity.DocumentEntity
import io.github.prateekthakur272.paperlite.data.room.entity.ReminderEntity

@Database(
    entities = [DocumentEntity::class, ContentBlockEntity::class, ReminderEntity::class],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DocumentDatabase : RoomDatabase() {

    abstract fun documentDao(): DocumentDao

    abstract fun contentBlockDao(): ContentBlockDao

    abstract fun reminderDao(): ReminderDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE documents ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE documents ADD COLUMN colorKey TEXT")
                db.execSQL("ALTER TABLE content_blocks ADD COLUMN orderIndex INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_content_blocks_document_id ON content_blocks(document_id)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE documents ADD COLUMN reminderAt INTEGER")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE documents ADD COLUMN reminderTitle TEXT")
                db.execSQL("ALTER TABLE documents ADD COLUMN reminderDescription TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reminders (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        description TEXT,
                        triggerAt INTEGER NOT NULL,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        document_id TEXT,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(document_id) REFERENCES documents(id) ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_reminders_document_id ON reminders(document_id)"
                )
            }
        }
    }
}