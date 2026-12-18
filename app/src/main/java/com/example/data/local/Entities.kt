package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.DifficultyLevel
import com.example.model.DocKind
import com.example.model.ExamDocument
import com.example.model.ExamHeaderConfig
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.LessonPrepModel
import com.example.model.LogoMode
import com.example.model.MarginPreset
import com.example.model.PageBorderStyle
import com.example.model.QuestionType
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "bank_questions")
data class BankQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gradeNumber: Int,
    val unitTopic: String,
    val questionText: String,
    val questionType: String,
    val difficulty: String,
    val marks: Int,
    val optionsJson: String,
    val modelAnswer: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_documents")
data class SavedDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val docKind: String,
    val title: String,
    val gradeNumber: Int,
    val headerJson: String,
    val instructions: String,
    val questionsJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_preps")
data class LessonPrepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val gradeNumber: Int,
    val unitName: String,
    val lessonDate: String,
    val periodNumber: String,
    val periodType: String,
    val objectives: String,
    val teachingAids: String,
    val warmUp: String,
    val presentation: String,
    val evaluation: String,
    val homework: String,
    val teacherNotes: String,
    val updatedAt: Long = System.currentTimeMillis()
)

object EntityMappers {
    fun optionsToJson(options: List<String>): String {
        val arr = JSONArray()
        options.forEach { arr.put(it) }
        return arr.toString()
    }

