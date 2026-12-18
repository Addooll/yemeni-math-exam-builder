package com.example.model

enum class GradeLevel(val gradeNumber: Int, val label: String, val stageLabel: String) {
    GRADE_7(7, "الصف السابع", "المرحلة الأساسية"),
    GRADE_8(8, "الصف الثامن", "المرحلة الأساسية"),
    GRADE_9(9, "الصف التاسع", "شهادة التعليم الأساسي"),
    GRADE_10(10, "الصف الأول الثانوي", "المرحلة الثانوية"),
    GRADE_11(11, "الصف الثاني الثانوي", "المرحلة الثانوية"),
    GRADE_12(12, "الصف الثالث الثانوي", "الثانوية العامة");

    companion object {
        fun fromNumber(num: Int): GradeLevel = entries.find { it.gradeNumber == num } ?: GRADE_9
    }
}

enum class QuestionType(val label: String) {
    MULTIPLE_CHOICE("اختيار من متعدد"),
    TRUE_FALSE("صح أم خطأ"),
    FILL_BLANK("أكمل الفراغ"),
    ESSAY_PROBLEM("مسألة مقالية")
}

enum class DifficultyLevel(val label: String) {
    EASY("سهل"),
    MEDIUM("متوسط"),
    HARD("متقدم")
}

enum class PageBorderStyle(val label: String) {
    OFFICIAL_DOUBLE("إطار رسمي مزدوج"),
    YEMENI_ORNATE("إطار زخرفي يمني"),
    SIMPLE_CLEAN("إطار بسيط"),
    NONE("بدون إطار")
}

enum class MarginPreset(val label: String, val mm: Float) {
    NARROW("ضيق (١٠ مم)", 10f),
    STANDARD("قياسي (١٥ مم)", 15f),
    WIDE("واسع (٢٠ مم)", 20f)
}

enum class DocKind(val label: String) {
    EXAM("اختبار رسمي"),
    WORKSHEET("ورقة عمل")
}

enum class LogoMode(val label: String) {
    BUILT_IN_EMBLEM("شعار الأكاديمية اليمني"),
    CUSTOM_IMAGE("شعار المدرسة المخصص"),
    NONE("بدون شعار")
}

data class ExamHeaderConfig(
    val countryLine: String = "الجمهورية اليمنية",
    val ministryLine: String = "وزارة التربية والتعليم",
    val governorate: String = "مكتب التربية بأمانة العاصمة",
    val directorate: String = "مديرية السبعين",
    val schoolName: String = "مدرسة الشهيد الزبيري النموذجية",
    val documentTitle: String = "اختبار نهاية الفصل الدراسي الأول",
    val subjectName: String = "الرياضيات",
    val gradeLevel: GradeLevel = GradeLevel.GRADE_9,
    val examTime: String = "ساعتان",
    val examDate: String = "١٤٤٧/٠٦/١٨ هـ",
    val academicYear: String = "١٤٤٧ هـ / ٢٠٢٥ - ٢٠٢٦ م",
    val teacherName: String = "أ. محمد عبد الله الصنعاني",
    val totalMarks: Int = 20,
    val showStudentInfoStrip: Boolean = true,
    val showPageNumbers: Boolean = true,
    val useEasternDigits: Boolean = true,
    val borderStyle: PageBorderStyle = PageBorderStyle.OFFICIAL_DOUBLE,
    val marginPreset: MarginPreset = MarginPreset.STANDARD,
    val logoMode: LogoMode = LogoMode.BUILT_IN_EMBLEM,
    val customLogoUri: String? = null
)

data class ExamQuestionItem(
    val id: String,
    val questionText: String,
    val type: QuestionType,
    val marks: Int = 2,
    val options: List<String> = emptyList(),
    val modelAnswer: String = "",
    val unitTopic: String = "",
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val workspaceLines: Int = 3
)

data class ExamDocument(
    val id: Long = 0L,
    val docKind: DocKind = DocKind.EXAM,
    val header: ExamHeaderConfig = ExamHeaderConfig(),
    val instructions: String = "أجب عن جميع الأسئلة الآتية مع توضيح خطوات الحل:",
    val questions: List<ExamQuestionItem> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val computedTotalMarks: Int
        get() = questions.sumOf { it.marks }
}

data class LessonPrepModel(
    val id: Long = 0L,
    val title: String,
    val gradeLevel: GradeLevel,
    val unitName: String,
    val lessonDate: String,
    val periodNumber: String,
    val periodType: String = "يومي",
    val objectives: String,
    val teachingAids: String,
    val warmUp: String,
    val presentation: String,
    val evaluation: String,
    val homework: String,
    val teacherNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
