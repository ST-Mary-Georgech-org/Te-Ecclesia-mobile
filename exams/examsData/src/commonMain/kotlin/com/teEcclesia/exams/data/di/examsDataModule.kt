package com.teEcclesia.exams.data.di

import com.teEcclesia.exams.data.repository.ExamRepositoryImpl
import com.teEcclesia.exams.domain.repository.ExamRepository
import org.koin.dsl.module

val examsDataModule = module {
    single<ExamRepository> { ExamRepositoryImpl(get(), get()) }
}

