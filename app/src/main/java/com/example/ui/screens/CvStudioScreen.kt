package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CandidateProfileFull
import com.example.data.model.ExportFormat
import com.example.data.model.ResumeTemplate
import com.example.data.model.SupportedLanguages
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvStudioScreen(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    readiness: com.example.data.model.ProfileReadinessReport,
    generatedCvText: String,
    isGenerating: Boolean,
    onNavigateToProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val languageConfig by viewModel.languageConfig.collectAsState()
    var selectedLanguage by remember(languageConfig.resumeLanguage) { mutableStateOf(languageConfig.resumeLanguage) }
    val selectedTemplate by viewModel.selectedTemplate.collectAsState()

    var targetJob by remember { mutableStateOf(profile.profile.targetRole.ifBlank { "Senior Android Engineer" }) }
    var targetCompany by remember { mutableStateOf("Tech Enterprise") }

    var showBulletOptimizerDialog by remember { mutableStateOf(false) }
    var bulletToOptimize by remember { mutableStateOf("") }
    var selectedTone by remember { mutableStateOf("Impactful & Quantifiable") }

    var showExportBottomSheet by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgressMsg by viewModel.exportProgressMessage.collectAsState()
    val exportedResult by viewModel.exportedFileResult.collectAsState()
    val exportError by viewModel.exportError.collectAsState()
    val showSuccessDialog by viewModel.showExportSuccessDialog.collectAsState()
    val showPreviewDialog by viewModel.showPreviewDialog.collectAsState()

    LaunchedEffect(selectedLanguage, targetJob) {
        if (generatedCvText.isBlank()) {
            viewModel.generateTailoredCv(targetJob, targetCompany, selectedLanguage)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // --- 0. Smooth Animated CV Building Workflow Progress Bar ---
        item {
            CvWorkflowProgressBar(
                profile = profile,
                readiness = readiness,
                onNavigateToSection = { sectionKey ->
                    when (sectionKey) {
                        "basics", "summary", "experience", "education", "skills" -> {
                            onNavigateToProfile()
                        }
                    }
                }
            )
        }

        // --- 1. Top Workflow Action Bar: [ معاينة | تعديل | حفظ | تصدير ] ---
        item {
            ResumeWorkflowActionBar(
                onPreviewClick = { viewModel.setShowPreviewDialog(true) },
                onEditClick = { showEditDialog = true },
                onSaveClick = {
                    viewModel.saveJobApplicationFromAnalysis(
                        jobTitle = targetJob,
                        companyName = targetCompany,
                        location = profile.profile.location,
                        jobDescription = "سيرة ذاتية مخصصة - $targetJob في $targetCompany",
                        status = "SAVED"
                    )
                },
                onExportClick = { showExportBottomSheet = true }
            )
        }

        // --- 2. Primary One-Tap Export Buttons Grid (Word, PDF, JPG, PNG) ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cv_export_hub_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DownloadForOffline, contentDescription = null, tint = EmeraldAccent)
                            }
                            Column {
                                Text(
                                    text = "تصدير السيرة الذاتية بصيغ متعددة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تصدير فوري متطابق مع التصميم ومعايير ATS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AssistChip(
                            onClick = { viewModel.setShowPreviewDialog(true) },
                            label = { Text("معاينة A4", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }

                    Divider(color = Slate200.copy(alpha = 0.5f))

                    // 4 Main Export Cards: Word (.docx), PDF (.pdf), JPG (.jpg), PNG (.png)
                    PrimaryExportButtonsGrid(
                        isExporting = isExporting,
                        onExportFormat = { format ->
                            viewModel.exportResumeDocument(
                                context = context,
                                format = format,
                                targetJob = targetJob,
                                companyName = targetCompany,
                                language = selectedLanguage
                            )
                        }
                    )
                }
            }
        }

        // --- 3. Studio Customizer & Template Configuration ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cv_studio_controls_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(IndigoPrimary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = IndigoPrimary)
                        }
                        Column {
                            Text(
                                text = "تخصيص القالب واللغة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تغيير القالب المعتمد ولغة الـ CV مع حفظ الهوية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Divider(color = Slate200.copy(alpha = 0.4f))

                    // Language Selector
                    Text("لغة السيرة الذاتية / CV Language:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(SupportedLanguages.size) { index ->
                            val item = SupportedLanguages[index]
                            FilterChip(
                                selected = selectedLanguage == item.code,
                                onClick = {
                                    selectedLanguage = item.code
                                    viewModel.updateLanguageConfig(languageConfig.copy(resumeLanguage = item.code))
                                    viewModel.generateTailoredCv(targetJob, targetCompany, item.code)
                                },
                                label = { Text("${item.flag} ${item.nativeName}", fontSize = 11.sp) }
                            )
                        }
                    }

                    // Template Style Selector
                    Text("قالب وتنسيق السيرة الذاتية / Resume Template:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ResumeTemplate.values()) { t ->
                            val isSelected = selectedTemplate == t
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    viewModel.setSelectedTemplate(t)
                                },
                                label = {
                                    Text(
                                        text = "${t.titleAr} (${t.atsRating}% ATS)",
                                        fontSize = 11.sp
                                    )
                                }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = targetJob,
                            onValueChange = { targetJob = it },
                            label = { Text("المسمى المستهدف في الـ CV") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = targetCompany,
                            onValueChange = { targetCompany = it },
                            label = { Text("اسم الشركة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.generateTailoredCv(targetJob, targetCompany, selectedLanguage)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("regenerate_cv_button"),
                            enabled = !isGenerating
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("جاري التوليد...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إعادة توليد وتخصيص")
                            }
                        }

                        OutlinedButton(
                            onClick = { showBulletOptimizerDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("محسن البنود الذكي", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // --- 4. Live Formatted Resume Preview Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cv_preview_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(EmeraldAccent, RoundedCornerShape(5.dp))
                            )
                            Text(
                                text = "معاينة السيرة الذاتية (قالب: ${selectedTemplate.titleAr})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AssistChip(
                            onClick = { viewModel.setShowPreviewDialog(true) },
                            label = { Text("معاينة كاملة 🔍", fontSize = 10.5.sp, color = EmeraldAccent) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Slate200.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = generatedCvText.ifBlank { "جاري تحميل وتنسيق السيرة الذاتية..." },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(14.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    CopyShareActionBar(
                        textToCopy = generatedCvText,
                        shareTitle = "سيرة ذاتية - ${profile.profile.fullName}"
                    )
                }
            }
        }
    }

    // --- Export BottomSheet for All Formats ---
    if (showExportBottomSheet) {
        ExportBottomSheet(
            onDismiss = { showExportBottomSheet = false },
            onFormatSelected = { format ->
                viewModel.exportResumeDocument(
                    context = context,
                    format = format,
                    targetJob = targetJob,
                    companyName = targetCompany,
                    language = selectedLanguage
                )
            },
            isExporting = isExporting
        )
    }

    // --- Preview Before Export Fullscreen Dialog ---
    if (showPreviewDialog) {
        ResumeLivePreviewDialog(
            profile = profile,
            targetJob = targetJob,
            companyName = targetCompany,
            selectedTemplate = selectedTemplate,
            selectedLanguage = selectedLanguage,
            onTemplateChanged = { viewModel.setSelectedTemplate(it) },
            onExportFormat = { format ->
                viewModel.exportResumeDocument(
                    context = context,
                    format = format,
                    targetJob = targetJob,
                    companyName = targetCompany,
                    language = selectedLanguage
                )
            },
            onDismiss = { viewModel.setShowPreviewDialog(false) }
        )
    }

    // --- Export Progress Loading Dialog ---
    if (isExporting) {
        ExportProgressDialog(message = exportProgressMsg)
    }

    // --- Export Success Dialog ---
    if (showSuccessDialog && exportedResult != null) {
        ExportSuccessDialog(
            result = exportedResult!!,
            onDismiss = { viewModel.dismissExportSuccessDialog() }
        )
    }

    // --- Export Error Dialog ---
    if (exportError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearExportError() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text("تعذر إكمال التصدير")
                }
            },
            text = {
                Text("حدث خطأ أثناء إنشاء وتصدير الملف: $exportError")
            },
            confirmButton = {
                Button(onClick = { viewModel.clearExportError() }) {
                    Text("حسناً")
                }
            }
        )
    }

    // --- Inline Edit Profile Dialog ---
    if (showEditDialog) {
        var editedJob by remember { mutableStateOf(targetJob) }
        var editedCompany by remember { mutableStateOf(targetCompany) }
        var editedSummary by remember { mutableStateOf(profile.profile.summary) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = AmberWarning)
                    Text("تعديل بيانات السيرة الذاتية")
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editedJob,
                        onValueChange = { editedJob = it },
                        label = { Text("المسمى الوظيفي المستهدف") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editedCompany,
                        onValueChange = { editedCompany = it },
                        label = { Text("الشركة المستهدفة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editedSummary,
                        onValueChange = { editedSummary = it },
                        label = { Text("النبذة المهنية (Summary)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        targetJob = editedJob
                        targetCompany = editedCompany
                        viewModel.updateProfileSummary(editedSummary)
                        viewModel.generateTailoredCv(editedJob, editedCompany, selectedLanguage)
                        showEditDialog = false
                        Toast.makeText(context, "تم حفظ التعديلات وتحديث السيرة الذاتية", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("حفظ وتحديث")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // --- AI Bullet Optimizer Dialog ---
    if (showBulletOptimizerDialog) {
        val aiOptState by viewModel.optimizedBulletResult.collectAsState()
        val isAiGenerating by viewModel.isAiGenerating.collectAsState()

        AlertDialog(
            onDismissRequest = { showBulletOptimizerDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = AmberWarning)
                    Text("محسن بنود الـ CV (Google XYZ Formula)")
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "حوّل أي سطر عادي إلى نقطة إنجاز قوية تبدأ بفعل إجرائي (Action Verb) وتحتوي على أرقام ونسب مئوية قابلة للقياس:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = bulletToOptimize,
                        onValueChange = { bulletToOptimize = it },
                        label = { Text("النقطة الأصلية (Original Bullet)") },
                        placeholder = { Text("مثال: كنت مسؤولاً عن تطوير ميزات التطبيق وحل المشاكل.") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Impactful", "Executive", "Technical").forEach { tone ->
                            FilterChip(
                                selected = selectedTone == tone,
                                onClick = { selectedTone = tone },
                                label = { Text(tone, fontSize = 11.sp) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.optimizeBullet(bulletToOptimize, targetJob, selectedTone)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = bulletToOptimize.isNotBlank() && !isAiGenerating
                    ) {
                        if (isAiGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("تحسين وإعادة الصياغة بالذكاء الاصطناعي 🚀")
                        }
                    }

                    if (aiOptState.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldAccent.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("النتيجة المحسنة:", style = MaterialTheme.typography.labelSmall, color = EmeraldDark, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(aiOptState, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showBulletOptimizerDialog = false }) {
                    Text("تم / Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulletOptimizerDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}
