package com.teEcclesia.exams.data.dataSource.local.db

import androidx.room.RoomDatabaseConstructor

@Suppress("KotlinNoActualForExpect")
expect object ExamsDatabaseConstructor : RoomDatabaseConstructor<ExamsDatabase> {
    override fun initialize(): ExamsDatabase
}
