package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BorderStyle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.export.A4DocumentExporter
import com.example.math.MathFormatter
import com.example.model.DocKind
import com.example.model.ExamDocument
import com.example.model.ExamQuestionItem
import com.example.ui.components.A4LiveCanvas
import com.example.ui.components.HeaderConfigSheet
import com.example.ui.components.QuestionEditorDialog
import com.example.ui.components.paginateExamQuestions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun A4EditorScreen(
    document: ExamDocument,
    savedDocuments: List<ExamDocument>,
    onSelectDocument: (ExamDocument) -> Unit,
    onCreateDocument: (DocKind) -> Unit,
    onUpdateHeader: (com.example.model.ExamHeaderConfig, String) -> Unit,
    onUpsertQuestion: (ExamQuestionItem) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onMoveQuestion: (Int, Int) -> Unit,
    onNavigateToBank: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var activePage by remember { mutableIntStateOf(0) }
    var showAnswerKey by remember { mutableStateOf(false) }
    var showMarginGuides by remember { mutableStateOf(false) }
    var showHeaderSheet by remember { mutableStateOf(false) }
    var showDocsSheet by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<ExamQuestionItem?>(null) }
    var showNewQuestionDialog by remember { mutableStateOf(false) }

    val pages = remember(document.questions) { paginateExamQuestions(document.questions) }
    val safePageIdx = activePage.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
    val eastern = document.header.useEasternDigits

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewQuestionDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_question")
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة سؤال بالمحرر")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Studio Action Strip
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showDocsSheet = true },
                            modifier = Modifier.testTag("btn_saved_docs")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("المستندات (${MathFormatter.formatNumber(savedDocuments.size, eastern)})")
                        }

                        OutlinedButton(
                            onClick = { showHeaderSheet = true },
                            modifier = Modifier.testTag("btn_header_config")
                        ) {
                            Icon(Icons.Default.BorderStyle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("الترويسة والإطار")
                        }

                        FilterChip(
                            selected = showAnswerKey,
                            onClick = { showAnswerKey = !showAnswerKey },
                            leadingIcon = {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(if (showAnswerKey) "نموذج الإجابة" else "نسخة الطالب") },
                            modifier = Modifier.testTag("chip_answer_key")
                        )

                        FilterChip(
                            selected = showMarginGuides,
                            onClick = { showMarginGuides = !showMarginGuides },
                            leadingIcon = {
                                Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("دليل الهوامش") }
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    // Export & Print Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    val pdfFile = A4DocumentExporter.exportExamToPdfFile(context, document, showAnswerKey)
                                    A4DocumentExporter.shareExportedFile(context, pdfFile, "application/pdf", "مشاركة أو حفظ PDF")
                                }.onFailure {
                                    onNotify("تعذر تصدير PDF: ${it.localizedMessage}")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_export_pdf")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تصدير PDF")
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val docFile = A4DocumentExporter.exportExamToWordFile(context, document, showAnswerKey)
                                    A4DocumentExporter.shareExportedFile(context, docFile, "application/msword", "مشاركة ملف Word")
                                }.onFailure {
                                    onNotify("تعذر تصدير Word: ${it.localizedMessage}")
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_export_word")
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تصدير Word")
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    A4DocumentExporter.printExamDocument(context, document, showAnswerKey)
                                }.onFailure {
                                    onNotify("تعذر تشغيل الطباعة: ${it.localizedMessage}")
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_print")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("طباعة")
                        }

                        IconButton(onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.7f) }) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "تصغير الورقة")
                        }
                        Text(
                            text = "${(zoomScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.35f) }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "تكبير الورقة")
                        }
                    }
                }
            }

            // Main scrollable A4 canvas + quick question reorder strip
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Multi-page switcher
                if (pages.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        pages.indices.forEach { idx ->
                            FilterChip(
                                selected = safePageIdx == idx,
                                onClick = { activePage = idx },
                                label = { Text("صفحة ${MathFormatter.formatNumber(idx + 1, eastern)}") }
                            )
                        }
                    }
                }

                // Live A4 Paper
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    A4LiveCanvas(
                        document = document,
                        pageIndex = safePageIdx,
                        totalPages = pages.size,
                        pageQuestions = pages.getOrElse(safePageIdx) { emptyList() },
                        showAnswerKey = showAnswerKey,
                        showMarginGuides = showMarginGuides,
                        zoomScale = zoomScale,
                        onQuestionClick = { editingQuestion = it },
                        onHeaderClick = { showHeaderSheet = true }
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Quick shortcuts to Bank & AI + Question order list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateToBank,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إدراج من البنك")
                    }
                    Button(
                        onClick = onNavigateToAi,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("توليد سحابي")
                    }
                }

                if (document.questions.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "ترتيب وتعديل الأسئلة (${MathFormatter.formatNumber(document.questions.size, eastern)}):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(document.questions, key = { _, item -> item.id }) { idx, q ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.width(230.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "س${MathFormatter.formatNumber(idx + 1, eastern)} • ${q.type.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${MathFormatter.formatNumber(q.marks, eastern)} د",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = MathFormatter.toPlainPrintableText(q.questionText, eastern),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = { onMoveQuestion(idx, -1) }, enabled = idx > 0) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = "تقديم")
                                        }
                                        IconButton(
                                            onClick = { onMoveQuestion(idx, 1) },
                                            enabled = idx < document.questions.lastIndex
                                        ) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = "تأخير")
                                        }
                                        IconButton(onClick = { editingQuestion = q }) {
                                            Icon(Icons.Default.Edit, contentDescription = "تعديل")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(80.dp))
            }
        }
    }

    if (showHeaderSheet) {
        HeaderConfigSheet(
            currentHeader = document.header,
            instructions = document.instructions,
            onDismiss = { showHeaderSheet = false },
            onSave = { updatedHeader, updatedInst ->
                onUpdateHeader(updatedHeader, updatedInst)
                showHeaderSheet = false
            }
        )
    }

    if (showNewQuestionDialog) {
        QuestionEditorDialog(
            initialQuestion = null,
            initialUseEastern = eastern,
            onDismiss = { showNewQuestionDialog = false },
            onSave = { item ->
                onUpsertQuestion(item)
                showNewQuestionDialog = false
            }
        )
    }

    editingQuestion?.let { qToEdit ->
        QuestionEditorDialog(
            initialQuestion = qToEdit,
            initialUseEastern = eastern,
            onDismiss = { editingQuestion = null },
            onSave = { updated ->
                onUpsertQuestion(updated)
                editingQuestion = null
            },
            onDelete = {
                onDeleteQuestion(qToEdit.id)
                editingQuestion = null
            }
        )
    }

    if (showDocsSheet) {
        ModalBottomSheet(onDismissRequest = { showDocsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "المستندات المحفوظة (بدون إنترنت)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onCreateDocument(DocKind.EXAM)
                            showDocsSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("اختبار جديد")
                    }
                    OutlinedButton(
                        onClick = {
                            onCreateDocument(DocKind.WORKSHEET)
                            showDocsSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ورقة عمل جديدة")
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(280.dp)
                ) {
                    itemsIndexed(savedDocuments, key = { _, doc -> doc.id }) { _, doc ->
                        Card(
                            onClick = {
                                onSelectDocument(doc)
                                showDocsSheet = false
                            },
                            colors = CardDefaults.cardColors(
                                containerColor = if (doc.id == document.id) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = doc.header.documentTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${doc.docKind.label} • ${doc.header.gradeLevel.label} • ${doc.questions.size} أسئلة",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (doc.id == document.id) {
                                    TextButton(onClick = { showDocsSheet = false }) {
                                        Text("نشط")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
