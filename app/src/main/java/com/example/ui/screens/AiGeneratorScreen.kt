package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.math.MathFormatter
import com.example.math.MathTextRenderer
import com.example.model.DifficultyLevel
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.LessonPrepModel
import com.example.model.QuestionType
import com.example.viewmodel.AiUiState

private enum class AiTaskMode(val label: String) {
    EXAM_QUESTIONS("أسئلة اختبار"),
    WORKSHEET("ورقة عمل تفاعلية"),
    LESSON_PREP("تحضير درس يومي/أسبوعي")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratorScreen(
    aiState: AiUiState,
    useEasternDigits: Boolean,
    onGenerateQuestions: (GradeLevel, String, Int, QuestionType?, DifficultyLevel, Boolean) -> Unit,
    onGenerateLessonPrep: (GradeLevel, String, String, String) -> Unit,
    onInsertQuestionsToExam: (List<ExamQuestionItem>, Boolean) -> Unit,
    onSaveQuestionsToBank: (List<ExamQuestionItem>, GradeLevel) -> Unit,
    onSaveLessonPrep: (LessonPrepModel) -> Unit,
    onResetAiState: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AiTaskMode.EXAM_QUESTIONS) }
    var grade by remember { mutableStateOf(GradeLevel.GRADE_9) }
    var topic by remember { mutableStateOf("المعادلات التربيعية والنسب المثلثية") }
    var unitName by remember { mutableStateOf("الوحدة الثالثة") }
    var questionCount by remember { mutableIntStateOf(4) }
    var preferredType by remember { mutableStateOf<QuestionType?>(null) }
    var difficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var periodType by remember { mutableStateOf("يومي") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "التوليد السحابي المجاني للرياضيات",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = "توليد تلقائي مجاني متوافق مع المنهج اليمني (الصفوف ٧ - ١٢) بصياغة عربية RTL مع الكسور والجذور والحلول النموذجية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text("نوع التوليد المطلوب", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AiTaskMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = {
                        mode = m
                        onResetAiState()
                    },
                    label = { Text(m.label) }
                )
            }
        }

        Text("الصف الدراسي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GradeLevel.entries.forEach { g ->
                FilterChip(
                    selected = grade == g,
                    onClick = { grade = g },
                    label = { Text(g.label) }
                )
            }
        }

        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            label = {
                Text(
                    if (mode == AiTaskMode.LESSON_PREP) "عنوان الدرس" else "موضوع الدرس أو الوحدة"
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_topic_input")
        )

        if (mode == AiTaskMode.LESSON_PREP) {
            OutlinedTextField(
                value = unitName,
                onValueChange = { unitName = it },
                label = { Text("اسم الوحدة الدراسية") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("يومي", "أسبوعي").forEach { p ->
                    FilterChip(
                        selected = periodType == p,
                        onClick = { periodType = p },
                        label = { Text("تحضير $p") }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("عدد الأسئلة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (questionCount > 1) questionCount-- }) {
                        Icon(Icons.Default.Remove, contentDescription = "تقليل العدد")
                    }
                    Text(
                        text = MathFormatter.formatNumber(questionCount, useEasternDigits),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(onClick = { if (questionCount < 10) questionCount++ }) {
                        Icon(Icons.Default.Add, contentDescription = "زيادة العدد")
                    }
                }
            }

            Text("نوع الأسئلة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = preferredType == null,
                    onClick = { preferredType = null },
                    label = { Text("تشكيلة متنوعة") }
                )
                QuestionType.entries.forEach { t ->
                    FilterChip(
                        selected = preferredType == t,
                        onClick = { preferredType = t },
                        label = { Text(t.label) }
                    )
                }
            }

            Text("مستوى الصعوبة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DifficultyLevel.entries.forEach { d ->
                    FilterChip(
                        selected = difficulty == d,
                        onClick = { difficulty = d },
                        label = { Text(d.label) }
                    )
                }
            }
        }

        Button(
            onClick = {
                if (mode == AiTaskMode.LESSON_PREP) {
                    onGenerateLessonPrep(grade, topic.trim(), unitName.trim(), periodType)
                } else {
                    onGenerateQuestions(
                        grade,
                        topic.trim(),
                        questionCount,
                        preferredType,
                        difficulty,
                        mode == AiTaskMode.WORKSHEET
                    )
                }
            },
            enabled = topic.isNotBlank() && aiState !is AiUiState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("btn_run_ai_generation")
        ) {
            if (aiState is AiUiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text("جاري التوليد السحابي...")
            } else {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("توليد فوري بالذكاء السحابي")
            }
        }

        when (aiState) {
            is AiUiState.Idle -> Unit
            is AiUiState.Loading -> Unit
            is AiUiState.Error -> {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            is AiUiState.QuestionsReady -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onInsertQuestionsToExam(aiState.questions, aiState.isWorksheet) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إدراج الكل في المحرر A4")
                    }
                    OutlinedButton(
                        onClick = { onSaveQuestionsToBank(aiState.questions, grade) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("حفظ في البنك")
                    }
                }

                aiState.questions.forEachIndexed { idx, q ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "س${MathFormatter.formatNumber(idx + 1, useEasternDigits)} • ${q.type.label} • ${MathFormatter.formatNumber(q.marks, useEasternDigits)} درجات",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            MathTextRenderer(
                                text = q.questionText,
                                useEasternDigits = useEasternDigits,
                                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (q.options.isNotEmpty()) {
                                val labels = listOf("أ", "ب", "جـ", "د")
                                q.options.forEachIndexed { oIdx, opt ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "(${labels.getOrElse(oIdx) { "${oIdx + 1}" }}) ",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        MathTextRenderer(
                                            text = opt,
                                            useEasternDigits = useEasternDigits,
                                            fontSize = MaterialTheme.typography.bodySmall.fontSize
                                        )
                                    }
                                }
                            }
                            if (q.modelAnswer.isNotBlank()) {
                                Text(
                                    text = "الحل: ${MathFormatter.toPlainPrintableText(q.modelAnswer, useEasternDigits)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            is AiUiState.PrepReady -> {
                val prep = aiState.prep
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${prep.title} (${prep.gradeLevel.label})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        PrepSection("الأهداف السلوكية", prep.objectives)
                        PrepSection("الوسائل التعليمية", prep.teachingAids)
                        PrepSection("التمهيد والربط", prep.warmUp)
                        PrepSection("العرض والأنشطة", prep.presentation)
                        PrepSection("التقويم", prep.evaluation)
                        PrepSection("الواجب المنزلي", prep.homework)
                        Button(
                            onClick = { onSaveLessonPrep(prep) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("حفظ في دفتر التحضير")
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(60.dp))
    }
}

@Composable
private fun PrepSection(title: String, body: String) {
    if (body.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(text = body, style = MaterialTheme.typography.bodySmall)
    }
}
