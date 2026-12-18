package com.example.data.local

import com.example.data.local.EntityMappers.optionsToJson
import com.example.data.local.EntityMappers.toDomain
import com.example.data.local.EntityMappers.toEntity
import com.example.model.DifficultyLevel
import com.example.model.ExamDocument
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.LessonPrepModel
import com.example.model.QuestionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MathRepository(
    private val bankDao: BankQuestionDao,
    private val docDao: SavedDocumentDao,
    private val prepDao: LessonPrepDao
) {
    val allBankQuestions: Flow<List<BankQuestionEntity>> = bankDao.observeAll()

    val allDocuments: Flow<List<ExamDocument>> = docDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val allLessonPreps: Flow<List<LessonPrepModel>> = prepDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (bankDao.count() == 0) {
            bankDao.insertAll(SeedData.initialQuestions())
        }
        if (docDao.count() == 0) {
            docDao.upsert(SeedData.initialExamDocument())
            docDao.upsert(SeedData.initialWorksheetDocument())
        }
        if (prepDao.count() == 0) {
            SeedData.initialLessonPreps().forEach { prepDao.upsert(it) }
        }
    }

    suspend fun addBankQuestion(
        grade: GradeLevel,
        unitTopic: String,
        questionText: String,
        type: QuestionType,
        difficulty: DifficultyLevel,
        marks: Int,
        options: List<String>,
        modelAnswer: String
    ): Long {
        return bankDao.insert(
            BankQuestionEntity(
                gradeNumber = grade.gradeNumber,
                unitTopic = unitTopic,
                questionText = questionText,
                questionType = type.name,
                difficulty = difficulty.name,
                marks = marks,
                optionsJson = optionsToJson(options),
                modelAnswer = modelAnswer
            )
        )
    }

    suspend fun addExamItemToBank(item: ExamQuestionItem, grade: GradeLevel): Long {
        return addBankQuestion(
            grade = grade,
            unitTopic = item.unitTopic.ifBlank { "منهج الصف ${grade.gradeNumber}" },
            questionText = item.questionText,
            type = item.type,
            difficulty = item.difficulty,
            marks = item.marks,
            options = item.options,
            modelAnswer = item.modelAnswer
        )
    }

    suspend fun toggleFavorite(id: Long, favorite: Boolean) {
        bankDao.setFavorite(id, favorite)
    }

    suspend fun deleteBankQuestion(id: Long) {
        bankDao.deleteById(id)
    }

    suspend fun saveDocument(doc: ExamDocument): Long {
        return docDao.upsert(doc.toEntity())
    }

    suspend fun deleteDocument(id: Long) {
        docDao.deleteById(id)
    }

    suspend fun saveLessonPrep(prep: LessonPrepModel): Long {
        return prepDao.upsert(prep.toEntity())
    }

    suspend fun deleteLessonPrep(id: Long) {
        prepDao.deleteById(id)
    }
}
