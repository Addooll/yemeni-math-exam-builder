package com.example.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriPrintFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathTextRenderer(
    text: String,
    useEasternDigits: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF151E1B),
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily = AmiriPrintFontFamily
) {
    val segments = MathFormatter.parseSegments(text, useEasternDigits)

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.Start),
        verticalArrangement = Arrangement.Center
    ) {
        segments.forEach { segment ->
            when (segment) {
                is MathFormatter.MathSegment.PlainText -> {
                    val words = segment.text.split(" ")
                    words.forEachIndexed { idx, word ->
                        if (word.isNotEmpty()) {
                            Text(
                                text = if (idx < words.lastIndex) "$word " else word,
                                color = color,
                                fontSize = fontSize,
                                fontWeight = fontWeight,
                                fontFamily = fontFamily,
                                lineHeight = fontSize * 1.45f
                            )
                        }
                    }
                }

                is MathFormatter.MathSegment.Fraction -> {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier
                                .width(IntrinsicSize.Max)
                                .padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = segment.numerator,
                                color = color,
                                fontSize = fontSize * 0.85f,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily
                            )
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 1.dp),
                                thickness = 1.dp,
                                color = color
                            )
                            Text(
                                text = segment.denominator,
                                color = color,
                                fontSize = fontSize * 0.85f,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }

                is MathFormatter.MathSegment.Radical -> {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            if (segment.index != null) {
                                Text(
                                    text = segment.index,
                                    color = color,
                                    fontSize = fontSize * 0.65f,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontFamily,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(18.dp)
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val path = Path().apply {
                                        moveTo(0f, size.height * 0.58f)
                                        lineTo(size.width * 0.35f, size.height * 0.9f)
                                        lineTo(size.width * 0.95f, 1.dp.toPx())
                                    }
                                    drawPath(
                                        path = path,
                                        color = color,
                                        style = Stroke(
                                            width = 1.2.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                            Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                ) {
                                    drawLine(
                                        color = color,
                                        start = Offset(0f, 1.dp.toPx()),
                                        end = Offset(size.width, 1.dp.toPx()),
                                        strokeWidth = 1.2.dp.toPx()
                                    )
                                }
                                Text(
                                    text = segment.radicand,
                                    color = color,
                                    fontSize = fontSize * 0.92f,
                                    fontWeight = fontWeight,
                                    fontFamily = fontFamily,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }

                is MathFormatter.MathSegment.Superscript -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = segment.base,
                            color = color,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontFamily = fontFamily
                        )
                        Text(
                            text = segment.power,
                            color = color,
                            fontSize = fontSize * 0.68f,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            modifier = Modifier.padding(start = 1.dp)
                        )
                    }
                }
            }
        }
    }
}
