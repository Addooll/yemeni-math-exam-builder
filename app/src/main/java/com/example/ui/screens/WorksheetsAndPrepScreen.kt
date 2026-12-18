package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.export.A4DocumentExporter
import com.example.model.DocKind
import com.example.model.ExamDocument
import com.example.model.GradeLevel
import com.example.model.LessonPrepModel
import com.example.ui.components.ArabicMathKeyboard
import com.example.ui.components.deleteAtSelection
import com.example.ui.components.insertTokenAtSelection

@Composable
fun WorksheetsAndPrepScreen(
    worksheets: List<ExamDocument>,
    lessonPreps: List<LessonPrepModel>,
    useEasternDigits: Boolean,
    onOpenWorksheetInEditor: (ExamDocument) -> Unit,
    onCreateNewWorksheet: () -> Unit,
    onDeleteWorksheet: (ExamDocument) -> Unit,
    onSaveLessonPrep: (LessonPrepModel) -> Unit,
    onDeleteLessonPrep: (LessonPrepModel) -> Unit,
    onOpenAiPrep: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingPrep by remember { mutableStateOf<LessonPrepModel?>(null) }
    var showNewPrepDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        onCreateNewWorksheet()
                    } else {
                        showNewPrepDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_prep_or_worksheet")
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("أوراق العمل (${worksheets.size})") },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("التحضير اليومي والأسبوعي (${lessonPreps.size})") },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(worksheets, key = { it.id }) { doc ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = doc.header.documentTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${doc.header.gradeLevel.label} • ${doc.questions.size} أنشطة • ${doc.computedTotalMarks} درجات",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteWorksheet(doc) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف ورقة العمل")
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onOpenWorksheetInEditor(doc) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("فتح في المحرر الحي A4")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                val f = A4DocumentExporter.exportExamToPdfFile(context, doc, false)
                                                A4DocumentExporter.shareExportedFile(context, f, "application/pdf", "تصدير ورقة العمل PDF")
                                            }.onFailure { onNotify("تعذر التصدير: ${it.localizedMessage}") }
                                        }
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF")
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        OutlinedButton(
                            onClick = onOpenAiPrep,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("توليد خطة تحضير جديدة بالذكاء السحابي")
                        }
                    }

                    items(lessonPreps, key = { it.id }) { prep ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prep.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "تحضير ${prep.periodType} • ${prep.gradeLevel.label} • ${prep.unitName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${prep.lessonDate} • ${prep.periodNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { editingPrep = prep }) {
                                            Icon(Icons.Default.Edit, contentDescription = "تعديل التحضير")
                                        }
                                        IconButton(onClick = { onDeleteLessonPrep(prep) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "حذف التحضير")
                                        }
                                    }
                                }

                                Text(
                                    text = prep.objectives,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { editingPrep = prep },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("عرض وتعديل")
                                    }
                                    Button(
                                        onClick = {
                                            runCatching {
                                                val file = A4DocumentExporter.exportPrepToPdfFile(context, prep, useEasternDigits)
                                                A4DocumentExporter.shareExportedFile(context, file, "application/pdf", "تصدير خطة التحضير PDF")
                                            }.onFailure { onNotify("تعذر تصدير التحضير: ${it.localizedMessage}") }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("تصدير A4 PDF")
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showNewPrepDialog) {
        LessonPrepEditorDialog(
            initialPrep = null,
            initialEastern = useEasternDigits,
            onDismiss = { showNewPrepDialog = false },
            onSave = {
                onSaveLessonPrep(it)
                showNewPrepDialog = false
            }
        )
    }

    editingPrep?.let { prep ->
        LessonPrepEditorDialog(
            initialPrep = prep,
            initialEastern = useEasternDigits,
            onDismiss = { editingPrep = null },
            onSave = {
                onSaveLessonPrep(it)
                editingPrep = null
            }
        )
    }
}

