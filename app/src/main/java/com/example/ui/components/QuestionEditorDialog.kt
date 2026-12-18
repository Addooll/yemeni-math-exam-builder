package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.math.MathTextRenderer
import com.example.model.DifficultyLevel
import com.example.model.ExamQuestionItem
import com.example.model.QuestionType

private enum class FocusedField { QUESTION, OPTION_1, OPTION_2, OPTION_3, OPTION_4, ANSWER }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionEditorDialog(
    initialQuestion: ExamQuestionItem?,
    initialUseEastern: Boolean,
    onDismiss: () -> Unit,
    onSave: (ExamQuestionItem) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var qType by remember { mutableStateOf(initialQuestion?.type ?: QuestionType.ESSAY_PROBLEM) }
    var difficulty by remember { mutableStateOf(initialQuestion?.difficulty ?: DifficultyLevel.MEDIUM) }
    var marks by remember { mutableIntStateOf(initialQuestion?.marks ?: 2) }
    var useEastern by remember { mutableStateOf(initialUseEastern) }
    var showMathKeyboard by remember { mutableStateOf(true) }
    var focusedField by remember { mutableStateOf(FocusedField.QUESTION) }

    var qText by remember { mutableStateOf(TextFieldValue(initialQuestion?.questionText ?: "")) }
    var opt1 by remember { mutableStateOf(TextFieldValue(initialQuestion?.options?.getOrNull(0) ?: "")) }
    var opt2 by remember { mutableStateOf(TextFieldValue(initialQuestion?.options?.getOrNull(1) ?: "")) }
    var opt3 by remember { mutableStateOf(TextFieldValue(initialQuestion?.options?.getOrNull(2) ?: "")) }
    var opt4 by remember { mutableStateOf(TextFieldValue(initialQuestion?.options?.getOrNull(3) ?: "")) }
    var modelAnswer by remember { mutableStateOf(TextFieldValue(initialQuestion?.modelAnswer ?: "")) }
    var unitTopic by remember { mutableStateOf(initialQuestion?.unitTopic ?: "") }

    fun applyToken(token: String) {
        when (focusedField) {
            FocusedField.QUESTION -> qText = insertTokenAtSelection(qText, token)
            FocusedField.OPTION_1 -> opt1 = insertTokenAtSelection(opt1, token)
            FocusedField.OPTION_2 -> opt2 = insertTokenAtSelection(opt2, token)
            FocusedField.OPTION_3 -> opt3 = insertTokenAtSelection(opt3, token)
            FocusedField.OPTION_4 -> opt4 = insertTokenAtSelection(opt4, token)
            FocusedField.ANSWER -> modelAnswer = insertTokenAtSelection(modelAnswer, token)
        }
    }

    fun applyBackspace() {
        when (focusedField) {
            FocusedField.QUESTION -> qText = deleteAtSelection(qText)
            FocusedField.OPTION_1 -> opt1 = deleteAtSelection(opt1)
            FocusedField.OPTION_2 -> opt2 = deleteAtSelection(opt2)
            FocusedField.OPTION_3 -> opt3 = deleteAtSelection(opt3)
            FocusedField.OPTION_4 -> opt4 = deleteAtSelection(opt4)
            FocusedField.ANSWER -> modelAnswer = deleteAtSelection(modelAnswer)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (initialQuestion == null) "إضافة سؤال رياضي جديد" else "تعديل السؤال",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(onClick = { showMathKeyboard = !showMathKeyboard }) {
                                Icon(
                                    imageVector = Icons.Default.Functions,
                                    contentDescription = "إظهار/إخفاء لوحة الرياضيات",
                                    tint = if (showMathKeyboard) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (onDelete != null) {
                                IconButton(onClick = onDelete) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "حذف السؤال",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuestionType.entries.forEach { t ->
                            FilterChip(
                                selected = qType == t,
                                onClick = { qType = t },
                                label = { Text(t.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الدرجة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (marks > 1) marks-- }) {
                                Icon(Icons.Default.Remove, contentDescription = "إنقاص الدرجة")
                            }
                            Text(
                                text = "$marks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(onClick = { if (marks < 20) marks++ }) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة الدرجة")
                            }
                        }
                    }

                    OutlinedTextField(
                        value = qText,
                        onValueChange = { qText = it },
                        label = { Text("نص السؤال (يدعم الكسور {أ/ب} والجذور √(س))") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focusedField = FocusedField.QUESTION }
                            .testTag("question_text_input")
                    )

                    if (qText.text.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "معاينة الصيغة الحية:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                MathTextRenderer(
                                    text = qText.text,
                                    useEasternDigits = useEastern,
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize
                                )
                            }
                        }
                    }

                    if (qType == QuestionType.MULTIPLE_CHOICE) {
                        Text("الخيارات:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = opt1,
                                onValueChange = { opt1 = it },
                                label = { Text("أ") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { if (it.isFocused) focusedField = FocusedField.OPTION_1 }
                            )
                            OutlinedTextField(
                                value = opt2,
                                onValueChange = { opt2 = it },
                                label = { Text("ب") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { if (it.isFocused) focusedField = FocusedField.OPTION_2 }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = opt3,
                                onValueChange = { opt3 = it },
                                label = { Text("جـ") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { if (it.isFocused) focusedField = FocusedField.OPTION_3 }
                            )
                            OutlinedTextField(
                                value = opt4,
                                onValueChange = { opt4 = it },
                                label = { Text("د") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { if (it.isFocused) focusedField = FocusedField.OPTION_4 }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = modelAnswer,
                        onValueChange = { modelAnswer = it },
                        label = { Text("نموذج الإجابة / خطوات الحل") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focusedField = FocusedField.ANSWER }
                    )

                    OutlinedTextField(
                        value = unitTopic,
                        onValueChange = { unitTopic = it },
                        label = { Text("اسم الوحدة / الموضوع (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DifficultyLevel.entries.forEach { d ->
                            FilterChip(
                                selected = difficulty == d,
                                onClick = { difficulty = d },
                                label = { Text(d.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = {
                                val opts = when (qType) {
                                    QuestionType.MULTIPLE_CHOICE -> listOf(opt1.text, opt2.text, opt3.text, opt4.text).filter { it.isNotBlank() }
                                    QuestionType.TRUE_FALSE -> listOf("صح", "خطأ")
                                    else -> emptyList()
                                }
                                onSave(
                                    ExamQuestionItem(
                                        id = initialQuestion?.id ?: "q_${System.nanoTime()}",
                                        questionText = qText.text.trim(),
                                        type = qType,
                                        marks = marks,
                                        options = opts,
                                        modelAnswer = modelAnswer.text.trim(),
                                        unitTopic = unitTopic.trim(),
                                        difficulty = difficulty,
                                        workspaceLines = if (qType == QuestionType.ESSAY_PROBLEM) 3 else 1
                                    )
                                )
                            },
                            enabled = qText.text.isNotBlank(),
                            modifier = Modifier
                                .weight(2f)
                                .testTag("save_question_button")
                        ) {
                            Text("حفظ السؤال")
                        }
                    }
                }

                AnimatedVisibility(visible = showMathKeyboard) {
                    ArabicMathKeyboard(
                        useEasternDigits = useEastern,
                        onToggleDigits = { useEastern = !useEastern },
                        onInsertToken = ::applyToken,
                        onBackspace = ::applyBackspace,
                        onClose = { showMathKeyboard = false }
                    )
                }
            }
        }
    }
}
