package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class MathKeyTab(val title: String) {
    DIGITS("أرقام وعمليات"),
    FRACTIONS_ROOTS("جذور وكسور"),
    RATIOS_SETS("نسب وهندسة"),
    ARABIC_VARS("متغيرات عربية")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArabicMathKeyboard(
    useEasternDigits: Boolean,
    onToggleDigits: () -> Unit,
    onInsertToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showFractionDialog by remember { mutableStateOf(false) }

    val digitsKeys = remember(useEasternDigits) {
        if (useEasternDigits) {
            listOf("٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "+", "-", "×", "÷", "=", "(", ")", "،", ".")
        } else {
            listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "+", "-", "×", "÷", "=", "(", ")", ",", ".")
        }
    }

    val fractionsRootsKeys = remember(useEasternDigits) {
        val sampleRad = if (useEasternDigits) "√(٢)" else "√(2)"
        listOf(
            "كسر {أ/ب}",
            "√( )",
            "∛( )",
            sampleRad,
            "²",
            "³",
            "⁴",
            "ⁿ",
            "⁻¹",
            "^",
            "⁄",
            "|",
            "±",
            "≈",
            "≠"
        )
    }

    val ratiosGeometryKeys = listOf(
        "٪", ":", "∝", "≤", "≥", "∠", "△", "□", "○", "°",
        "⊥", "∥", "≅", "∼", "∈", "∉", "⊂", "∪", "∩", "∅",
        "∞", "∑", "∫", "Δ", "π", "θ", "⇐", "⇔"
    )

    val arabicVarKeys = listOf(
        "س", "ص", "ع", "ن", "م", "ل", "ك", "هـ", "أ", "ب", "جـ", "د",
        "جا(", "جتا(", "ظا(", "لو(", "نهـا(", "د(", "د'(", "ح", "ط", "ق"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("arabic_math_keyboard"),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 4.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Functions,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "لوحة الرياضيات العربية RTL",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = useEasternDigits,
                        onClick = onToggleDigits,
                        label = {
                            Text(
                                text = if (useEasternDigits) "أرقام: ٠-٩" else "أرقام: 0-9",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("toggle_digits_chip")
                    )
                    IconButton(
                        onClick = onBackspace,
                        modifier = Modifier.testTag("math_keyboard_backspace")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "حذف رمز"
                        )
                    }
                    if (onClose != null) {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق لوحة الرياضيات"
                            )
                        }
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                MathKeyTab.entries.forEachIndexed { index, tab ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val activeKeys = when (MathKeyTab.entries[selectedTab]) {
                MathKeyTab.DIGITS -> digitsKeys
                MathKeyTab.FRACTIONS_ROOTS -> fractionsRootsKeys
                MathKeyTab.RATIOS_SETS -> ratiosGeometryKeys
                MathKeyTab.ARABIC_VARS -> arabicVarKeys
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeKeys.forEach { keyLabel ->
                    val isFractionBuilder = keyLabel == "كسر {أ/ب}"
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isFractionBuilder) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (isFractionBuilder) {
                                    showFractionDialog = true
                                } else {
                                    val token = if (keyLabel == "√( )") "√()" else if (keyLabel == "∛( )") "∛()" else keyLabel
                                    onInsertToken(token)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = keyLabel,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFractionBuilder) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showFractionDialog) {
        var numerator by remember { mutableStateOf("") }
        var denominator by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showFractionDialog = false },
            title = { Text("إنشاء كسر عمودي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = numerator,
                        onValueChange = { numerator = it },
                        label = { Text("البسط (مثال: ٣ أو س+١)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = denominator,
                        onValueChange = { denominator = it },
                        label = { Text("المقام (مثال: ٤ أو س-٢)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val n = numerator.ifBlank { "أ" }
                        val d = denominator.ifBlank { "ب" }
                        onInsertToken("{$n/$d}")
                        showFractionDialog = false
                    }
                ) {
                    Text("إدراج الكسر")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFractionDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

fun insertTokenAtSelection(current: TextFieldValue, token: String): TextFieldValue {
    val start = current.selection.min.coerceIn(0, current.text.length)
    val end = current.selection.max.coerceIn(0, current.text.length)
    val newText = buildString {
        append(current.text.substring(0, start))
        append(token)
        append(current.text.substring(end))
    }
    val cursorOffset = if (token.endsWith("()")) start + token.length - 1 else start + token.length
    return TextFieldValue(
        text = newText,
        selection = TextRange(cursorOffset)
    )
}

fun deleteAtSelection(current: TextFieldValue): TextFieldValue {
    val start = current.selection.min.coerceIn(0, current.text.length)
    val end = current.selection.max.coerceIn(0, current.text.length)
    if (start == 0 && end == 0) return current
    val newText: String
    val newCursor: Int
    if (start != end) {
        newText = current.text.removeRange(start, end)
        newCursor = start
    } else {
        newText = current.text.removeRange(start - 1, start)
        newCursor = start - 1
    }
    return TextFieldValue(text = newText, selection = TextRange(newCursor))
}
