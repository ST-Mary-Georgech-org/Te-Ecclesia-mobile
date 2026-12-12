package com.teEcclesia.exams.data.dataSource.local.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val EXAMS_MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE exam_drafts ADD COLUMN resourceLinkOpenedAt TEXT")
        connection.execSQL("ALTER TABLE exam_drafts ADD COLUMN resourceLinkCopiedAt TEXT")
    }
}
