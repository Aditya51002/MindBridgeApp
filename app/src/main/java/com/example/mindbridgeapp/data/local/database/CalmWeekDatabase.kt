package com.example.mindbridgeapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mindbridgeapp.data.local.dao.AssessmentDao
import com.example.mindbridgeapp.data.local.dao.ChatDao
import com.example.mindbridgeapp.data.local.dao.JournalDao
import com.example.mindbridgeapp.data.local.dao.MoodDao
import com.example.mindbridgeapp.data.local.dao.PendingSyncDao
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.data.local.dao.RecommendationDao
import com.example.mindbridgeapp.data.local.dao.StudyPlanDao
import com.example.mindbridgeapp.data.local.entity.AssessmentAnswerEntity
import com.example.mindbridgeapp.data.local.entity.AssessmentEntity
import com.example.mindbridgeapp.data.local.entity.ChatMessageEntity
import com.example.mindbridgeapp.data.local.entity.ConversationEntity
import com.example.mindbridgeapp.data.local.entity.JournalEntryEntity
import com.example.mindbridgeapp.data.local.entity.MoodEntity
import com.example.mindbridgeapp.data.local.entity.PendingSyncEntity
import com.example.mindbridgeapp.data.local.entity.StudySessionEntity
import com.example.mindbridgeapp.data.local.entity.StudyPlanEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import com.example.mindbridgeapp.data.local.entity.SubjectEntity
import com.example.mindbridgeapp.data.local.entity.WellnessRecommendationEntity

@Database(
    entities = [
        MoodEntity::class,
        AssessmentEntity::class,
        AssessmentAnswerEntity::class,
        SubjectEntity::class,
        StudyTaskEntity::class,
        StudySessionEntity::class,
        ConversationEntity::class,
        ChatMessageEntity::class,
        WellnessRecommendationEntity::class,
        StudyPlanEntity::class,
        JournalEntryEntity::class,
        PendingSyncEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class CalmWeekDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun plannerDao(): PlannerDao
    abstract fun chatDao(): ChatDao
    abstract fun recommendationDao(): RecommendationDao
    abstract fun studyPlanDao(): StudyPlanDao
    abstract fun journalDao(): JournalDao
    abstract fun pendingSyncDao(): PendingSyncDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assessment_records` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `totalScore` INTEGER NOT NULL,
                        `resultCategory` TEXT NOT NULL,
                        `assessmentVersion` TEXT NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_assessment_records_userId_completedAt`
                    ON `assessment_records` (`userId`, `completedAt`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assessment_answers` (
                        `id` TEXT NOT NULL,
                        `assessmentId` TEXT NOT NULL,
                        `questionId` TEXT NOT NULL,
                        `selectedScore` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`assessmentId`) REFERENCES `assessment_records`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_assessment_answers_assessmentId`
                    ON `assessment_answers` (`assessmentId`)
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `subjects` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT,
                        `colorKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subjects_userId` ON `subjects` (`userId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_tasks` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `subjectId` TEXT,
                        `title` TEXT NOT NULL,
                        `description` TEXT,
                        `scheduledDate` TEXT NOT NULL,
                        `startTime` TEXT,
                        `estimatedDurationMinutes` INTEGER NOT NULL,
                        `priority` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `completedAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_tasks_userId` ON `study_tasks` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_tasks_scheduledDate` ON `study_tasks` (`scheduledDate`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_tasks_subjectId` ON `study_tasks` (`subjectId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_sessions` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `taskId` TEXT,
                        `subjectId` TEXT,
                        `title` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `plannedDurationMinutes` INTEGER NOT NULL,
                        `accumulatedPausedDurationMillis` INTEGER NOT NULL,
                        `lastPausedAt` INTEGER,
                        `endedAt` INTEGER,
                        `actualFocusDurationMillis` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `sessionType` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_userId` ON `study_sessions` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_taskId` ON `study_sessions` (`taskId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_startedAt` ON `study_sessions` (`startedAt`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_conversations` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_conversations_userId` ON `chat_conversations` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_conversations_updatedAt` ON `chat_conversations` (`updatedAt`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_messages` (
                        `id` TEXT NOT NULL,
                        `conversationId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `isError` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`conversationId`) REFERENCES `chat_conversations`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_conversationId` ON `chat_messages` (`conversationId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_createdAt` ON `chat_messages` (`createdAt`)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_plans` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT,
                        `status` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `generationId` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `acceptedAt` INTEGER,
                        `timezone` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_plans_userId` ON `study_plans` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_plans_status` ON `study_plans` (`status`)")
                db.execSQL("ALTER TABLE `study_tasks` ADD COLUMN `studyPlanId` TEXT")
                db.execSQL("ALTER TABLE `study_tasks` ADD COLUMN `source` TEXT NOT NULL DEFAULT 'MANUAL'")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wellness_recommendations` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `ruleId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `reason` TEXT,
                        `suggestedAction` TEXT,
                        `category` TEXT NOT NULL,
                        `priority` TEXT NOT NULL,
                        `relatedPeriodStart` INTEGER NOT NULL,
                        `relatedPeriodEnd` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `completedAt` INTEGER,
                        `dismissedAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wellness_recommendations_userId` ON `wellness_recommendations` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wellness_recommendations_status` ON `wellness_recommendations` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wellness_recommendations_ruleId_relatedPeriodStart_relatedPeriodEnd` ON `wellness_recommendations` (`ruleId`, `relatedPeriodStart`, `relatedPeriodEnd`)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `journal_entries` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `prompt` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `mood` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `isDeleted` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_journal_entries_userId` ON `journal_entries` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_journal_entries_date` ON `journal_entries` (`date`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pending_sync_outbox` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `entityType` TEXT NOT NULL,
                        `entityId` TEXT NOT NULL,
                        `operation` TEXT NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `clientUpdatedAt` INTEGER NOT NULL,
                        `status` TEXT NOT NULL DEFAULT 'PENDING',
                        `retryCount` INTEGER NOT NULL DEFAULT 0,
                        `lastError` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_pending_sync_outbox_userId` ON `pending_sync_outbox` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_pending_sync_outbox_status` ON `pending_sync_outbox` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_pending_sync_outbox_entityType_entityId` ON `pending_sync_outbox` (`entityType`, `entityId`)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `chat_conversations` ADD COLUMN `conversationType` TEXT NOT NULL DEFAULT 'WELLNESS'"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_chat_conversations_userId_conversationType` ON `chat_conversations` (`userId`, `conversationType`)"
                )
            }
        }
    }
}
