package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.importer.ImportSaveStrategy
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun JobAnalyzerScreen(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    jobMatchResult: JobMatchResult?,
    isAnalyzing: Boolean,
    onNavigateToCv: () -> Unit,
    onNavigateToCoverLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var jobTitle by remember { mutableStateOf("Lead Android Engineer") }
    var companyName by remember { mutableStateOf("TechCorp Global") }
    var location by remember { mutableStateOf("الرياض / عن بُعد") }
    var jobDescription by remember {
        mutableStateOf(
            "نبحث عن مهندس أندرويد أول للانضمام إلى فريق الابتكار الرقمي. المتطلبات: خبرة عميقة في Kotlin و Jetpack Compose و Clean Architecture، إدارة قواعد البيانات عبر Room، مهارات حل المشكلات والتواصل الفعال، والقدرة على قيادة وتوجيه المطورين."
        )
    }

    var selectedTab by remember { mutableStateOf(0) } // 0: Analysis & Scores, 1: Probing Interview, 2: AI Optimization & Plan

    // Import State Flows
    val importStep by viewModel.importStep.collectAsStateWithLifecycle()
    val isImportProcessing by viewModel.isImportProcessing.collectAsStateWithLifecycle()
    val parsedReviewData by viewModel.parsedReviewData.collectAsStateWithLifecycle()
    val importErrorMessage by viewModel.importErrorMessage.collectAsStateWithLifecycle()

    // File picker launcher supporting PDF, Word (.docx/.doc), Images (JPG, PNG)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importResumeFile(context, uri)
        }
    }

    // Processing Progress Dialog
    if (isImportProcessing || importStep != null) {
        ResumeProcessingProgressDialog(
            currentStep = importStep,
            onDismiss = { /* Non-dismissible while processing */ }
        )
    }

    // Interactive Review Dialog before commit
    if (parsedReviewData != null) {
        val hasExistingProfile = profile.profile.fullName.isNotBlank() || profile.experiences.isNotEmpty()
        CvImportReviewDialog(
            initialModel = parsedReviewData!!,
            hasExistingProfile = hasExistingProfile,
            onDismiss = { viewModel.dismissImportReview() },
            onConfirmImport = { reviewed, strategy ->
                viewModel.commitImportedCv(
                    reviewedModel = reviewed,
                    strategy = strategy,
                    onSuccessNavigateToCvStudio = {
                        onNavigateToCv()
                    }
                )
            }
        )
    }

    // Error Snackbar or Dialog if import fails
    if (importErrorMessage != null) {
        AlertDialog(
            onDismissRequest = { viewModel.importManager.clearError() },
            icon = { Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("تعذر استيراد السيرة الذاتية", fontWeight = FontWeight.Bold) },
            text = { Text(importErrorMessage ?: "يرجى التأكد من اختيار ملف مدعوم (PDF, Word, JPG, PNG).") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.importManager.clearError()
                        filePickerLauncher.launch(
                            arrayOf(
                                "application/pdf",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "application/msword",
                                "image/jpeg",
                                "image/png",
                                "text/plain"
                            )
                        )
                    }
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعادة المحاولة")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.importManager.clearError() }) {
                    Text("إلغاء")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // --- 0. Prominent CV Upload & AI Auto-Import Hero Banner ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_resume_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(listOf(IndigoPrimary.copy(alpha = 0.5f), SkyInfo.copy(alpha = 0.5f)))
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    Brush.linearGradient(listOf(IndigoPrimary, SkyInfo)),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = "Upload CV",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "لديك سيرة ذاتية جاهزة؟",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = EmeraldAccent.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "AI Smart Parser",
                                        color = EmeraldAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ارفع ملفك وسيقوم الذكاء الاصطناعي باستخراج وتنظيم كافة بياناتك تلقائياً في CV Studio!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Supported Formats Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الصيغ المدعومة:", fontSize = 11.sp, color = Slate400, fontWeight = FontWeight.Medium)
                        listOf("PDF", "Word (.docx / .doc)", "صورة JPG / PNG").forEach { fmt ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = fmt,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            filePickerLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "application/msword",
                                    "image/jpeg",
                                    "image/png",
                                    "text/plain"
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upload_resume_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndigoPrimary
                        )
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📤 رفع CV واستيراد البيانات / Import Resume",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- 1. Header Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("job_analyzer_header"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(IndigoPrimary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = IndigoPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "محلل الوظائف ومطابقة الـ ATS الذكي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "حلل متطلبات الوظيفة واكتشف النواقص وطابق ملفك خطوة بخطوة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input Fields
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("المسمى الوظيفي المستهدف / Target Job Title") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("job_title_input"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("اسم الشركة / Company") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("company_input"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) }
                        )
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("الموقع / Location") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = jobDescription,
                        onValueChange = { jobDescription = it },
                        label = { Text("الوصف الوظيفي الكامل / Job Description (JD)") },
                        placeholder = { Text("الصق متطلبات الوظيفة ومسؤولياتها هنا...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("jd_input"),
                        minLines = 4,
                        maxLines = 8
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Sample Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("أمثلة جاهزة:", style = MaterialTheme.typography.labelSmall, color = Slate400)
                        AssistChip(
                            onClick = {
                                jobTitle = "Senior Android Engineer"
                                companyName = "Saudi Fintech Hub"
                                jobDescription = "Looking for an expert Android developer with strong Kotlin, Jetpack Compose, MVVM Clean Architecture, Room, Coroutines, CI/CD, and unit testing experience."
                            },
                            label = { Text("Android", fontSize = 11.sp) }
                        )
                        AssistChip(
                            onClick = {
                                jobTitle = "Product Manager / AI Specialist"
                                companyName = "Enterprise Cloud AI"
                                jobDescription = "Seeking an AI Product Specialist with Leadership, Agile, Strategic Planning, Data Analysis, Stakeholder Management, and prompt engineering skills."
                            },
                            label = { Text("AI / Tech PM", fontSize = 11.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.analyzeJob(jobTitle, companyName, jobDescription) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analyze_job_button"),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isAnalyzing && (jobTitle.isNotBlank() || jobDescription.isNotBlank())
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري التحليل والمطابقة بالذكاء الاصطناعي...")
                        } else {
                            Icon(Icons.Default.Bolt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تحليل ومطابقة الوظيفة / Analyze Match")
                        }
                    }
                }
            }
        }

        // --- 2. Mandatory Notice Banner ---
        item {
            ImportantNoticeBanner()
        }

        // --- 3. Analysis Dashboard & Results ---
        if (jobMatchResult != null) {
            // Segmented Tab Selector
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = IndigoPrimary
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("لوحة الدرجات والتحليل", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.Scoreboard, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("المقابلة الاستكشافية", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (jobMatchResult.probingQuestions.isNotEmpty()) {
                                    Badge { Text("${jobMatchResult.probingQuestions.size}") }
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("خطة التحسين وAI", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    // --- TAB 0: Candidate Score Dashboard & Match Breakdown ---
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("candidate_score_dashboard_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "لوحة تقييم المرشح / Candidate Scorecard",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${jobMatchResult.jobTitle} لدى ${jobMatchResult.companyName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (jobMatchResult.atsScore.overallScore >= 80) EmeraldAccent.copy(alpha = 0.15f) else AmberWarning.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = jobMatchResult.atsScore.tierLabel,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (jobMatchResult.atsScore.overallScore >= 80) EmeraldDark else AmberWarning
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Triple Gauges: ATS Score & Job Match Score & Readiness
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularScoreGauge(
                                        score = jobMatchResult.atsScore.overallScore,
                                        label = "ATS Score",
                                        subLabel = "معدل المرور",
                                        size = 90.dp,
                                        strokeWidth = 7.dp
                                    )

                                    CircularScoreGauge(
                                        score = jobMatchResult.jobMatchScore,
                                        label = "Job Match",
                                        subLabel = "تطابق المتطلبات",
                                        size = 90.dp,
                                        strokeWidth = 7.dp
                                    )

                                    CircularScoreGauge(
                                        score = profile.calculateReadiness().percentage,
                                        label = "Profile Readiness",
                                        subLabel = "جاهزية الملف",
                                        size = 90.dp,
                                        strokeWidth = 7.dp
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Subscores Breakdown 1: ATS 8 Dimensions
                                AtsRubricBreakdownCard(rubric = jobMatchResult.atsScore)

                                Spacer(modifier = Modifier.height(10.dp))

                                // Subscores Breakdown 2: Job Match 6 Dimensions
                                JobMatchBreakdownCard(matchSubScores = jobMatchResult.matchSubScores)
                            }
                        }
                    }

                    // --- 3-Way Requirement Classification ---
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "تصنيف متطلبات الوظيفة الثلاثي (3-Way Requirement Match)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                // Matched (Green)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "1. متطابق ومثبت في السيرة الذاتية (${jobMatchResult.matchedSkills.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldDark
                                        )
                                    }
                                    if (jobMatchResult.matchedSkills.isEmpty()) {
                                        Text("لا توجد مهارات متطابقة تماماً.", fontSize = 12.sp, color = Slate400)
                                    } else {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            jobMatchResult.matchedSkills.forEach { skill ->
                                                SkillBadgeChip(skillName = skill.name, type = "MATCHED")
                                            }
                                        }
                                    }
                                }

                                Divider(color = Slate200.copy(alpha = 0.3f))

                                // Partial Match / Transferable (Blue)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.ChangeCircle, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "2. تطابق جزئي / مهارات قابلة للنقل (${jobMatchResult.partialMatches.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SkyInfo
                                        )
                                    }
                                    if (jobMatchResult.partialMatches.isEmpty()) {
                                        Text("لا توجد مهارات جزئية.", fontSize = 12.sp, color = Slate400)
                                    } else {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            jobMatchResult.partialMatches.forEach { skill ->
                                                SkillBadgeChip(skillName = "${skill.name} (قابل للنقل)", type = "PARTIAL")
                                            }
                                        }
                                    }
                                }

                                Divider(color = Slate200.copy(alpha = 0.3f))

                                // Not Found / Missing (Amber/Red)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.Cancel, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "3. غير مذكور في السيرة الذاتية (${jobMatchResult.missingKeywords.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AmberWarning
                                        )
                                    }
                                    if (jobMatchResult.missingKeywords.isEmpty()) {
                                        Text("رائع! سيرتك الذاتية تغطي كافة متطلبات الوظيفة.", fontSize = 12.sp, color = EmeraldAccent)
                                    } else {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            jobMatchResult.missingKeywords.forEach { kw ->
                                                SkillBadgeChip(skillName = "+ $kw", type = "MISSING")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- Missing Data by Severity ---
                    if (jobMatchResult.missingDataCategorized.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = AmberWarning)
                                        Text(
                                            text = "البيانات الناقصة حسب درجة الأهمية (Missing Data by Severity)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    jobMatchResult.missingDataCategorized.forEach { item ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = when (item.severity) {
                                                MissingSeverity.CRITICAL -> Color(0xFFEF4444).copy(alpha = 0.08f)
                                                MissingSeverity.IMPORTANT -> AmberWarning.copy(alpha = 0.08f)
                                                MissingSeverity.OPTIONAL -> EmeraldAccent.copy(alpha = 0.08f)
                                            },
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                when (item.severity) {
                                                    MissingSeverity.CRITICAL -> Color(0xFFEF4444).copy(alpha = 0.3f)
                                                    MissingSeverity.IMPORTANT -> AmberWarning.copy(alpha = 0.3f)
                                                    MissingSeverity.OPTIONAL -> EmeraldAccent.copy(alpha = 0.3f)
                                                }
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${item.category}: ${item.title}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = when (item.severity) {
                                                            MissingSeverity.CRITICAL -> Color(0xFFEF4444)
                                                            MissingSeverity.IMPORTANT -> AmberWarning
                                                            MissingSeverity.OPTIONAL -> EmeraldAccent
                                                        }
                                                    ) {
                                                        Text(
                                                            text = item.severityLabel,
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = item.suggestion,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // --- TAB 1: Dynamic Probing Interview ---
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("probing_interview_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, IndigoPrimary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(IndigoPrimary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Psychology,
                                            contentDescription = null,
                                            tint = IndigoPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "المقابلة الاستكشافية الذكية (Dynamic Probing)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "يكتشف الذكاء الاصطناعي ما ينقصك ويطرح أسئلة ذكية لسد الفجوات وزيادة درجتك",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (jobMatchResult.probingQuestions.isEmpty()) {
                                    Text(
                                        text = "لا توجد أسئلة استكشافية حالياً. ملفك مكتمل تماماً لهذه الوظيفة! 🎉",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmeraldAccent
                                    )
                                } else {
                                    jobMatchResult.probingQuestions.forEach { question ->
                                        ProbingQuestionItem(
                                            question = question,
                                            onApplyAnswer = { answerText ->
                                                viewModel.applyProbingAnswer(
                                                    question = question,
                                                    answer = answerText,
                                                    currentJobTitle = jobTitle,
                                                    currentCompanyName = companyName,
                                                    currentJd = jobDescription
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // --- TAB 2: AI Optimization & Score Improvement Plan ---
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = IndigoPrimary)
                                    Text(
                                        text = "خطة رفع النتيجة (Score Improvement Plan)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                jobMatchResult.improvementPlan.forEach { planItem ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = planItem.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = when (planItem.impact) {
                                                        RecommendationImpact.HIGH -> EmeraldAccent
                                                        RecommendationImpact.MEDIUM -> SkyInfo
                                                        RecommendationImpact.LOW -> AmberWarning
                                                    }
                                                ) {
                                                    Text(
                                                        text = "تأثير ${planItem.impactLabel}",
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = planItem.action,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                if (jobMatchResult.tailoredSummary.isNotBlank()) {
                                    Divider(color = Slate200.copy(alpha = 0.3f))
                                    Text(
                                        text = "النبذة المهنية المقترحة والمخصصة للوظيفة:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = IndigoPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    ) {
                                        Text(
                                            text = jobMatchResult.tailoredSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp),
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // AI Optimization Approval Items (Original vs AI Suggestion vs Final)
                    if (jobMatchResult.aiOptimizationItems.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, IndigoPrimary.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = IndigoPrimary)
                                        Text(
                                            text = "اقتراحات التحسين بالذكاء الاصطناعي مع موافقة المستخدم",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "مبدأ الأمان: لا يتم تعديل أي سطر في سيرتك الذاتية دون موافقتك الصريحة.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    jobMatchResult.aiOptimizationItems.forEach { optItem ->
                                        AiOptimizationApprovalItem(
                                            item = optItem,
                                            onAccept = { approvedText ->
                                                viewModel.applyOptimizationItem(optItem, approvedText)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- 4. Next Actions Toolbar ---
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.saveJobApplicationFromAnalysis(
                                jobTitle = jobTitle,
                                companyName = companyName,
                                location = location,
                                jobDescription = jobDescription,
                                status = "SAVED"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_to_tracker_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ الوظيفة في سجل المتابعة / Save Application")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNavigateToCv,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Description, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("استوديو CV", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = onNavigateToCoverLetter,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.MailOutline, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("خطاب التقديم", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProbingQuestionItem(
    question: SmartProbingQuestion,
    onApplyAnswer: (String) -> Unit
) {
    var customAnswer by remember { mutableStateOf("") }
    var isApplied by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isApplied) EmeraldAccent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isApplied) EmeraldAccent else Slate200.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = question.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isApplied) EmeraldDark else IndigoPrimary
                )
                if (isApplied) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmeraldAccent.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Check, null, tint = EmeraldDark, modifier = Modifier.size(12.dp))
                            Text("تم التحديث / Applied", fontSize = 10.sp, color = EmeraldDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Text(
                text = question.question,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "💡 ${question.whyImportant}",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!isApplied) {
                // Quick options chips
                if (question.quickOptions.isNotEmpty()) {
                    Text(
                        text = "خيارات إجابة مقترحة سريعة:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        question.quickOptions.forEach { opt ->
                            SuggestionChip(
                                onClick = {
                                    customAnswer = opt
                                    onApplyAnswer(opt)
                                    isApplied = true
                                },
                                label = { Text(opt, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                // Custom input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = customAnswer,
                        onValueChange = { customAnswer = it },
                        placeholder = { Text("أو اكتب إجابتك المخصصة هنا...", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            if (customAnswer.isNotBlank()) {
                                onApplyAnswer(customAnswer)
                                isApplied = true
                            }
                        },
                        enabled = customAnswer.isNotBlank(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("تطبيق", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AiOptimizationApprovalItem(
    item: CvOptimizationItem,
    onAccept: (String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var editText by remember { mutableStateOf(item.suggestedText) }
    var status by remember { mutableStateOf("PENDING") } // PENDING, ACCEPTED, DECLINED

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when (status) {
            "ACCEPTED" -> EmeraldAccent.copy(alpha = 0.08f)
            "DECLINED" -> Slate200.copy(alpha = 0.2f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        },
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when (status) {
                "ACCEPTED" -> EmeraldAccent
                "DECLINED" -> Slate300
                else -> IndigoPrimary.copy(alpha = 0.3f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.section}: ${item.reason}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = IndigoPrimary
                )
                if (status == "ACCEPTED") {
                    Text("تم الاعتماد ✅", color = EmeraldDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else if (status == "DECLINED") {
                    Text("تم التجاهل ❌", color = Slate400, fontSize = 11.sp)
                }
            }

            // Original Text
            Text(
                text = "النص الأصلي (Original):",
                style = MaterialTheme.typography.labelSmall,
                color = Slate400
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.originalText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp)
                )
            }

            // Suggested or Edited Text
            Text(
                text = "اقتراح الذكاء الاصطناعي (AI Suggestion):",
                style = MaterialTheme.typography.labelSmall,
                color = IndigoPrimary,
                fontWeight = FontWeight.Bold
            )

            if (isEditing) {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = IndigoPrimary.copy(alpha = 0.06f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = editText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (status == "PENDING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { status = "DECLINED" }) {
                        Text("تجاهل / Decline", color = Slate400, fontSize = 11.sp)
                    }

                    TextButton(onClick = { isEditing = !isEditing }) {
                        Text(if (isEditing) "إلغاء التعديل" else "تعديل النص", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            status = "ACCEPTED"
                            onAccept(editText)
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                    ) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("موافقة واعتماد", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
