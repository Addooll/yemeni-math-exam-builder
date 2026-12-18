package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.DocKind
import com.example.ui.screens.A4EditorScreen
import com.example.ui.screens.AiGeneratorScreen
import com.example.ui.screens.QuestionBankScreen
import com.example.ui.screens.WorksheetsAndPrepScreen
import com.example.ui.theme.YemeniMathExamTheme
import com.example.viewmodel.MainViewModel

private enum class AppDestination(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    EDITOR("المحرر الحي", Icons.Default.EditNote, "nav_editor"),
    BANK("بنك الأسئلة", Icons.AutoMirrored.Filled.LibraryBooks, "nav_bank"),
    AI("التوليد السحابي", Icons.Default.AutoAwesome, "nav_ai"),
    PREP("الأوراق والتحضير", Icons.Default.Assignment, "nav_prep")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            YemeniMathExamTheme {
                YemeniMathExamApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YemeniMathExamApp(
    viewModel: MainViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf(AppDestination.EDITOR) }
    val activeDocument by viewModel.activeDocument.collectAsStateWithLifecycle()
    val savedDocuments by viewModel.savedDocuments.collectAsStateWithLifecycle()
    val bankQuestions by viewModel.bankQuestions.collectAsStateWithLifecycle()
    val lessonPreps by viewModel.lessonPreps.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val isOnline = remember(currentTab) { viewModel.isOnline() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    if (currentTab != AppDestination.EDITOR) {
        BackHandler {
            currentTab = AppDestination.EDITOR
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    title = {
                        Column {
                            Text(
                                text = "منشئ اختبار الرياضيات • النسخة اليمنية",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${activeDocument.header.gradeLevel.label} • ${activeDocument.docKind.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    },
                    actions = {
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                    contentDescription = if (isOnline) "متصل" else "وضع دون إنترنت",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isOnline) "متصل" else "بدون إنترنت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = currentTab == dest,
                                onClick = { currentTab = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        AppDestination.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = currentTab == dest,
                                onClick = { currentTab = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        AppDestination.EDITOR -> A4EditorScreen(
                            document = activeDocument,
                            savedDocuments = savedDocuments,
                            onSelectDocument = viewModel::selectDocument,
                            onCreateDocument = { kind -> viewModel.createNewDocument(kind, activeDocument.header.gradeLevel) },
                            onUpdateHeader = viewModel::updateHeader,
                            onUpsertQuestion = viewModel::upsertQuestionInActive,
                            onDeleteQuestion = viewModel::removeQuestionFromActive,
                            onMoveQuestion = viewModel::moveQuestion,
                            onNavigateToBank = { currentTab = AppDestination.BANK },
                            onNavigateToAi = { currentTab = AppDestination.AI },
                            onNotify = viewModel::showMessage
                        )

                        AppDestination.BANK -> QuestionBankScreen(
                            questions = bankQuestions,
                            useEasternDigits = activeDocument.header.useEasternDigits,
                            onInsertToExam = { entity ->
                                viewModel.addBankQuestionToActive(entity)
                            },
                            onToggleFavorite = viewModel::toggleBankFavorite,
                            onDeleteQuestion = viewModel::deleteBankQuestion,
                            onAddCustomQuestion = viewModel::addCustomQuestionToBank
                        )

                        AppDestination.AI -> AiGeneratorScreen(
                            aiState = aiState,
                            useEasternDigits = activeDocument.header.useEasternDigits,
                            onGenerateQuestions = viewModel::generateQuestionsWithAi,
                            onGenerateLessonPrep = viewModel::generateLessonPrepWithAi,
                            onInsertQuestionsToExam = { list, asWorksheet ->
                                viewModel.addAiQuestionsToActive(list, asWorksheet)
                                currentTab = AppDestination.EDITOR
                            },
                            onSaveQuestionsToBank = viewModel::saveAiQuestionsToBank,
                            onSaveLessonPrep = { prep ->
                                viewModel.saveLessonPrep(prep)
                                currentTab = AppDestination.PREP
                            },
                            onResetAiState = viewModel::resetAiState
                        )

                        AppDestination.PREP -> WorksheetsAndPrepScreen(
                            worksheets = savedDocuments.filter { it.docKind == DocKind.WORKSHEET },
                            lessonPreps = lessonPreps,
                            useEasternDigits = activeDocument.header.useEasternDigits,
                            onOpenWorksheetInEditor = { doc ->
                                viewModel.selectDocument(doc)
                                currentTab = AppDestination.EDITOR
                            },
                            onCreateNewWorksheet = {
                                viewModel.createNewDocument(DocKind.WORKSHEET, activeDocument.header.gradeLevel)
                                currentTab = AppDestination.EDITOR
                            },
                            onDeleteWorksheet = viewModel::deleteDocument,
                            onSaveLessonPrep = viewModel::saveLessonPrep,
                            onDeleteLessonPrep = viewModel::deleteLessonPrep,
                            onOpenAiPrep = { currentTab = AppDestination.AI },
                            onNotify = viewModel::showMessage
                        )
                    }
                }
            }
        }
    }
}
