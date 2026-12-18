package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamHeaderConfig
import com.example.model.GradeLevel
import com.example.model.LogoMode
import com.example.model.MarginPreset
import com.example.model.PageBorderStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HeaderConfigSheet(
    currentHeader: ExamHeaderConfig,
    instructions: String,
    onDismiss: () -> Unit,
    onSave: (ExamHeaderConfig, String) -> Unit
) {
    var draft by remember(currentHeader) { mutableStateOf(currentHeader) }
    var draftInstructions by remember(instructions) { mutableStateOf(instructions) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            draft = draft.copy(
                logoMode = LogoMode.CUSTOM_IMAGE,
                customLogoUri = uri.toString()
            )
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "تخصيص الترويسة والإطار والهوامش (A4)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = draft.documentTitle,
                onValueChange = { draft = draft.copy(documentTitle = it) },
                label = { Text("عنوان الاختبار / الورقة") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft.governorate,
                    onValueChange = { draft = draft.copy(governorate = it) },
                    label = { Text("المحافظة / مكتب التربية") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.directorate,
                    onValueChange = { draft = draft.copy(directorate = it) },
                    label = { Text("المديرية") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft.schoolName,
                    onValueChange = { draft = draft.copy(schoolName = it) },
                    label = { Text("اسم المدرسة") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.teacherName,
                    onValueChange = { draft = draft.copy(teacherName = it) },
                    label = { Text("اسم المعلم") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft.examTime,
                    onValueChange = { draft = draft.copy(examTime = it) },
                    label = { Text("الزمن") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.examDate,
                    onValueChange = { draft = draft.copy(examDate = it) },
                    label = { Text("التاريخ") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = draftInstructions,
                onValueChange = { draftInstructions = it },
                label = { Text("تعليمات الاختبار") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Text("الصف الدراسي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GradeLevel.entries.forEach { grade ->
                    FilterChip(
                        selected = draft.gradeLevel == grade,
                        onClick = { draft = draft.copy(gradeLevel = grade) },
                        label = { Text(grade.label) }
                    )
                }
            }

            Text("شعار الترويسة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LogoMode.entries.forEach { mode ->
                    FilterChip(
                        selected = draft.logoMode == mode,
                        onClick = { draft = draft.copy(logoMode = mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Text("اختيار شعار مدرسة من المعرض (بدون أذونات)", modifier = Modifier.padding(start = 8.dp))
            }

            Text("نمط الإطار الخارجي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PageBorderStyle.entries.forEach { style ->
                    FilterChip(
                        selected = draft.borderStyle == style,
                        onClick = { draft = draft.copy(borderStyle = style) },
                        label = { Text(style.label) }
                    )
                }
            }

            Text("الهوامش", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MarginPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = draft.marginPreset == preset,
                        onClick = { draft = draft.copy(marginPreset = preset) },
                        label = { Text(preset.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("شريط اسم الطالب والشعبة")
                Switch(
                    checked = draft.showStudentInfoStrip,
                    onCheckedChange = { draft = draft.copy(showStudentInfoStrip = it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ترقيم الصفحات التلقائي")
                Switch(
                    checked = draft.showPageNumbers,
                    onCheckedChange = { draft = draft.copy(showPageNumbers = it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("استخدام الأرقام المشرقية (٠-٩)")
                Switch(
                    checked = draft.useEasternDigits,
                    onCheckedChange = { draft = draft.copy(useEasternDigits = it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("إلغاء")
                }
                Button(
                    onClick = { onSave(draft, draftInstructions) },
                    modifier = Modifier.weight(2f)
                ) {
                    Text("حفظ الترويسة")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