private enum class PrepFocus { OBJECTIVES, PRESENTATION, EVALUATION, HOMEWORK }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonPrepEditorDialog(
    initialPrep: LessonPrepModel?,
    initialEastern: Boolean,
    onDismiss: () -> Unit,
    onSave: (LessonPrepModel) -> Unit
) {
    var title by remember { mutableStateOf(initialPrep?.title ?: "") }
    var grade by remember { mutableStateOf(initialPrep?.gradeLevel ?: GradeLevel.GRADE_9) }
    var unitName by remember { mutableStateOf(initialPrep?.unitName ?: "") }
    var lessonDate by remember { mutableStateOf(initialPrep?.lessonDate ?: "١٤٤٧/٠٦/١٨ هـ") }
    var periodNumber by remember { mutableStateOf(initialPrep?.periodNumber ?: "الحصة الأولى") }
    var periodType by remember { mutableStateOf(initialPrep?.periodType ?: "يومي") }
    var teachingAids by remember { mutableStateOf(initialPrep?.teachingAids ?: "السبورة، الكتاب المدرسي، بطاقات العمل") }
    var warmUp by remember { mutableStateOf(initialPrep?.warmUp ?: "") }
    var teacherNotes by remember { mutableStateOf(initialPrep?.teacherNotes ?: "") }

    var objectives by remember { mutableStateOf(TextFieldValue(initialPrep?.objectives ?: "")) }
    var presentation by remember { mutableStateOf(TextFieldValue(initialPrep?.presentation ?: "")) }
    var evaluation by remember { mutableStateOf(TextFieldValue(initialPrep?.evaluation ?: "")) }
    var homework by remember { mutableStateOf(TextFieldValue(initialPrep?.homework ?: "")) }

    var focus by remember { mutableStateOf(PrepFocus.PRESENTATION) }
    var showMathKb by remember { mutableStateOf(false) }
    var useEastern by remember { mutableStateOf(initialEastern) }

    fun insertToken(token: String) {
        when (focus) {
            PrepFocus.OBJECTIVES -> objectives = insertTokenAtSelection(objectives, token)
            PrepFocus.PRESENTATION -> presentation = insertTokenAtSelection(presentation, token)
            PrepFocus.EVALUATION -> evaluation = insertTokenAtSelection(evaluation, token)
            PrepFocus.HOMEWORK -> homework = insertTokenAtSelection(homework, token)
        }
    }

    fun backspace() {
        when (focus) {
            PrepFocus.OBJECTIVES -> objectives = deleteAtSelection(objectives)
            PrepFocus.PRESENTATION -> presentation = deleteAtSelection(presentation)
            PrepFocus.EVALUATION -> evaluation = deleteAtSelection(evaluation)
            PrepFocus.HOMEWORK -> homework = deleteAtSelection(homework)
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
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (initialPrep == null) "إعداد تحضير درس جديد" else "تعديل خطة التحضير",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showMathKb = !showMathKb }) {
                            Icon(
                                imageVector = Icons.Default.Functions,
                                contentDescription = "لوحة الرياضيات",
                                tint = if (showMathKb) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("يومي", "أسبوعي").forEach { p ->
                            FilterChip(
                                selected = periodType == p,
                                onClick = { periodType = p },
                                label = { Text("تحضير $p") }
                            )
                        }
                    }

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
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان الدرس") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = unitName,
                            onValueChange = { unitName = it },
                            label = { Text("الوحدة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = periodNumber,
                            onValueChange = { periodNumber = it },
                            label = { Text("الحصة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lessonDate,
                            onValueChange = { lessonDate = it },
                            label = { Text("التاريخ") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = teachingAids,
                            onValueChange = { teachingAids = it },
                            label = { Text("الوسائل التعليمية") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = objectives,
                        onValueChange = { objectives = it },
                        label = { Text("الأهداف السلوكية") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focus = PrepFocus.OBJECTIVES }
                    )
                    OutlinedTextField(
                        value = warmUp,
                        onValueChange = { warmUp = it },
                        label = { Text("التمهيد والربط") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = presentation,
                        onValueChange = { presentation = it },
                        label = { Text("العرض والأنشطة الرياضية") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focus = PrepFocus.PRESENTATION }
                    )
                    OutlinedTextField(
                        value = evaluation,
                        onValueChange = { evaluation = it },
                        label = { Text("التقويم") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focus = PrepFocus.EVALUATION }
                    )
                    OutlinedTextField(
                        value = homework,
                        onValueChange = { homework = it },
                        label = { Text("الواجب المنزلي") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focus = PrepFocus.HOMEWORK }
                    )
                    OutlinedTextField(
                        value = teacherNotes,
                        onValueChange = { teacherNotes = it },
                        label = { Text("ملاحظات المعلم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = {
                                onSave(
                                    LessonPrepModel(
                                        id = initialPrep?.id ?: 0L,
                                        title = title.trim(),
                                        gradeLevel = grade,
                                        unitName = unitName.trim(),
                                        lessonDate = lessonDate.trim(),
                                        periodNumber = periodNumber.trim(),
                                        periodType = periodType,
                                        objectives = objectives.text.trim(),
                                        teachingAids = teachingAids.trim(),
                                        warmUp = warmUp.trim(),
                                        presentation = presentation.text.trim(),
                                        evaluation = evaluation.text.trim(),
                                        homework = homework.text.trim(),
                                        teacherNotes = teacherNotes.trim()
                                    )
                                )
                            },
                            enabled = title.isNotBlank(),
                            modifier = Modifier.weight(2f)
                        ) {
                            Text("حفظ خطة التحضير")
                        }
                    }
                }

                AnimatedVisibility(visible = showMathKb) {
                    ArabicMathKeyboard(
                        useEasternDigits = useEastern,
                        onToggleDigits = { useEastern = !useEastern },
                        onInsertToken = ::insertToken,
                        onBackspace = ::backspace,
                        onClose = { showMathKb = false }
                    )
                }
            }
        }
    }
}
