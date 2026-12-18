package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.math.MathFormatter
import com.example.math.MathTextRenderer
import com.example.model.DocKind
import com.example.model.ExamDocument
import com.example.model.ExamQuestionItem
import com.example.model.LogoMode
import com.example.model.PageBorderStyle
import com.example.model.QuestionType
import com.example.ui.theme.AmiriPrintFontFamily
import com.example.ui.theme.CairoFontFamily

data class NumberedExamQuestion(
    val number: Int,
    val question: ExamQuestionItem
)

fun paginateExamQuestions(questions: List<ExamQuestionItem>): List<List<NumberedExamQuestion>> {
    if (questions.isEmpty()) return listOf(emptyList())
    val pages = mutableListOf<List<NumberedExamQuestion>>()
    var currentPage = mutableListOf<NumberedExamQuestion>()
    var currentWeight = 0
    var pageCapacity = 16 // Page 1 has header so slightly less vertical budget

    questions.forEachIndexed { idx, q ->
        val weight = when (q.type) {
            QuestionType.MULTIPLE_CHOICE -> 4
            QuestionType.TRUE_FALSE -> 2
            QuestionType.FILL_BLANK -> 2
            QuestionType.ESSAY_PROBLEM -> 3 + q.workspaceLines.coerceIn(1, 5)
        }
        if (currentPage.isNotEmpty() && currentWeight + weight > pageCapacity) {
            pages.add(currentPage)
            currentPage = mutableListOf()
            currentWeight = 0
            pageCapacity = 22
        }
        currentPage.add(NumberedExamQuestion(idx + 1, q))
        currentWeight += weight
    }
    if (currentPage.isNotEmpty()) {
        pages.add(currentPage)
    }
    return pages
}

