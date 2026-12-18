package com.example.data.local

import com.example.data.local.EntityMappers.headerToJson
import com.example.data.local.EntityMappers.optionsToJson
import com.example.data.local.EntityMappers.questionsToJson
import com.example.model.DifficultyLevel
import com.example.model.DocKind
import com.example.model.ExamHeaderConfig
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.PageBorderStyle
import com.example.model.QuestionType

object SeedData {
    fun initialQuestions(): List<BankQuestionEntity> = listOf(
        // الصف السابع
        BankQuestionEntity(
            gradeNumber = 7,
            unitTopic = "الأعداد النسبية والعمليات عليها",
            questionText = "أوجد ناتج الجمع في أبسط صورة: {٣/٤} + {٥/٦} =",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("{١٩/١٢}", "{٨/١٠}", "{١٥/٢٤}", "{٧/١٢}")),
            modelAnswer = "{١٩/١٢} أو ١{٧/١٢}"
        ),
        BankQuestionEntity(
            gradeNumber = 7,
            unitTopic = "النسبة والتناسب",
            questionText = "إذا كان ثمن ٥ دفاتر يساوي ١٥٠٠ ريالاً يمنياً، فما ثمن ٨ دفاتر من النوع نفسه؟",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 3,
            optionsJson = "[]",
            modelAnswer = "ثمن الدفتر الواحد = ١٥٠٠ ÷ ٥ = ٣٠٠ ريال؛ ثمن ٨ دفاتر = ٨ × ٣٠٠ = ٢٤٠٠ ريال."
        ),
        BankQuestionEntity(
            gradeNumber = 7,
            unitTopic = "الأعداد الصحيحة",
            questionText = "ناتج ضرب عدد سالب في عدد سالب آخر هو عدد موجب دائماً.",
            questionType = QuestionType.TRUE_FALSE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = optionsToJson(listOf("صح", "خطأ")),
            modelAnswer = "صح"
        ),
        BankQuestionEntity(
            gradeNumber = 7,
            unitTopic = "الهندسة والزوايا",
            questionText = "مجموع قياسات زوايا المثلث الداخلية يساوي ...... درجة.",
            questionType = QuestionType.FILL_BLANK.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = "[]",
            modelAnswer = "١٨٠°"
        ),
        BankQuestionEntity(
            gradeNumber = 7,
            unitTopic = "المعادلات الخطية البسيطة",
            questionText = "حل المعادلة التالية في ص: ٣س - ٧ = ١١",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 3,
            optionsJson = "[]",
            modelAnswer = "٣س = ١١ + ٧ = ١٨ ⇐ س = ٦"
        ),
        BankQuestionEntity(
            gradeNumber = 7,
            unitTopic = "النسبة المئوية",
            questionText = "حول الكسر {٣/٥} إلى نسبة مئوية:",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("٦٠٪", "٣٥٪", "٥٠٪", "٧٥٪")),
            modelAnswer = "٦٠٪"
        ),

        // الصف الثامن
        BankQuestionEntity(
            gradeNumber = 8,
            unitTopic = "الأعداد الحقيقية والجذور",
            questionText = "بسط المقدار الجذري التالي: √(٥٠) + √(١٨) - √(٨)",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 4,
            optionsJson = "[]",
            modelAnswer = "٥√(٢) + ٣√(٢) - ٢√(٢) = ٦√(٢)"
        ),
        BankQuestionEntity(
            gradeNumber = 8,
            unitTopic = "تحليل المقادير الجبرية",
            questionText = "تحليل المقدار س² - ٢٥ هو:",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("(س - ٥)(س + ٥)", "(س - ٥)²", "(س + ٥)²", "(س - ٢٥)(س + ١)")),
            modelAnswer = "(س - ٥)(س + ٥)"
        ),
        BankQuestionEntity(
            gradeNumber = 8,
            unitTopic = "نظرية فيثاغورس",
            questionText = "في المثلث القائم الزاوية، إذا كان طولا ضلعي القائمة ٦ سم و ٨ سم، فإن طول الوتر يساوي ...... سم.",
            questionType = QuestionType.FILL_BLANK.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = "[]",
            modelAnswer = "١٠ سم لأن √(٣٦ + ٦٤) = √(١٠٠) = ١٠"
        ),
        BankQuestionEntity(
            gradeNumber = 8,
            unitTopic = "المتباينات الخطية",
            questionText = "حل المتباينة: ٢س + ٣ ≤ ١١ ومثل الحل على خط الأعداد.",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 3,
            optionsJson = "[]",
            modelAnswer = "٢س ≤ ٨ ⇐ س ≤ ٤ ، مجموعة الحل = (-∞ ، ٤]"
        ),
        BankQuestionEntity(
            gradeNumber = 8,
            unitTopic = "القوى والأسس",
            questionText = "قيمة ∛(٢٧) + √(١٦) تساوي ٧.",
            questionType = QuestionType.TRUE_FALSE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = optionsToJson(listOf("صح", "خطأ")),
            modelAnswer = "صح (٣ + ٤ = ٧)"
        ),
        BankQuestionEntity(
            gradeNumber = 8,
            unitTopic = "الإحصاء ومقاييس النزعة",
            questionText = "احسب الوسط الحسابي للقيم: ١٢، ١٥، ١٨، ٢١، ١٤",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("١٦", "١٥", "١٨", "١٤")),
            modelAnswer = "١٦"
        ),

        // الصف التاسع
        BankQuestionEntity(
            gradeNumber = 9,
            unitTopic = "المعادلات التربيعية",
            questionText = "أوجد مجموعة حل المعادلة التربيعية: س² - ٥س + ٦ = ٠ في ح.",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 4,
            optionsJson = "[]",
            modelAnswer = "(س - ٢)(س - ٣) = ٠ ⇐ س = ٢ أو س = ٣، م.ح = {٢ ، ٣}"
        ),
        BankQuestionEntity(
            gradeNumber = 9,
            unitTopic = "النسب المثلثية للزاوية الحادة",
            questionText = "إذا كان جا(هـ) = {٣/٥} حيث هـ زاوية حادة، فأوجد قيمة جتا(هـ) و ظا(هـ).",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 4,
            optionsJson = "[]",
            modelAnswer = "جتا(هـ) = {٤/٥} ، ظا(هـ) = {٣/٤}"
        ),
        BankQuestionEntity(
            gradeNumber = 9,
            unitTopic = "الدائرة والزوايا",
            questionText = "قياس الزاوية المحيطية المرسومة في نصف دائرة يساوي:",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("٩٠°", "١٨٠°", "٦٠°", "٤٥°")),
            modelAnswer = "٩٠°"
        ),
        BankQuestionEntity(
            gradeNumber = 9,
            unitTopic = "المسافة بين نقطتين",
            questionText = "المسافة بين النقطتين أ(١، ٢) و ب(٤، ٦) تساوي ...... وحدة طول.",
            questionType = QuestionType.FILL_BLANK.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 2,
            optionsJson = "[]",
            modelAnswer = "٥ وحدات لأن √((٤-١)² + (٦-٢)²) = √(٩ + ١٦) = ٥"
        ),
        BankQuestionEntity(
            gradeNumber = 9,
            unitTopic = "التغير الطردي والعكسي",
            questionText = "إذا كانت ص ∝ س وكانت ص = ١٢ عندما س = ٣، فإن ثابت التناسب يساوي ٤.",
            questionType = QuestionType.TRUE_FALSE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = optionsToJson(listOf("صح", "خطأ")),
            modelAnswer = "صح"
        ),
        BankQuestionEntity(
            gradeNumber = 9,
            unitTopic = "الاحتمالات",
            questionText = "عند رمي حجر نرد منتظم مرة واحدة، ما احتمال ظهور عدد زوجي؟",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("{١/٢}", "{١/٣}", "{٢/٣}", "{١/٦}")),
            modelAnswer = "{١/٢}"
        ),

        // الصف الأول الثانوي (العاشر)
        BankQuestionEntity(
            gradeNumber = 10,
            unitTopic = "المصفوفات والمحددات",
            questionText = "إذا كانت أ = [[٣، ٢]، [١، ٤]] فأوجد قيمة محدد المصفوفة |أ|.",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("١٠", "١٤", "٨", "-١٠")),
            modelAnswer = "(٣×٤) - (٢×١) = ١٢ - ٢ = ١٠"
        ),
        BankQuestionEntity(
            gradeNumber = 10,
            unitTopic = "اللوغاريتمات والدوال الأسية",
            questionText = "حل المعادلة الأسية: ٢^(س+١) = ١٦",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 3,
            optionsJson = "[]",
            modelAnswer = "٢^(س+١) = ٢^٤ ⇐ س + ١ = ٤ ⇐ س = ٣"
        ),
        BankQuestionEntity(
            gradeNumber = 10,
            unitTopic = "حساب المثلثات",
            questionText = "قيمة المقدار جا²(٣٠°) + جتا²(٣٠°) تساوي ......",
            questionType = QuestionType.FILL_BLANK.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = "[]",
            modelAnswer = "١"
        ),
        BankQuestionEntity(
            gradeNumber = 10,
            unitTopic = "المنطق الرياضي والمجموعات",
            questionText = "نفي العبارة (كل عدد أولي هو عدد فردي) هو (يوجد عدد أولي ليس فردياً).",
            questionType = QuestionType.TRUE_FALSE.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 1,
            optionsJson = optionsToJson(listOf("صح", "خطأ")),
            modelAnswer = "صح"
        ),
        BankQuestionEntity(
            gradeNumber = 10,
            unitTopic = "المتجهات في المستوى",
            questionText = "أوجد معيار (طول) المتجه م = (٦ ، -٨).",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 3,
            optionsJson = "[]",
            modelAnswer = "||م|| = √(٦² + (-٨)²) = √(٣٦ + ٦٤) = √(١٠٠) = ١٠ وحدات"
        ),

        // الصف الثاني الثانوي (الحادي عشر)
        BankQuestionEntity(
            gradeNumber = 11,
            unitTopic = "المتتابعات والمتسلسلات",
            questionText = "متتابعة حسابية حدها الأول أ = ٣ وأساسها د = ٤، أوجد الحد العاشر ح₁₀.",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("٣٩", "٤٣", "٣٦", "٤٠")),
            modelAnswer = "ح₁₀ = أ + ٩د = ٣ + ٩×٤ = ٣٩"
        ),
        BankQuestionEntity(
            gradeNumber = 11,
            unitTopic = "النهايات والاتصال",
            questionText = "احسب قيمة النهاية: نهــــا(س←٢) {س² - ٤ / س - ٢}",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 4,
            optionsJson = "[]",
            modelAnswer = "بالتحليل: نهــــا(س←٢) {(س-٢)(س+٢)/(س-٢)} = ٢ + ٢ = ٤"
        ),
        BankQuestionEntity(
            gradeNumber = 11,
            unitTopic = "المشتقة الأولى",
            questionText = "إذا كانت د(س) = ٣س⁴ - ٥س + ٧ فإن د'(س) = ......",
            questionType = QuestionType.FILL_BLANK.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = "[]",
            modelAnswer = "١٢س³ - ٥"
        ),
        BankQuestionEntity(
            gradeNumber = 11,
            unitTopic = "التباديل والتوافيق",
            questionText = "عدد طرق اختيار لجنة مكونة من ٣ طلاب من بين ٥ طلاب يساوي ١٠ طرق.",
            questionType = QuestionType.TRUE_FALSE.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("صح", "خطأ")),
            modelAnswer = "صح لأن ⁵ق₃ = (٥×٤)/(٢×١) = ١٠"
        ),
        BankQuestionEntity(
            gradeNumber = 11,
            unitTopic = "القطوع المخروطية",
            questionText = "أوجد إحداثيي الرأس ومعادلة الدليل للقطع المكافئ: س² = ١٢ص.",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.HARD.name,
            marks = 4,
            optionsJson = "[]",
            modelAnswer = "٤أ = ١٢ ⇐ أ = ٣؛ الرأس (٠، ٠)، البؤرة (٠، ٣)، الدليل ص = -٣"
        ),

        // الصف الثالث الثانوي (الثاني عشر)
        BankQuestionEntity(
            gradeNumber = 12,
            unitTopic = "الأعداد المركبة",
            questionText = "إذا كان ع = ٣ + ٤ت، فإن مقياس العدد المركب |ع| يساوي:",
            questionType = QuestionType.MULTIPLE_CHOICE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 2,
            optionsJson = optionsToJson(listOf("٥", "٧", "٢٥", "√(٧)")),
            modelAnswer = "|ع| = √(٣² + ٤²) = ٥"
        ),
        BankQuestionEntity(
            gradeNumber = 12,
            unitTopic = "التكامل وتطبيقاته",
            questionText = "أوجد قيمة التكامل المحدد: ∫(من ٠ إلى ٢) (٣س² + ٢س) دس",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            marks = 4,
            optionsJson = "[]",
            modelAnswer = "[س³ + س²] من ٠ إلى ٢ = (٨ + ٤) - ٠ = ١٢"
        ),
        BankQuestionEntity(
            gradeNumber = 12,
            unitTopic = "الاحتمالات المتقدمة",
            questionText = "إذا كان أ، ب حدثين متنافيين، فإن ح(أ ∩ ب) = ......",
            questionType = QuestionType.FILL_BLANK.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = "[]",
            modelAnswer = "صفر (٠)"
        ),
        BankQuestionEntity(
            gradeNumber = 12,
            unitTopic = "التفاضل وتطبيقات القيم القصوى",
            questionText = "أوجد النقاط الحرجة والقيم العظمى والصغرى المحلية للدالة د(س) = س³ - ٣س على الفترة [-٢، ٢].",
            questionType = QuestionType.ESSAY_PROBLEM.name,
            difficulty = DifficultyLevel.HARD.name,
            marks = 5,
            optionsJson = "[]",
            modelAnswer = "د'(س) = ٣س² - ٣ = ٠ ⇐ س = ±١؛ عظمى محلية عند (-١، ٢) وصغرى محلية عند (١، -٢)"
        ),
        BankQuestionEntity(
            gradeNumber = 12,
            unitTopic = "الجبر والهندسة الفضائية",
            questionText = "في مجموعة الأعداد المركبة، ت⁴ = ١ وت² = -١.",
            questionType = QuestionType.TRUE_FALSE.name,
            difficulty = DifficultyLevel.EASY.name,
            marks = 1,
            optionsJson = optionsToJson(listOf("صح", "خطأ")),
            modelAnswer = "صح"
        )
    )

    fun initialExamDocument(): SavedDocumentEntity {
        val header = ExamHeaderConfig(
            countryLine = "الجمهورية اليمنية",
            ministryLine = "وزارة التربية والتعليم",
            governorate = "مكتب التربية بأمانة العاصمة",
            directorate = "مديرية السبعين",
            schoolName = "مدرسة الشهيد الزبيري النموذجية",
            documentTitle = "اختبار نصف الفصل الدراسي الأول",
            subjectName = "الرياضيات",
            gradeLevel = GradeLevel.GRADE_9,
            examTime = "ساعة ونصف",
            examDate = "١٤٤٧/٠٦/١٨ هـ",
            academicYear = "١٤٤٧ هـ / ٢٠٢٥ - ٢٠٢٦ م",
            teacherName = "أ. محمد عبد الله الصنعاني",
            totalMarks = 15,
            borderStyle = PageBorderStyle.OFFICIAL_DOUBLE
        )
        val questions = listOf(
            ExamQuestionItem(
                id = "seed_q1",
                questionText = "اختر الإجابة الصحيحة: قيمة √(١٦) + ∛(٢٧) تساوي:",
                type = QuestionType.MULTIPLE_CHOICE,
                marks = 2,
                options = listOf("٧", "١١", "٥", "٤٣"),
                modelAnswer = "٧",
                unitTopic = "الجذور والأعداد الحقيقية",
                difficulty = DifficultyLevel.EASY,
                workspaceLines = 1
            ),
            ExamQuestionItem(
                id = "seed_q2",
                questionText = "أكمل الفراغ: قياس الزاوية المحيطية المرسومة في نصف دائرة يساوي ...... درجة.",
                type = QuestionType.FILL_BLANK,
                marks = 2,
                modelAnswer = "٩٠°",
                unitTopic = "الدائرة",
                difficulty = DifficultyLevel.EASY,
                workspaceLines = 1
            ),
            ExamQuestionItem(
                id = "seed_q3",
                questionText = "ضع علامة (✓) أو (✗): ناتج {٣/٤} + {١/٤} = ١ صحيح.",
                type = QuestionType.TRUE_FALSE,
                marks = 1,
                options = listOf("صح", "خطأ"),
                modelAnswer = "صح",
                unitTopic = "الكسور",
                difficulty = DifficultyLevel.EASY,
                workspaceLines = 1
            ),
            ExamQuestionItem(
                id = "seed_q4",
                questionText = "أوجد مجموعة حل المعادلة التربيعية: س² - ٥س + ٦ = ٠ في مجموعة الأعداد الحقيقية ح.",
                type = QuestionType.ESSAY_PROBLEM,
                marks = 5,
                modelAnswer = "(س - ٢)(س - ٣) = ٠ ⇐ س = ٢ أو س = ٣، م.ح = {٢ ، ٣}",
                unitTopic = "المعادلات التربيعية",
                difficulty = DifficultyLevel.MEDIUM,
                workspaceLines = 4
            ),
            ExamQuestionItem(
                id = "seed_q5",
                questionText = "في مثلث قائم الزاوية، إذا كان جا(هـ) = {٣/٥} حيث هـ زاوية حادة، فأوجد قيمة جتا(هـ) و ظا(هـ).",
                type = QuestionType.ESSAY_PROBLEM,
                marks = 5,
                modelAnswer = "من فيثاغورس الضلع المجاور = √(٥² - ٣²) = ٤؛ إذن جتا(هـ) = {٤/٥}، ظا(هـ) = {٣/٤}",
                unitTopic = "النسب المثلثية",
                difficulty = DifficultyLevel.MEDIUM,
                workspaceLines = 4
            )
        )
        return SavedDocumentEntity(
            docKind = DocKind.EXAM.name,
            title = header.documentTitle,
            gradeNumber = header.gradeLevel.gradeNumber,
            headerJson = headerToJson(header),
            instructions = "أجب عن جميع الأسئلة الآتية مع كتابة خطوات الحل بوضوح:",
            questionsJson = questionsToJson(questions)
        )
    }

    fun initialWorksheetDocument(): SavedDocumentEntity {
        val header = ExamHeaderConfig(
            documentTitle = "ورقة عمل: تحليل المقادير الجبرية",
            gradeLevel = GradeLevel.GRADE_8,
            examTime = "٢٠ دقيقة",
            totalMarks = 10,
            borderStyle = PageBorderStyle.YEMENI_ORNATE,
            showStudentInfoStrip = true
        )
        val questions = listOf(
            ExamQuestionItem(
                id = "ws_q1",
                questionText = "نشاط تمهيدي: حلل المقدار الآتي بإخراج العامل المشترك الأكبر: ٦س² + ١٢س",
                type = QuestionType.ESSAY_PROBLEM,
                marks = 3,
                modelAnswer = "٦س(س + ٢)",
                unitTopic = "تحليل المقادير الجبرية",
                difficulty = DifficultyLevel.EASY,
                workspaceLines = 3
            ),
            ExamQuestionItem(
                id = "ws_q2",
                questionText = "تدريب موجه: حلل الفرق بين مربعين: ص² - ٤٩",
                type = QuestionType.ESSAY_PROBLEM,
                marks = 3,
                modelAnswer = "(ص - ٧)(ص + ٧)",
                unitTopic = "الفرق بين مربعين",
                difficulty = DifficultyLevel.EASY,
                workspaceLines = 3
            ),
            ExamQuestionItem(
                id = "ws_q3",
                questionText = "تحدي الأذكياء: استخدم التحليل لإيجاد قيمة (١٠٥)² - (٩٥)² ذهنياً.",
                type = QuestionType.ESSAY_PROBLEM,
                marks = 4,
                modelAnswer = "(١٠٥ - ٩٥)(١٠٥ + ٩٥) = ١٠ × ٢٠٠ = ٢٠٠٠",
                unitTopic = "تطبيقات التحليل",
                difficulty = DifficultyLevel.HARD,
                workspaceLines = 4
            )
        )
        return SavedDocumentEntity(
            docKind = DocKind.WORKSHEET.name,
            title = header.documentTitle,
            gradeNumber = header.gradeLevel.gradeNumber,
            headerJson = headerToJson(header),
            instructions = "اقرأ كل نشاط جيداً وتعاون مع مجموعتك في استنتاج الحل:",
            questionsJson = questionsToJson(questions)
        )
    }

    fun initialLessonPreps(): List<LessonPrepEntity> = listOf(
        LessonPrepEntity(
            title = "حل المعادلة التربيعية بالتحليل",
            gradeNumber = 9,
            unitName = "الوحدة الثالثة: المعادلات التربيعية",
            lessonDate = "١٤٤٧/٠٦/١٨ هـ",
            periodNumber = "الحصة الثانية",
            periodType = "يومي",
            objectives = "١- أن يتعرف الطالب على الصورة العامة للمعادلة التربيعية أس² + ب س + جـ = ٠.\n٢- أن يحلل الطالب الثلاثي البسيط تحليلاً صحيحاً.\n٣- أن يجد مجموعة حل المعادلة التربيعية في ح.",
            teachingAids = "السبورة الذكية أو الطباشير الملون، بطاقات جبرية، الكتاب المدرسي اليمني (الجزء الأول).",
            warmUp = "مراجعة سريعة لتحليل المقدار س² - ٩ ومناقشة الخاصية الصفرية: إذا كان أ × ب = ٠ فإن أ = ٠ أو ب = ٠.",
            presentation = "شرح خطوات الحل من خلال المثال: س² - ٥س + ٦ = ٠ ⇐ (س - ٢)(س - ٣) = ٠ ⇐ س ∈ {٢ ، ٣}، ثم تطبيق نشاط جماعي باستخدام أوراق العمل.",
            evaluation = "حل التمرين: أوجد مجموعة حل المعادلة س² + ٧س + ١٠ = ٠ على السبورة بمشاركة الطلاب.",
            homework = "حل التمارين رقم (١، ٣، ٥) صفحة ٧٤ من كتاب الرياضيات المدرسي.",
            teacherNotes = "التركيز على إشارات القوسين عند التحليل للطلاب ذوي المستوى المتوسط."
        ),
        LessonPrepEntity(
            title = "خطة الأسبوع الثامن: النسب المثلثية وتطبيقاتها",
            gradeNumber = 10,
            unitName = "الوحدة الرابعة: حساب المثلثات",
            lessonDate = "الأسبوع الثامن - ١٤٤٧ هـ",
            periodNumber = "٥ حصص أسبوعياً",
            periodType = "أسبوعي",
            objectives = "١- استنتاج النسب المثلثية الأساسية للزوايا الخاصة (٣٠°، ٤٥°، ٦٠°).\n٢- إثبات المتطابقة الأساسية جا²هـ + جتا²هـ = ١.\n٣- حل مسائل حياتية على زوايا الارتفاع والانخفاض.",
            teachingAids = "مثلثات هندسية قائمة، منقلة، لوحة الدائرة المثلثية، أوراق عمل صفية.",
            warmUp = "استذكار نظرية فيثاغورس وعلاقة أضلاع المثلث الثلاثيني الستيني.",
            presentation = "توزيع الدروس على مدار الأسبوع: (الأحد: النسب الأساسية، الإثنين: الزوايا الخاصة، الثلاثاء: المتطابقات، الأربعاء: زوايا الارتفاع والانخفاض، الخميس: تقويم وورقة عمل شاملة).",
            evaluation = "اختبار قصير من ١٠ درجات في نهاية الأسبوع لقياس إتقان الحساب المثلثي.",
            homework = "مسائل تقويم الوحدة من كتاب الرياضيات للصف الأول الثانوي.",
            teacherNotes = "تشجيع الطلاب على حفظ جدول الزوايا الخاصة دون الاعتماد على الآلة الحاسبة."
        )
    )
}
