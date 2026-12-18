package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BankQuestionEntity
import com.example.data.local.EntityMappers
import com.example.math.MathFormatter
import com.example.math.MathTextRenderer
import com.example.model.DifficultyLevel
import com.example.model.ExamQuestionItem
import com.example.model.GradeLevel
import com.example.model.QuestionType
import com.example.ui.components.QuestionEditorDialog

@Composable
fun QuestionBankScreen(
    questions: List<BankQuestionEntity>,
    useEasternDigits: Boolean,
    onInsertToExam: (BankQuestionEntity) -> Unit,
    onToggleFavorite: (BankQuestionEntity) -> Unit,
    onDeleteQuestion: (BankQuestionEntity) -> Unit,
    onAddCustomQuestion: (GradeLevel, String, ExamQuestionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGrade by remember { mutableStateOf<GradeLevel?>(null) }
    var selectedType by remember { mutableStateOf<QuestionType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var addTargetGrade by remember { mutableStateOf(GradeLevel.GRADE_9) }

    val filtered = remember(questions, selectedGrade, selectedType, searchQuery) {
        questions.filter { q ->
            val matchGrade = selectedGrade == null || q.gradeNumber == selectedGrade?.gradeNumber
            val matchType = selectedType == null || q.questionType == selectedType?.name
            val matchQuery = searchQuery.isBlank() ||
                q.questionText.contains(searchQuery, ignoreCase = true) ||
                q.unitTopic.contains(searchQuery, ignoreCase = true)
            matchGrade && matchType && matchQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    addTargetGrade = selectedGrade ?: GradeLevel.GRADE_9
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_bank_question")
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة سؤال إلى البنك")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث في بنك الأسئلة (الصفوف ٧ - ١٢)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_search_input")
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedGrade == null,
                            onClick = { selectedGrade = null },
                            label = { Text("كل الصفوف (${MathFormatter.formatNumber(questions.size, useEasternDigits)})") }
                        )
                        GradeLevel.entries.forEach { grade ->
                            FilterChip(
                                selected = selectedGrade == grade,
                                onClick = { selectedGrade = if (selectedGrade == grade) null else grade },
                                label = { Text(grade.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text("كل الأنواع") }
                        )
                        QuestionType.entries.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = if (selectedType == t) null else t },
                                label = { Text(t.label) }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "لا توجد أسئلة مطابقة للتصفية الحالية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "جرب تغيير الصف أو إضافة سؤال جديد باستخدام زر (+)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { q ->
                        val grade = GradeLevel.fromNumber(q.gradeNumber)
                        val qType = runCatching { QuestionType.valueOf(q.questionType) }
                            .getOrDefault(QuestionType.ESSAY_PROBLEM)
                        val diff = runCatching { DifficultyLevel.valueOf(q.difficulty) }
                            .getOrDefault(DifficultyLevel.MEDIUM)
                        val options = EntityMappers.jsonToOptions(q.optionsJson)

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AssistChip(
                                            onClick = { selectedGrade = grade },
                                            label = { Text(grade.label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                        AssistChip(
                                            onClick = { selectedType = qType },
                                            label = { Text(qType.label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleFavorite(q) }) {
                                            Icon(
                                                imageVector = if (q.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "تفضيل السؤال",
                                                tint = if (q.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteQuestion(q) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "حذف من البنك",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "${q.unitTopic} • ${diff.label} • ${MathFormatter.formatNumber(q.marks, useEasternDigits)} درجات",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )

                                MathTextRenderer(
                                    text = q.questionText,
                                    useEasternDigits = useEasternDigits,
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                if (options.isNotEmpty()) {
                                    val labels = listOf("أ", "ب", "جـ", "د")
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        options.forEachIndexed { idx, opt ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "(${labels.getOrElse(idx) { "${idx + 1}" }}) ",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                MathTextRenderer(
                                                    text = opt,
                                                    useEasternDigits = useEasternDigits,
                                                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                if (q.modelAnswer.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            MathTextRenderer(
                                                text = q.modelAnswer,
                                                useEasternDigits = useEasternDigits,
                                                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = { onInsertToExam(q) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("insert_bank_q_${q.id}")
                                ) {
                                    Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("إدراج في المحرر الحي A4")
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        QuestionEditorDialog(
            initialQuestion = null,
            initialUseEastern = useEasternDigits,
            onDismiss = { showAddDialog = false },
            onSave = { item ->
                onAddCustomQuestion(addTargetGrade, item.unitTopic, item)
                showAddDialog = false
            }
        )
    }
}
