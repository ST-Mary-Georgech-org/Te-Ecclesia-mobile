package com.teEcclesia.exams.data.di

import com.teEcclesia.exams.data.dataSource.local.ExamLocalDataSource
import com.teEcclesia.exams.data.dataSource.local.db.ExamsDatabase
import com.teEcclesia.exams.data.repository.ExamRepositoryImpl
import com.teEcclesia.exams.domain.repository.ExamRepository
import org.koin.dsl.module

val examsDataModule = module {
    includes(platformExamsDataModule)
    single { get<ExamsDatabase>().examDraftDao() }
    single { ExamLocalDataSource(get(), get()) }
    single<ExamRepository> { ExamRepositoryImpl(get(), get(), get(), get()) }
}
