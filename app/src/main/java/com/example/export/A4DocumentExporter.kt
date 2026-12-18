package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.math.MathFormatter
import com.example.model.DocKind
import com.example.model.ExamDocument
import com.example.model.LessonPrepModel
import com.example.model.LogoMode
import com.example.model.PageBorderStyle
import com.example.model.QuestionType
import com.example.ui.components.paginateExamQuestions
import java.io.File
import java.io.FileOutputStream

object A4DocumentExporter {
    private const val A4_WIDTH_PT = 595
    private const val A4_HEIGHT_PT = 842
    private const val MM_TO_PT = 2.83465f

    private fun loadTypeface(context: Context, resId: Int): Typeface {
        return ResourcesCompat.getFont(context, resId) ?: Typeface.DEFAULT
    }

    private fun loadLogoBitmap(context: Context, document: ExamDocument): Bitmap? {
        return when (document.header.logoMode) {
            LogoMode.NONE -> null
            LogoMode.BUILT_IN_EMBLEM -> {
                BitmapFactory.decodeResource(context.resources, R.drawable.img_yemen_school_emblem_1797599692654)
            }
            LogoMode.CUSTOM_IMAGE -> {
                val uriStr = document.header.customLogoUri
                if (!uriStr.isNullOrBlank()) {
                    runCatching {
                        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                    }.getOrNull() ?: BitmapFactory.decodeResource(
                        context.resources,
                        R.drawable.img_yemen_school_emblem_1797599692654
                    )
                } else {
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_yemen_school_emblem_1797599692654)
                }
            }
        }
    }

    fun buildExamPdfDocument(
        context: Context,
        document: ExamDocument,
        includeAnswerKey: Boolean
    ): PdfDocument {
        val pdf = PdfDocument()
        val header = document.header
        val eastern = header.useEasternDigits
        val marginPt = header.marginPreset.mm * MM_TO_PT
        val innerPadding = 12f
        val contentLeft = marginPt + innerPadding
        val contentRight = A4_WIDTH_PT - marginPt - innerPadding
        val contentWidth = (contentRight - contentLeft).toInt()

        val cairoTypeface = loadTypeface(context, R.font.cairo)
        val amiriTypeface = loadTypeface(context, R.font.amiri)
        val logoBitmap = loadLogoBitmap(context, document)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9EB0A8")
            strokeWidth = 0.8f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        val boldTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            color = Color.parseColor("#0F4C3A")
            textSize = 11.5f
        }
        val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(amiriTypeface, Typeface.NORMAL)
            color = Color.parseColor("#141C19")
            textSize = 10f
        }
        val headerBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            color = Color.parseColor("#141C19")
            textSize = 10.5f
        }
        val qNumPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            color = Color.parseColor("#0F4C3A")
            textSize = 11f
        }
        val qBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = amiriTypeface
            color = Color.parseColor("#141C19")
            textSize = 11.5f
        }
        val answerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = amiriTypeface
            color = Color.parseColor("#0F4C3A")
            textSize = 10f
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = amiriTypeface
            color = Color.parseColor("#4F5E58")
            textSize = 9f
        }

        val pages = paginateExamQuestions(document.questions)
        val totalPages = pages.size.coerceAtLeast(1)

        pages.forEachIndexed { pageIdx, pageItems ->
            val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, pageIdx + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            // Draw page border
            val borderRect = RectF(marginPt, marginPt, A4_WIDTH_PT - marginPt, A4_HEIGHT_PT - marginPt)
            when (header.borderStyle) {
                PageBorderStyle.OFFICIAL_DOUBLE -> {
                    borderPaint.color = Color.parseColor("#141C19")
                    borderPaint.strokeWidth = 1.6f
                    canvas.drawRect(borderRect, borderPaint)
                    borderPaint.strokeWidth = 0.7f
                    canvas.drawRect(
                        RectF(borderRect.left + 4f, borderRect.top + 4f, borderRect.right - 4f, borderRect.bottom - 4f),
                        borderPaint
                    )
                }
                PageBorderStyle.YEMENI_ORNATE -> {
                    borderPaint.color = Color.parseColor("#0F4C3A")
                    borderPaint.strokeWidth = 1.8f
                    canvas.drawRoundRect(borderRect, 8f, 8f, borderPaint)
                    borderPaint.color = Color.parseColor("#B5891B")
                    borderPaint.strokeWidth = 1f
                    canvas.drawRoundRect(
                        RectF(borderRect.left + 4.5f, borderRect.top + 4.5f, borderRect.right - 4.5f, borderRect.bottom - 4.5f),
                        6f,
                        6f,
                        borderPaint
                    )
                }
                PageBorderStyle.SIMPLE_CLEAN -> {
                    borderPaint.color = Color.parseColor("#475550")
                    borderPaint.strokeWidth = 1f
                    canvas.drawRect(borderRect, borderPaint)
                }
                PageBorderStyle.NONE -> Unit
            }

            var y = marginPt + innerPadding

            if (pageIdx == 0) {
                // Right block (RTL start)
                val rightColText = buildString {
                    appendLine(header.countryLine)
                    appendLine(header.ministryLine)
                    appendLine(header.governorate)
                    append("${header.directorate} - ${header.schoolName}")
                }
                val colWidth = (contentWidth * 0.37f).toInt()
                val rightLayout = StaticLayout.Builder.obtain(
                    rightColText, 0, rightColText.length, headerBoldPaint, colWidth
                ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(1f, 1.1f).build()

                canvas.save()
                canvas.translate(contentRight - colWidth, y)
                rightLayout.draw(canvas)
                canvas.restore()

                // Center logo
                val logoSize = 48f
                if (logoBitmap != null) {
                    val logoLeft = (A4_WIDTH_PT - logoSize) / 2f
                    val dest = RectF(logoLeft, y + 2f, logoLeft + logoSize, y + 2f + logoSize)
                    canvas.drawBitmap(logoBitmap, null, dest, null)
                }

                // Left block (RTL end)
                val totalMarks = if (document.computedTotalMarks > 0) document.computedTotalMarks else header.totalMarks
                val leftColText = MathFormatter.formatDigits(
                    buildString {
                        appendLine("المادة: ${header.subjectName}")
                        appendLine(header.gradeLevel.label)
                        appendLine("الزمن: ${header.examTime}")
                        append("الدرجة: $totalMarks | ${header.examDate}")
                    },
                    eastern
                )
                val leftLayout = StaticLayout.Builder.obtain(
                    leftColText, 0, leftColText.length, headerTextPaint, colWidth
                ).setAlignment(Layout.Alignment.ALIGN_OPPOSITE).setLineSpacing(1f, 1.1f).build()

                canvas.save()
                canvas.translate(contentLeft, y)
                leftLayout.draw(canvas)
                canvas.restore()

                y += maxOf(rightLayout.height.toFloat(), leftLayout.height.toFloat(), logoSize) + 8f

                // Title banner
                val bannerTitle = MathFormatter.formatDigits(
                    "${header.documentTitle} (${header.academicYear})",
                    eastern
                )
                val bannerRect = RectF(contentLeft, y, contentRight, y + 24f)
                fillPaint.color = Color.parseColor("#F3F6F4")
                canvas.drawRoundRect(bannerRect, 4f, 4f, fillPaint)
                borderPaint.color = Color.parseColor("#0F4C3A")
                borderPaint.strokeWidth = 0.9f
                canvas.drawRoundRect(bannerRect, 4f, 4f, borderPaint)

                val bannerLayout = StaticLayout.Builder.obtain(
                    bannerTitle, 0, bannerTitle.length, boldTitlePaint, contentWidth - 16
                ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
                canvas.save()
                canvas.translate(contentLeft + 8f, y + 4f)
                bannerLayout.draw(canvas)
                canvas.restore()
                y += 30f

                if (header.showStudentInfoStrip) {
                    val stripRect = RectF(contentLeft, y, contentRight, y + 20f)
                    borderPaint.color = Color.parseColor("#8C9B95")
                    borderPaint.strokeWidth = 0.7f
                    canvas.drawRoundRect(stripRect, 3f, 3f, borderPaint)
                    val stripText = "اسم الطالب: ............................................................     الشعبة: ( ........ )"
                    val stripLayout = StaticLayout.Builder.obtain(
                        stripText, 0, stripText.length, headerTextPaint, contentWidth - 16
                    ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
                    canvas.save()
                    canvas.translate(contentLeft + 8f, y + 3f)
                    stripLayout.draw(canvas)
                    canvas.restore()
                    y += 26f
                }

                if (document.instructions.isNotBlank()) {
                    val instText = MathFormatter.formatDigits(document.instructions, eastern)
                    val instLayout = StaticLayout.Builder.obtain(
                        instText, 0, instText.length, headerBoldPaint, contentWidth
                    ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
                    canvas.save()
                    canvas.translate(contentLeft, y)
                    instLayout.draw(canvas)
                    canvas.restore()
                    y += instLayout.height + 6f
                }

                canvas.drawLine(contentLeft, y, contentRight, y, linePaint)
                y += 10f
            } else {
                val contTitle = "${header.documentTitle} - ${header.gradeLevel.label} (تابع)"
                val contLayout = StaticLayout.Builder.obtain(
                    contTitle, 0, contTitle.length, qNumPaint, contentWidth
                ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
                canvas.save()
                canvas.translate(contentLeft, y)
                contLayout.draw(canvas)
                canvas.restore()
                y += contLayout.height + 4f
                canvas.drawLine(contentLeft, y, contentRight, y, linePaint)
                y += 10f
            }

            val footerY = A4_HEIGHT_PT - marginPt - innerPadding - 14f

            for (numbered in pageItems) {
                if (y > footerY - 30f) break
                val q = numbered.question
                val qPrefix = "س${MathFormatter.formatNumber(numbered.number, eastern)}: "
                val qText = MathFormatter.toPlainPrintableText(q.questionText, eastern)
                val marksText = "(${MathFormatter.formatNumber(q.marks, eastern)} ${if (q.marks <= 2) "درجتان" else "درجات"})"
                val fullQ = "$qPrefix$qText   $marksText"

                val qLayout = StaticLayout.Builder.obtain(
                    fullQ, 0, fullQ.length, qBodyPaint, contentWidth
                ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(2f, 1.15f).build()

                canvas.save()
                canvas.translate(contentLeft, y)
                qLayout.draw(canvas)
                canvas.restore()
                y += qLayout.height + 4f

                if (q.options.isNotEmpty()) {
                    val labels = listOf("أ", "ب", "جـ", "د")
                    val optsLine = q.options.take(4).mapIndexed { idx, opt ->
                        "(${labels.getOrElse(idx) { "${idx + 1}" }}) ${MathFormatter.toPlainPrintableText(opt, eastern)}"
                    }.joinToString("     ")
                    val optLayout = StaticLayout.Builder.obtain(
                        optsLine, 0, optsLine.length, headerTextPaint, contentWidth - 16
                    ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
                    canvas.save()
                    canvas.translate(contentLeft + 8f, y)
                    optLayout.draw(canvas)
                    canvas.restore()
                    y += optLayout.height + 6f
                } else if (document.docKind == DocKind.WORKSHEET || q.type == QuestionType.ESSAY_PROBLEM) {
                    y += (q.workspaceLines.coerceIn(1, 4) * 14f)
                }

                if (includeAnswerKey && q.modelAnswer.isNotBlank()) {
                    val ansStr = "الإجابة النموذجية: ${MathFormatter.toPlainPrintableText(q.modelAnswer, eastern)}"
                    val ansLayout = StaticLayout.Builder.obtain(
                        ansStr, 0, ansStr.length, answerPaint, contentWidth - 20
                    ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
                    fillPaint.color = Color.parseColor("#E7F4EE")
                    canvas.drawRoundRect(
                        RectF(contentLeft + 10f, y, contentRight - 10f, y + ansLayout.height + 6f),
                        3f, 3f, fillPaint
                    )
                    canvas.save()
                    canvas.translate(contentLeft + 14f, y + 3f)
                    ansLayout.draw(canvas)
                    canvas.restore()
                    y += ansLayout.height + 10f
                } else {
                    y += 6f
                }
            }

            // Footer
            canvas.drawLine(contentLeft, footerY - 4f, contentRight, footerY - 4f, linePaint)
            val leftFooter = if (pageIdx == totalPages - 1) {
                "انتهت الأسئلة مع تمنياتنا بالتوفيق • ${header.teacherName}"
            } else {
                "يتبع في الصفحة التالية..."
            }
            val rightFooter = if (header.showPageNumbers) {
                "صفحة ${MathFormatter.formatNumber(pageIdx + 1, eastern)} من ${MathFormatter.formatNumber(totalPages, eastern)}"
            } else ""

            val fLeftLayout = StaticLayout.Builder.obtain(
                leftFooter, 0, leftFooter.length, footerPaint, (contentWidth * 0.7f).toInt()
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
            canvas.save()
            canvas.translate(contentRight - (contentWidth * 0.7f), footerY)
            fLeftLayout.draw(canvas)
            canvas.restore()

            if (rightFooter.isNotEmpty()) {
                val fRightLayout = StaticLayout.Builder.obtain(
                    rightFooter, 0, rightFooter.length, footerPaint, (contentWidth * 0.3f).toInt()
                ).setAlignment(Layout.Alignment.ALIGN_OPPOSITE).build()
                canvas.save()
                canvas.translate(contentLeft, footerY)
                fRightLayout.draw(canvas)
                canvas.restore()
            }

            pdf.finishPage(page)
        }
        return pdf
    }

    fun buildLessonPrepPdfDocument(context: Context, prep: LessonPrepModel, useEasternDigits: Boolean): PdfDocument {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val margin = 36f
        val contentWidth = (A4_WIDTH_PT - margin * 2).toInt()
        val cairo = loadTypeface(context, R.font.cairo)
        val amiri = loadTypeface(context, R.font.amiri)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#0F4C3A")
            strokeWidth = 1.6f
        }
        canvas.drawRect(RectF(margin, margin, A4_WIDTH_PT - margin, A4_HEIGHT_PT - margin), borderPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            color = Color.parseColor("#0F4C3A")
            textSize = 13f
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            color = Color.parseColor("#141C19")
            textSize = 10.5f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = amiri
            color = Color.parseColor("#141C19")
            textSize = 10.5f
        }

        var y = margin + 14f
        val topHeading = MathFormatter.formatDigits(
            "دفتر تحضير دروس الرياضيات (${prep.periodType}) - ${prep.gradeLevel.label}\n${prep.title}",
            useEasternDigits
        )
        val headLayout = StaticLayout.Builder.obtain(
            topHeading, 0, topHeading.length, titlePaint, contentWidth - 24
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        canvas.save()
        canvas.translate(margin + 12f, y)
        headLayout.draw(canvas)
        canvas.restore()
        y += headLayout.height + 10f

        val metaLine = MathFormatter.formatDigits(
            "الوحدة: ${prep.unitName}  |  التاريخ: ${prep.lessonDate}  |  الحصة: ${prep.periodNumber}",
            useEasternDigits
        )
        val metaLayout = StaticLayout.Builder.obtain(
            metaLine, 0, metaLine.length, bodyPaint, contentWidth - 24
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        canvas.save()
        canvas.translate(margin + 12f, y)
        metaLayout.draw(canvas)
        canvas.restore()
        y += metaLayout.height + 12f

        val sections = listOf(
            "الأهداف السلوكية:" to prep.objectives,
            "الوسائل التعليمية:" to prep.teachingAids,
            "التمهيد والربط:" to prep.warmUp,
            "العرض والأنشطة:" to prep.presentation,
            "التقويم:" to prep.evaluation,
            "الواجب المنزلي:" to prep.homework,
            "ملاحظات المعلم:" to prep.teacherNotes
        ).filter { it.second.isNotBlank() }

        for ((label, content) in sections) {
            if (y > A4_HEIGHT_PT - margin - 40f) break
            val secLayout = StaticLayout.Builder.obtain(
                label, 0, label.length, sectionTitlePaint, contentWidth - 28
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
            canvas.save()
            canvas.translate(margin + 14f, y)
            secLayout.draw(canvas)
            canvas.restore()
            y += secLayout.height + 2f

            val formattedContent = MathFormatter.toPlainPrintableText(content, useEasternDigits)
            val bodyLayout = StaticLayout.Builder.obtain(
                formattedContent, 0, formattedContent.length, bodyPaint, contentWidth - 34
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(1.5f, 1.1f).build()
            canvas.save()
            canvas.translate(margin + 17f, y)
            bodyLayout.draw(canvas)
            canvas.restore()
            y += bodyLayout.height + 8f
        }

        pdf.finishPage(page)
        return pdf
    }

    fun exportExamToPdfFile(
        context: Context,
        document: ExamDocument,
        includeAnswerKey: Boolean
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "${document.header.documentTitle.take(24).replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val outFile = File(dir, fileName)
        val pdf = buildExamPdfDocument(context, document, includeAnswerKey)
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    fun exportPrepToPdfFile(context: Context, prep: LessonPrepModel, useEasternDigits: Boolean): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "تحضير_${prep.title.take(20).replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val outFile = File(dir, fileName)
        val pdf = buildLessonPrepPdfDocument(context, prep, useEasternDigits)
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    fun buildExamWordHtml(document: ExamDocument, includeAnswerKey: Boolean): String {
        val h = document.header
        val eastern = h.useEasternDigits
        val totalMarks = if (document.computedTotalMarks > 0) document.computedTotalMarks else h.totalMarks
        val borderCss = when (h.borderStyle) {
            PageBorderStyle.OFFICIAL_DOUBLE -> "4px double #141C19"
            PageBorderStyle.YEMENI_ORNATE -> "3px solid #0F4C3A"
            PageBorderStyle.SIMPLE_CLEAN -> "1.5px solid #475550"
            PageBorderStyle.NONE -> "none"
        }

        fun formatRichHtml(raw: String): String {
            val segments = MathFormatter.parseSegments(raw, eastern)
            return segments.joinToString(" ") { seg ->
                when (seg) {
                    is MathFormatter.MathSegment.PlainText -> seg.text
                    is MathFormatter.MathSegment.Fraction ->
                        "<span style='display:inline-block;text-align:center;vertical-align:middle;font-size:88%;margin:0 3px;'>" +
                            "<span style='display:block;border-bottom:1px solid #000;padding:0 3px;'>${seg.numerator}</span>" +
                            "<span style='display:block;padding:0 3px;'>${seg.denominator}</span></span>"
                    is MathFormatter.MathSegment.Radical -> {
                        val idx = seg.index?.let { "<sup>$it</sup>" } ?: ""
                        "$idx√(<span style='text-decoration:overline;'>${seg.radicand}</span>)"
                    }
                    is MathFormatter.MathSegment.Superscript -> "${seg.base}<sup>${seg.power}</sup>"
                }
            }
        }

        val questionsHtml = document.questions.mapIndexed { idx, q ->
            val qNum = MathFormatter.formatNumber(idx + 1, eastern)
            val marks = MathFormatter.formatNumber(q.marks, eastern)
            val optsHtml = if (q.options.isNotEmpty()) {
                val labels = listOf("أ", "ب", "جـ", "د")
                "<div style='margin:4px 18px;'>" + q.options.take(4).mapIndexed { oIdx, opt ->
                    "<span style='margin-left:18px;'>(${labels.getOrElse(oIdx) { "${oIdx + 1}" }}) ${formatRichHtml(opt)}</span>"
                }.joinToString("") + "</div>"
            } else ""
            val ansHtml = if (includeAnswerKey && q.modelAnswer.isNotBlank()) {
                "<div style='background:#E7F4EE;color:#0F4C3A;padding:4px 8px;margin:4px 18px;border-radius:4px;'>" +
                    "<b>الإجابة:</b> ${formatRichHtml(q.modelAnswer)}</div>"
            } else ""

            "<div style='margin-bottom:12px;'>" +
                "<div style='display:flex;justify-content:space-between;'>" +
                "<b>س$qNum:</b> ${formatRichHtml(q.questionText)} " +
                "<span style='float:left;color:#444;'>($marks درجات)</span>" +
                "</div>$optsHtml$ansHtml</div>"
        }.joinToString("\n")

        return """
            <html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' dir='rtl' lang='ar'>
            <head>
              <meta charset='utf-8'/>
              <style>
                @page { size: A4; margin: ${h.marginPreset.mm}mm; }
                body { font-family: 'Amiri', 'Traditional Arabic', 'Arial', sans-serif; direction: rtl; color: #141C19; }
                .frame { border: $borderCss; padding: 14px; }
                table.header { width: 100%; border-collapse: collapse; margin-bottom: 8px; }
                .banner { background: #F3F6F4; border: 1px solid #0F4C3A; text-align: center; padding: 6px; font-weight: bold; color: #0F4C3A; margin: 6px 0; }
              </style>
            </head>
            <body>
              <div class='frame'>
                <table class='header'>
                  <tr>
                    <td style='width:38%;vertical-align:top;'>
                      <b>${h.countryLine}</b><br/>
                      <b>${h.ministryLine}</b><br/>
                      ${h.governorate}<br/>
                      ${h.directorate} - ${h.schoolName}
                    </td>
                    <td style='width:24%;text-align:center;vertical-align:middle;'>
                      <b>الجمهورية اليمنية</b>
                    </td>
                    <td style='width:38%;text-align:left;vertical-align:top;'>
                      <b>المادة:</b> ${h.subjectName}<br/>
                      <b>الصف:</b> ${h.gradeLevel.label}<br/>
                      <b>الزمن:</b> ${MathFormatter.formatDigits(h.examTime, eastern)}<br/>
                      <b>الدرجة:</b> ${MathFormatter.formatNumber(totalMarks, eastern)} | ${MathFormatter.formatDigits(h.examDate, eastern)}
                    </td>
                  </tr>
                </table>
                <div class='banner'>${MathFormatter.formatDigits(h.documentTitle, eastern)} (${MathFormatter.formatDigits(h.academicYear, eastern)})</div>
                ${if (h.showStudentInfoStrip) "<div style='border:1px solid #888;padding:5px;margin-bottom:8px;'>اسم الطالب: ........................................... &nbsp;&nbsp;&nbsp; الشعبة: ( ...... )</div>" else ""}
                <p><b>${MathFormatter.formatDigits(document.instructions, eastern)}</b></p>
                <hr/>
                $questionsHtml
                <hr/>
                <div style='text-align:center;font-size:12px;color:#555;'>انتهت الأسئلة مع تمنياتنا بالتوفيق • ${h.teacherName}</div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun exportExamToWordFile(
        context: Context,
        document: ExamDocument,
        includeAnswerKey: Boolean
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "${document.header.documentTitle.take(24).replace(" ", "_")}_${System.currentTimeMillis()}.doc"
        val outFile = File(dir, fileName)
        outFile.writeText(buildExamWordHtml(document, includeAnswerKey), Charsets.UTF_8)
        return outFile
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    }

    fun printExamDocument(
        context: Context,
        document: ExamDocument,
        includeAnswerKey: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "${document.header.documentTitle} - ${document.header.gradeLevel.label}"
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val pageCount = paginateExamQuestions(document.questions).size.coerceAtLeast(1)
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pageCount)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    val pdf = buildExamPdfDocument(context, document, includeAnswerKey)
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    pdf.close()
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(jobName, adapter, attrs)
    }
}
