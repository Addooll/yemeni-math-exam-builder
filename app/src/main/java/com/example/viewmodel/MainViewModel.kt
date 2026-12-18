package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiMathService
import com.example.data.local.AppDatabase
import com.example.data.local.BankQuestionEntity
import com.example.data.local.EntityMappers.toExamItem
import com.example.data.local.MathRepository
import com.example.model.DifficultyLevel
import com.example.model.DocKind
import com.example.model.ExamDocument
import com.example.model.ExamHeaderConfig
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.LessonPrepModel
import com.example.model.QuestionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class QuestionsReady(val questions: List<ExamQuestionItem>, val isWorksheet: Boolean) : AiUiState
    data class PrepReady(val prep: LessonPrepModel) : AiUiState
    data class Error(val message: String) : AiUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = MathRepository(
        bankDao = db.bankQuestionDao(),
        docDao = db.savedDocumentDao(),
        prepDao = db.lessonPrepDao()
    )
    private val aiService = GeminiMathService()

    val bankQuestions: StateFlow<List<BankQuestionEntity>> = repository.allBankQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedDocuments: StateFlow<List<ExamDocument>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonPreps: StateFlow<List<LessonPrepModel>> = repository.allLessonPreps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeDocument = MutableStateFlow(ExamDocument())
    val activeDocument: StateFlow<ExamDocument> = _activeDocument.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var hasLoadedInitialDoc = false

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            savedDocuments.collect { docs ->
                if (!hasLoadedInitialDoc && docs.isNotEmpty()) {
                    hasLoadedInitialDoc = true
                    _activeDocument.value = docs.first()
                }
            }
        }
    }

    fun isOnline(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun selectDocument(doc: ExamDocument) {
        _activeDocument.value = doc
    }

    fun createNewDocument(kind: DocKind, grade: GradeLevel = GradeLevel.GRADE_9) {
        val title = if (kind == DocKind.EXAM) "اختبار رياضيات جديد" else "ورقة عمل: تدريب صفي"
        val newDoc = ExamDocument(
            id = 0L,
            docKind = kind,
            header = _activeDocument.value.header.copy(
                documentTitle = title,
                gradeLevel = grade
            ),
            instructions = if (kind == DocKind.EXAM) {
                "أجب عن جميع الأسئلة الآتية مع توضيح خطوات الحل:"
            } else {
                "اقرأ النشاط وتعاون مع زملائك في إيجاد الحل:"
            },
            questions = emptyList()
        )
        viewModelScope.launch {
            val newId = repository.saveDocument(newDoc)
            _activeDocument.value = newDoc.copy(id = newId)
            _toastMessage.value = "تم إنشاء ${kind.label} بنجاح"
        }
    }

    fun updateHeader(header: ExamHeaderConfig, instructions: String) {
        val updated = _activeDocument.value.copy(
            header = header,
            instructions = instructions,
            updatedAt = System.currentTimeMillis()
        )
        persistActiveDocument(updated)
    }

    fun upsertQuestionInActive(item: ExamQuestionItem) {
        val current = _activeDocument.value
        val existingIdx = current.questions.indexOfFirst { it.id == item.id }
        val updatedList = if (existingIdx >= 0) {
            current.questions.toMutableList().apply { set(existingIdx, item) }
        } else {
            current.questions + item
        }
        persistActiveDocument(current.copy(questions = updatedList))
    }

    fun removeQuestionFromActive(questionId: String) {
        val current = _activeDocument.value
        persistActiveDocument(
            current.copy(questions = current.questions.filterNot { it.id == questionId })
        )
    }

    fun moveQuestion(index: Int, delta: Int) {
        val list = _activeDocument.value.questions.toMutableList()
        val target = index + delta
        if (index !in list.indices || target !in list.indices) return
        val item = list.removeAt(index)
        list.add(target, item)
        persistActiveDocument(_activeDocument.value.copy(questions = list))
    }

    fun addBankQuestionToActive(entity: BankQuestionEntity) {
        val item = entity.toExamItem()
        val current = _activeDocument.value
        persistActiveDocument(current.copy(questions = current.questions + item))
        _toastMessage.value = "تمت إضافة السؤال إلى المحرر الحي"
    }

    fun addAiQuestionsToActive(items: List<ExamQuestionItem>, asWorksheet: Boolean) {
        val current = _activeDocument.value
        val updated = if (asWorksheet && current.docKind != DocKind.WORKSHEET) {
            current.copy(
                docKind = DocKind.WORKSHEET,
                header = current.header.copy(documentTitle = "ورقة عمل: ${items.firstOrNull()?.unitTopic ?: "تدريب صفي"}"),
                questions = current.questions + items
            )
        } else {
            current.copy(questions = current.questions + items)
        }
        persistActiveDocument(updated)
        _toastMessage.value = "تم إدراج ${items.size} أسئلة في المحرر الحي A4"
    }

    fun deleteDocument(doc: ExamDocument) {
        viewModelScope.launch {
            if (doc.id > 0) repository.deleteDocument(doc.id)
            if (_activeDocument.value.id == doc.id) {
                val fallback = savedDocuments.value.firstOrNull { it.id != doc.id } ?: ExamDocument()
                _activeDocument.value = fallback
            }
        }
    }

    private fun persistActiveDocument(updated: ExamDocument) {
        _activeDocument.value = updated
        viewModelScope.launch {
            val savedId = repository.saveDocument(updated)
            if (updated.id == 0L) {
                _activeDocument.value = updated.copy(id = savedId)
            }
        }
    }

    // Question Bank actions
    fun addCustomQuestionToBank(
        grade: GradeLevel,
        unitTopic: String,
        item: ExamQuestionItem
    ) {
        viewModelScope.launch {
            repository.addBankQuestion(
                grade = grade,
                unitTopic = unitTopic.ifBlank { "منهج ${grade.label}" },
                questionText = item.questionText,
                type = item.type,
                difficulty = item.difficulty,
                marks = item.marks,
                options = item.options,
                modelAnswer = item.modelAnswer
            )
            _toastMessage.value = "تم حفظ السؤال في بنك الأسئلة"
        }
    }

    fun saveAiQuestionsToBank(items: List<ExamQuestionItem>, grade: GradeLevel) {
        viewModelScope.launch {
            items.forEach { repository.addExamItemToBank(it, grade) }
            _toastMessage.value = "تم حفظ ${items.size} أسئلة في بنك الأسئلة"
        }
    }

    fun toggleBankFavorite(entity: BankQuestionEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(entity.id, !entity.isFavorite)
        }
    }

    fun deleteBankQuestion(entity: BankQuestionEntity) {
        viewModelScope.launch {
            repository.deleteBankQuestion(entity.id)
        }
    }

    // Lesson Prep actions
    fun saveLessonPrep(prep: LessonPrepModel) {
        viewModelScope.launch {
            repository.saveLessonPrep(prep)
            _toastMessage.value = "تم حفظ خطة التحضير بنجاح"
        }
    }

    fun deleteLessonPrep(prep: LessonPrepModel) {
        viewModelScope.launch {
            if (prep.id > 0) repository.deleteLessonPrep(prep.id)
        }
    }

    // Cloud AI actions (Firebase AI Logic)
    fun generateQuestionsWithAi(
        grade: GradeLevel,
        topic: String,
        count: Int,
        type: QuestionType?,
        difficulty: DifficultyLevel,
        isWorksheet: Boolean
    ) {
        if (!isOnline()) {
            _aiState.value = AiUiState.Error("أنت غير متصل بالإنترنت حالياً. يمكنك استخدام بنك الأسئلة المحلي دون إنترنت.")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val generated = aiService.generateMathQuestions(
                    grade = grade,
                    topic = topic,
                    count = count,
                    preferredType = type,
                    difficulty = difficulty,
                    useEasternDigits = _activeDocument.value.header.useEasternDigits,
                    isWorksheet = isWorksheet
                )
                _aiState.value = AiUiState.QuestionsReady(generated, isWorksheet)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiState.value = AiUiState.Error("انتهت مهلة الاتصال بالخادم السحابي. يرجى المحاولة مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "تعذر التوليد السحابي حالياً.")
            }
        }
    }

    fun generateLessonPrepWithAi(
        grade: GradeLevel,
        lessonTitle: String,
        unitName: String,
        periodType: String
    ) {
        if (!isOnline()) {
            _aiState.value = AiUiState.Error("أنت غير متصل بالإنترنت حالياً. يمكنك إنشاء وتعديل خطط التحضير يدوياً دون إنترنت.")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val prep = aiService.generateLessonPrep(
                    grade = grade,
                    lessonTitle = lessonTitle,
                    unitName = unitName,
                    periodType = periodType,
                    useEasternDigits = _activeDocument.value.header.useEasternDigits
                )
                _aiState.value = AiUiState.PrepReady(prep)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI lesson prep timed out", e)
                _aiState.value = AiUiState.Error("انتهت مهلة التوليد السحابي. يرجى المحاولة مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI lesson prep failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "تعذر توليد خطة التحضير سحابياً.")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiUiState.Idle
    }
}