@Composable
fun A4LiveCanvas(
    document: ExamDocument,
    pageIndex: Int,
    totalPages: Int,
    pageQuestions: List<NumberedExamQuestion>,
    showAnswerKey: Boolean,
    showMarginGuides: Boolean,
    zoomScale: Float,
    onQuestionClick: (ExamQuestionItem) -> Unit,
    onHeaderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val header = document.header
    val eastern = header.useEasternDigits
    val paperInk = Color(0xFF141C19)
    val accentEmerald = Color(0xFF0F4C3A)
    val accentGold = Color(0xFFB5891B)

    val marginDp = remember(header.marginPreset) {
        (header.marginPreset.mm * 0.9f).dp
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val baseWidth = minOf(maxWidth, 560.dp)
        val scaledWidth = baseWidth * zoomScale

        Surface(
            modifier = Modifier
                .width(scaledWidth)
                .aspectRatio(210f / 297f)
                .testTag("a4_live_paper_surface"),
            color = Color.White,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(3.dp),
            border = BorderStroke(0.5.dp, Color(0xFFD5DCD8))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(marginDp)
                    .drawBehind {
                        if (showMarginGuides) {
                            drawRect(
                                color = Color(0x33205F6E),
                                style = Stroke(width = 0.8.dp.toPx())
                            )
                        }
                        when (header.borderStyle) {
                            PageBorderStyle.OFFICIAL_DOUBLE -> {
                                drawRect(
                                    color = paperInk,
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                                val inset = 3.5.dp.toPx()
                                drawRect(
                                    color = paperInk,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - inset * 2, size.height - inset * 2),
                                    style = Stroke(width = 0.7.dp.toPx())
                                )
                            }
                            PageBorderStyle.YEMENI_ORNATE -> {
                                drawRoundRect(
                                    color = accentEmerald,
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    style = Stroke(width = 1.8.dp.toPx())
                                )
                                val inset = 4.dp.toPx()
                                drawRoundRect(
                                    color = accentGold,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - inset * 2, size.height - inset * 2),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                            PageBorderStyle.SIMPLE_CLEAN -> {
                                drawRect(
                                    color = Color(0xFF475550),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                            PageBorderStyle.NONE -> Unit
                        }
                    }
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (pageIndex == 0) {
                        // Official Yemeni 3-column Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onHeaderClick)
                                .padding(bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = header.countryLine,
                                    fontFamily = AmiriPrintFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = paperInk
                                )
                                Text(
                                    text = header.ministryLine,
                                    fontFamily = AmiriPrintFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    color = paperInk
                                )
                                Text(
                                    text = header.governorate,
                                    fontFamily = AmiriPrintFontFamily,
                                    fontSize = 8.5.sp,
                                    color = Color(0xFF33413C)
                                )
                                Text(
                                    text = "${header.directorate} • ${header.schoolName}",
                                    fontFamily = AmiriPrintFontFamily,
                                    fontSize = 8.sp,
                                    color = Color(0xFF33413C),
                                    maxLines = 2
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .size(46.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (header.logoMode) {
                                    LogoMode.BUILT_IN_EMBLEM -> {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_yemen_school_emblem_1797599692654),
                                            contentDescription = "شعار المدرسة",
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    LogoMode.CUSTOM_IMAGE -> {
                                        if (!header.customLogoUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = header.customLogoUri,
                                                contentDescription = "شعار المدرسة المخصص",
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(6.dp)),
                                                contentScale = ContentScale.Fit
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_yemen_school_emblem_1797599692654),
                                                contentDescription = "شعار المدرسة",
                                                modifier = Modifier.size(44.dp)
                                            )
                                        }
                                    }
                                    LogoMode.NONE -> Unit
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                val marksShown = if (document.computedTotalMarks > 0) document.computedTotalMarks else header.totalMarks
                                Text(
                                    text = "المادة: ${header.subjectName}",
                                    fontFamily = AmiriPrintFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    color = paperInk
                                )
                                Text(
                                    text = header.gradeLevel.label,
                                    fontFamily = AmiriPrintFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = paperInk
                                )
                                Text(
                                    text = "الزمن: ${MathFormatter.formatDigits(header.examTime, eastern)}",
                                    fontFamily = AmiriPrintFontFamily,
                                    fontSize = 8.5.sp,
                                    color = Color(0xFF33413C)
                                )
                                Text(
                                    text = "الدرجة: ${MathFormatter.formatNumber(marksShown, eastern)} | ${MathFormatter.formatDigits(header.examDate, eastern)}",
                                    fontFamily = AmiriPrintFontFamily,
                                    fontSize = 8.sp,
                                    color = Color(0xFF33413C)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3F6F4), RoundedCornerShape(4.dp))
                                .border(0.8.dp, accentEmerald, RoundedCornerShape(4.dp))
                                .padding(vertical = 3.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${MathFormatter.formatDigits(header.documentTitle, eastern)} (${MathFormatter.formatDigits(header.academicYear, eastern)})",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = accentEmerald,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (header.showStudentInfoStrip) {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.7.dp, Color(0xFF8C9B95), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "اسم الطالب: ........................................",
                                    fontFamily = AmiriPrintFontFamily,
                                    fontSize = 8.5.sp,
                                    color = paperInk
                                )
                                Text(
                                    text = "الشعبة: ( ...... )",
                                    fontFamily = AmiriPrintFontFamily,
                                    fontSize = 8.5.sp,
                                    color = paperInk
                                )
                            }
                        }

                        if (document.instructions.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = MathFormatter.formatDigits(document.instructions, eastern),
                                fontFamily = AmiriPrintFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = Color(0xFF1F2D28)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            thickness = 0.8.dp,
                            color = Color(0xFF9EB0A8)
                        )
                    } else {
                        // Subsequent page mini-header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${header.documentTitle} - ${header.gradeLevel.label}",
                                fontFamily = AmiriPrintFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                color = accentEmerald
                            )
                            Text(
                                text = "تابع الأسئلة",
                                fontFamily = AmiriPrintFontFamily,
                                fontSize = 8.5.sp,
                                color = Color(0xFF55655E)
                            )
                        }
                        HorizontalDivider(thickness = 0.6.dp, color = Color(0xFFB8C4BF))
                        Spacer(Modifier.height(4.dp))
                    }

                    // Questions Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (pageQuestions.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "الورقة فارغة حالياً — أضف أسئلة من الأسفل أو من بنك الأسئلة أو بالتوليد السحابي",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 10.sp,
                                    color = Color(0xFF6B7B75),
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            pageQuestions.forEach { numbered ->
                                val q = numbered.question
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable { onQuestionClick(q) }
                                        .padding(vertical = 2.dp, horizontal = 3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = "س${MathFormatter.formatNumber(numbered.number, eastern)}: ",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = accentEmerald
                                            )
                                            MathTextRenderer(
                                                text = q.questionText,
                                                useEasternDigits = eastern,
                                                fontSize = 10.sp,
                                                color = paperInk,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Text(
                                            text = "(${MathFormatter.formatNumber(q.marks, eastern)} ${if (q.marks <= 2) "درجتان" else "درجات"})",
                                            fontFamily = AmiriPrintFontFamily,
                                            fontSize = 8.sp,
                                            color = Color(0xFF53635D),
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }

                                    if (q.options.isNotEmpty()) {
                                        val labels = listOf("أ", "ب", "جـ", "د")
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp, top = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            q.options.take(4).forEachIndexed { optIdx, opt ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = "(${labels.getOrElse(optIdx) { "${optIdx + 1}" }}) ",
                                                        fontFamily = AmiriPrintFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 8.5.sp,
                                                        color = paperInk
                                                    )
                                                    MathTextRenderer(
                                                        text = opt,
                                                        useEasternDigits = eastern,
                                                        fontSize = 8.5.sp,
                                                        color = paperInk
                                                    )
                                                }
                                            }
                                        }
                                    } else if (document.docKind == DocKind.WORKSHEET || q.type == QuestionType.ESSAY_PROBLEM) {
                                        Spacer(Modifier.height((q.workspaceLines.coerceIn(1, 4) * 9).dp))
                                    }

                                    if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 14.dp, top = 2.dp)
                                                .background(Color(0xFFE7F4EE), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "الإجابة: ",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.sp,
                                                color = accentEmerald
                                            )
                                            MathTextRenderer(
                                                text = q.modelAnswer,
                                                useEasternDigits = eastern,
                                                fontSize = 8.sp,
                                                color = accentEmerald
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Footer with automatic page numbering
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFBDC8C3))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (pageIndex == totalPages - 1) "انتهت الأسئلة مع تمنياتنا بالتوفيق • ${header.teacherName}" else "يتبع في الصفحة التالية...",
                            fontFamily = AmiriPrintFontFamily,
                            fontSize = 7.5.sp,
                            color = Color(0xFF4F5E58)
                        )
                        if (header.showPageNumbers) {
                            Text(
                                text = "صفحة ${MathFormatter.formatNumber(pageIndex + 1, eastern)} من ${MathFormatter.formatNumber(totalPages, eastern)}",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 7.5.sp,
                                color = accentEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}
