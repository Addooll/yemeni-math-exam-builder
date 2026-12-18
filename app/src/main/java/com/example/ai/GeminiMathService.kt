package com.example.ai

import android.util.Log
import com.example.math.MathFormatter
import com.example.model.DifficultyLevel
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.LessonPrepModel
import com.example.model.QuestionType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiMathService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiMathService {

    private val questionsSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionText" to Schema.string(description = "Arabic math question text using {num/den} for fractions and √(...) for square roots"),
                        "questionType" to Schema.enumeration(
                            values = listOf("MULTIPLE_CHOICE", "TRUE_FALSE", "FILL_BLANK", "ESSAY_PROBLEM"),
                            description = "Type of math question"
                        ),
                        "marks" to Schema.integer(description = "Suggested marks between 1 and 6"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Four Arabic options for MULTIPLE_CHOICE, [صح, خطأ] for TRUE_FALSE, or empty for others"
                        ),
                        "modelAnswer" to Schema.string(description = "Step-by-step Arabic model answer"),
                        "unitTopic" to Schema.string(description = "Yemeni curriculum unit or topic name")
                    )
                ),
                description = "List of generated Yemeni curriculum math questions"
            )
        )
    )

    private val lessonPrepSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Lesson title in Arabic"),
            "unitName" to Schema.string(description = "Unit name from the Yemeni mathematics curriculum"),
            "objectives" to Schema.string(description = "Numbered behavioral objectives (cognitive, skill, affective)"),
            "teachingAids" to Schema.string(description = "Classroom teaching aids"),
            "warmUp" to Schema.string(description = "Warm-up activity and link to prior lesson"),
            "presentation" to Schema.string(description = "Step-by-step mathematical explanation and classroom activities"),
            "evaluation" to Schema.string(description = "Formative and summative evaluation questions"),
            "homework" to Schema.string(description = "Homework exercises"),
            "teacherNotes" to Schema.string(description = "Pedagogical notes for the teacher")
        )
    )

    private val systemPrompt = content {
        text(
            "أنت خبير مناهج الرياضيات في وزارة التربية والتعليم بالجمهورية اليمنية (الصفوف من السابع حتى الثالث الثانوي). " +
                "اكتب جميع المسائل والرموز باللغة العربية الفصحى وبالمتغيرات العربية (س، ص، ع، هـ، أ، ب، جـ، جا، جتا، ظا، لو، نهـا). " +
                "استخدم الصيغة {البسط/المقام} للكسور، و √(...) للجذر التربيعي، و ∛(...) للجذر التكعيبي، و ^ للأسس أو الرموز ² ³."
        )
    }

    private fun createQuestionsConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = questionsSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createPrepConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = lessonPrepSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuestionsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createQuestionsConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackQuestionsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createQuestionsConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private val primaryPrepModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createPrepConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackPrepModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createPrepConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateMathQuestions(
        grade: GradeLevel,
        topic: String,
        count: Int,
        preferredType: QuestionType?,
        difficulty: DifficultyLevel,
        useEasternDigits: Boolean,
        isWorksheet: Boolean = false
    ): List<ExamQuestionItem> {
        val typeHint = preferredType?.let { "من نوع (${it.label})" }
            ?: "متنوعة (اختيار من متعدد، صح أم خطأ، أكمل الفراغ، ومسائل مقالية)"
        val digitHint = if (useEasternDigits) "الأرقام المشرقية (٠ ١ ٢ ٣ ٤ ٥ ٦ ٧ ٨ ٩)" else "الأرقام القياسية (0-9)"
        val modeLabel = if (isWorksheet) "ورقة عمل صفية تفاعلية متدرجة (نشاط تمهيدي، تدريب موجه، وتحدي)" else "اختبار رياضيات رسمي"

        val prompt = """
            أنشئ $count أسئلة رياضيات متوافقة مع المنهج اليمني لـ ${grade.label} (${grade.stageLabel}) في موضوع: "$topic".
            السياق: $modeLabel.
            النوع المطلوب: $typeHint.
            مستوى الصعوبة: ${difficulty.label}.
            استخدم $digitHint داخل النصوص والحلول.
            تأكد من صحة الحلول الرياضية ودقتها العلمية.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuestionsModel, fallbackQuestionsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("لم يُعد النموذج أي بيانات.")
        }

        val root = JSONObject(jsonString)
        val arr = root.getJSONArray("questions")
        return List(arr.length()) { index ->
            val item = arr.getJSONObject(index)
            val qType = runCatching { QuestionType.valueOf(item.optString("questionType")) }
                .getOrDefault(preferredType ?: QuestionType.ESSAY_PROBLEM)
            val optsArr = item.optJSONArray("options")
            val opts = if (optsArr != null) {
                List(optsArr.length()) { j ->
                    MathFormatter.formatDigits(optsArr.optString(j, ""), useEasternDigits)
                }.filter { it.isNotBlank() }
            } else emptyList()

            ExamQuestionItem(
                id = "ai_${System.nanoTime()}_$index",
                questionText = MathFormatter.formatDigits(item.optString("questionText", ""), useEasternDigits),
                type = qType,
                marks = item.optInt("marks", 2).coerceIn(1, 10),
                options = opts,
                modelAnswer = MathFormatter.formatDigits(item.optString("modelAnswer", ""), useEasternDigits),
                unitTopic = item.optString("unitTopic", topic),
                difficulty = difficulty,
                workspaceLines = if (qType == QuestionType.ESSAY_PROBLEM) 3 else 1
            )
        }
    }

    suspend fun generateLessonPrep(
        grade: GradeLevel,
        lessonTitle: String,
        unitName: String,
        periodType: String,
        useEasternDigits: Boolean
    ): LessonPrepModel {
        val digitHint = if (useEasternDigits) "الأرقام المشرقية (٠-٩)" else "الأرقام القياسية (0-9)"
        val prompt = """
            أعد خطة تحضير درس رياضيات ($periodType) متكاملة وفق المنهج اليمني لـ ${grade.label}.
            عنوان الدرس: "$lessonTitle"
            الوحدة: "${unitName.ifBlank { "المنهج الدراسي المقرر" }}"
            استخدم $digitHint، وأدرج أمثلة رياضية حقيقية وتقويم وواجب منزلي واضح.
        """.trimIndent()

        val jsonString = runWithFallback(primaryPrepModel, fallbackPrepModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("لم يُعد النموذج أي بيانات.")
        }

        val obj = JSONObject(jsonString)
        return LessonPrepModel(
            title = MathFormatter.formatDigits(obj.optString("title", lessonTitle), useEasternDigits),
            gradeLevel = grade,
            unitName = MathFormatter.formatDigits(obj.optString("unitName", unitName), useEasternDigits),
            lessonDate = MathFormatter.formatDigits("١٤٤٧/٠٦/١٨ هـ", useEasternDigits),
            periodNumber = if (periodType == "أسبوعي") MathFormatter.formatDigits("٥ حصص", useEasternDigits) else "الحصة الأولى",
            periodType = periodType,
            objectives = MathFormatter.formatDigits(obj.optString("objectives", ""), useEasternDigits),
            teachingAids = MathFormatter.formatDigits(obj.optString("teachingAids", ""), useEasternDigits),
            warmUp = MathFormatter.formatDigits(obj.optString("warmUp", ""), useEasternDigits),
            presentation = MathFormatter.formatDigits(obj.optString("presentation", ""), useEasternDigits),
            evaluation = MathFormatter.formatDigits(obj.optString("evaluation", ""), useEasternDigits),
            homework = MathFormatter.formatDigits(obj.optString("homework", ""), useEasternDigits),
            teacherNotes = MathFormatter.formatDigits(obj.optString("teacherNotes", ""), useEasternDigits)
        )
    }
}