    fun jsonToOptions(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { idx -> arr.optString(idx, "") }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun headerToJson(h: ExamHeaderConfig): String {
        return JSONObject().apply {
            put("countryLine", h.countryLine)
            put("ministryLine", h.ministryLine)
            put("governorate", h.governorate)
            put("directorate", h.directorate)
            put("schoolName", h.schoolName)
            put("documentTitle", h.documentTitle)
            put("subjectName", h.subjectName)
            put("gradeNumber", h.gradeLevel.gradeNumber)
            put("examTime", h.examTime)
            put("examDate", h.examDate)
            put("academicYear", h.academicYear)
            put("teacherName", h.teacherName)
            put("totalMarks", h.totalMarks)
            put("showStudentInfoStrip", h.showStudentInfoStrip)
            put("showPageNumbers", h.showPageNumbers)
            put("useEasternDigits", h.useEasternDigits)
            put("borderStyle", h.borderStyle.name)
            put("marginPreset", h.marginPreset.name)
            put("logoMode", h.logoMode.name)
            put("customLogoUri", h.customLogoUri ?: "")
        }.toString()
    }

    fun jsonToHeader(json: String): ExamHeaderConfig {
        return try {
            val obj = JSONObject(json)
            ExamHeaderConfig(
                countryLine = obj.optString("countryLine", "الجمهورية اليمنية"),
                ministryLine = obj.optString("ministryLine", "وزارة التربية والتعليم"),
                governorate = obj.optString("governorate", "مكتب التربية بأمانة العاصمة"),
                directorate = obj.optString("directorate", "مديرية السبعين"),
                schoolName = obj.optString("schoolName", "مدرسة الشهيد الزبيري النموذجية"),
                documentTitle = obj.optString("documentTitle", "اختبار نهاية الفصل الدراسي الأول"),
                subjectName = obj.optString("subjectName", "الرياضيات"),
                gradeLevel = GradeLevel.fromNumber(obj.optInt("gradeNumber", 9)),
                examTime = obj.optString("examTime", "ساعتان"),
                examDate = obj.optString("examDate", "١٤٤٧/٠٦/١٨ هـ"),
                academicYear = obj.optString("academicYear", "١٤٤٧ هـ / ٢٠٢٥ - ٢٠٢٦ م"),
                teacherName = obj.optString("teacherName", "أ. محمد عبد الله الصنعاني"),
                totalMarks = obj.optInt("totalMarks", 20),
                showStudentInfoStrip = obj.optBoolean("showStudentInfoStrip", true),
                showPageNumbers = obj.optBoolean("showPageNumbers", true),
                useEasternDigits = obj.optBoolean("useEasternDigits", true),
                borderStyle = runCatching { PageBorderStyle.valueOf(obj.optString("borderStyle")) }
                    .getOrDefault(PageBorderStyle.OFFICIAL_DOUBLE),
                marginPreset = runCatching { MarginPreset.valueOf(obj.optString("marginPreset")) }
                    .getOrDefault(MarginPreset.STANDARD),
                logoMode = runCatching { LogoMode.valueOf(obj.optString("logoMode")) }
                    .getOrDefault(LogoMode.BUILT_IN_EMBLEM),
                customLogoUri = obj.optString("customLogoUri", "").ifBlank { null }
            )
        } catch (_: Exception) {
            ExamHeaderConfig()
        }
    }

    fun questionsToJson(list: List<ExamQuestionItem>): String {
        val arr = JSONArray()
        list.forEach { q ->
            arr.put(JSONObject().apply {
                put("id", q.id)
                put("questionText", q.questionText)
                put("type", q.type.name)
                put("marks", q.marks)
                put("options", JSONArray(q.options))
                put("modelAnswer", q.modelAnswer)
                put("unitTopic", q.unitTopic)
                put("difficulty", q.difficulty.name)
                put("workspaceLines", q.workspaceLines)
            })
        }
        return arr.toString()
    }

    fun jsonToQuestions(json: String): List<ExamQuestionItem> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val optsArr = o.optJSONArray("options") ?: JSONArray()
                val opts = List(optsArr.length()) { j -> optsArr.optString(j, "") }
                ExamQuestionItem(
                    id = o.optString("id", "q_${i}_${System.nanoTime()}"),
                    questionText = o.optString("questionText", ""),
                    type = runCatching { QuestionType.valueOf(o.optString("type")) }
                        .getOrDefault(QuestionType.ESSAY_PROBLEM),
                    marks = o.optInt("marks", 2),
                    options = opts,
                    modelAnswer = o.optString("modelAnswer", ""),
                    unitTopic = o.optString("unitTopic", ""),
                    difficulty = runCatching { DifficultyLevel.valueOf(o.optString("difficulty")) }
                        .getOrDefault(DifficultyLevel.MEDIUM),
                    workspaceLines = o.optInt("workspaceLines", 3)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun SavedDocumentEntity.toDomain(): ExamDocument {
        return ExamDocument(
            id = id,
            docKind = runCatching { DocKind.valueOf(docKind) }.getOrDefault(DocKind.EXAM),
            header = jsonToHeader(headerJson),
            instructions = instructions,
            questions = jsonToQuestions(questionsJson),
            updatedAt = updatedAt
        )
    }

    fun ExamDocument.toEntity(): SavedDocumentEntity {
        return SavedDocumentEntity(
            id = id,
            docKind = docKind.name,
            title = header.documentTitle.ifBlank { docKind.label },
            gradeNumber = header.gradeLevel.gradeNumber,
            headerJson = headerToJson(header),
            instructions = instructions,
            questionsJson = questionsToJson(questions),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun BankQuestionEntity.toExamItem(): ExamQuestionItem {
        return ExamQuestionItem(
            id = "bank_${id}_${System.nanoTime()}",
            questionText = questionText,
            type = runCatching { QuestionType.valueOf(questionType) }
                .getOrDefault(QuestionType.ESSAY_PROBLEM),
            marks = marks,
            options = jsonToOptions(optionsJson),
            modelAnswer = modelAnswer,
            unitTopic = unitTopic,
            difficulty = runCatching { DifficultyLevel.valueOf(difficulty) }
                .getOrDefault(DifficultyLevel.MEDIUM),
            workspaceLines = if (questionType == QuestionType.ESSAY_PROBLEM.name) 3 else 1
        )
    }

    fun LessonPrepEntity.toDomain(): LessonPrepModel {
        return LessonPrepModel(
            id = id,
            title = title,
            gradeLevel = GradeLevel.fromNumber(gradeNumber),
            unitName = unitName,
            lessonDate = lessonDate,
            periodNumber = periodNumber,
            periodType = periodType,
            objectives = objectives,
            teachingAids = teachingAids,
            warmUp = warmUp,
            presentation = presentation,
            evaluation = evaluation,
            homework = homework,
            teacherNotes = teacherNotes,
            updatedAt = updatedAt
        )
    }

    fun LessonPrepModel.toEntity(): LessonPrepEntity {
        return LessonPrepEntity(
            id = id,
            title = title,
            gradeNumber = gradeLevel.gradeNumber,
            unitName = unitName,
            lessonDate = lessonDate,
            periodNumber = periodNumber,
            periodType = periodType,
            objectives = objectives,
            teachingAids = teachingAids,
            warmUp = warmUp,
            presentation = presentation,
            evaluation = evaluation,
            homework = homework,
            teacherNotes = teacherNotes,
            updatedAt = System.currentTimeMillis()
        )
    }
}
