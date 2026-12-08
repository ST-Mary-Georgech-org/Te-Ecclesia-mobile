package com.teEcclesia.exams.data.dataSource.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ExamDraftEntity::class],
    version = 1
)
@TypeConverters(ExamTypeConverters::class)
@ConstructedBy(ExamsDatabaseConstructor::class)
abstract class ExamsDatabase : RoomDatabase() {
    abstract fun examDraftDao(): ExamDraftDao

    companion object {
        const val DATABASE_NAME = "te_ecclesia_exams.db"
    }
}
