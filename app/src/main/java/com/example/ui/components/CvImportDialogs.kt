package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.importer.*
import com.example.data.local.*
import com.example.ui.theme.*

/**
 * Stage indicator during resume processing with steps and animation.
 */
@Composable
fun ResumeProcessingProgressDialog(
    currentStep: ImportProcessingStep?,
    onDismiss: () -> Unit
) {
    if (currentStep == null) return

    Dialog(
        onDismissRequest = { /* Modal during AI processing */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("resume_processing_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(IndigoPrimary.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(44.dp),
                        color = IndigoPrimary,
                        strokeWidth = 3.5.dp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "جاري تحليل سيرتك الذاتية بالذكاء الاصطناعي...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "يتم استخراج كافة الأقسام والخبرات والمهارات ومواءمتها تلقائياً",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Steps list
                val allSteps = listOf(
                    ImportProcessingStep.READING_FILE,
                    ImportProcessingStep.EXTRACTING_TEXT,
                    ImportProcessingStep.AI_ANALYSIS,
                    ImportProcessingStep.ORGANIZING_DATA,
                    ImportProcessingStep.PREPARING_REVIEW
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    allSteps.forEach { step ->
                        val isDone = currentStep.ordinal > step.ordinal
                        val isCurrent = currentStep == step
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isDone) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(EmeraldAccent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else if (isCurrent) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = IndigoPrimary,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .border(1.5.dp, Slate400.copy(alpha = 0.5f), CircleShape)
                                )
                            }

                            Text(
                                text = step.titleAr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isDone) EmeraldAccent else if (isCurrent) IndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Fullscreen Interactive Review Dialog where user reviews and modifies extracted CV data
 * before committing it to the app and opening CV Studio.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CvImportReviewDialog(
    initialModel: ParsedCvReviewModel,
    hasExistingProfile: Boolean,
    onDismiss: () -> Unit,
    onConfirmImport: (reviewedModel: ParsedCvReviewModel, strategy: ImportSaveStrategy) -> Unit
) {
    // Editable state
    var fullName by remember { mutableStateOf(initialModel.fullName) }
    var headline by remember { mutableStateOf(initialModel.headline) }
    var email by remember { mutableStateOf(initialModel.email) }
    var phone by remember { mutableStateOf(initialModel.phone) }
    var city by remember { mutableStateOf(initialModel.city) }
    var country by remember { mutableStateOf(initialModel.country) }
    var linkedinUrl by remember { mutableStateOf(initialModel.linkedinUrl) }
    var githubUrl by remember { mutableStateOf(initialModel.githubUrl) }
    var summary by remember { mutableStateOf(initialModel.summary) }

    val experiences = remember { mutableStateListOf<ExperienceEntity>().apply { addAll(initialModel.experiences) } }
    val educations = remember { mutableStateListOf<EducationEntity>().apply { addAll(initialModel.educations) } }
    val skills = remember { mutableStateListOf<SkillEntity>().apply { addAll(initialModel.skills) } }
    val certifications = remember { mutableStateListOf<CertificationEntity>().apply { addAll(initialModel.certifications) } }
    val projects = remember { mutableStateListOf<ProjectEntity>().apply { addAll(initialModel.projects) } }

    var selectedStrategy by remember {
        mutableStateOf(if (hasExistingProfile) ImportSaveStrategy.REPLACE_ALL else ImportSaveStrategy.REPLACE_ALL)
    }
    var showStrategySelector by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("cv_import_review_screen"),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "مراجعة وتأكيد بيانات السيرة الذاتية",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تم العثور على ${initialModel.calculateTotalFacts()} معلومة من ${initialModel.fileName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "إغلاق")
                            }
                        },
                        actions = {
                            FilledTonalButton(
                                onClick = {
                                    val reviewed = initialModel.copy(
                                        fullName = fullName,
                                        headline = headline,
                                        email = email,
                                        phone = phone,
                                        city = city,
                                        country = country,
                                        addressLocation = if (city.isNotBlank() && country.isNotBlank()) "$city, $country" else city.ifBlank { country },
                                        linkedinUrl = linkedinUrl,
                                        githubUrl = githubUrl,
                                        summary = summary,
                                        experiences = experiences.toMutableList(),
                                        educations = educations.toMutableList(),
                                        skills = skills.toMutableList(),
                                        certifications = certifications.toMutableList(),
                                        projects = projects.toMutableList()
                                    )
                                    onConfirmImport(reviewed, selectedStrategy)
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = IndigoPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .testTag("commit_import_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("استيراد وإنشاء CV", fontWeight = FontWeight.Bold)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                },
                bottomBar = {
                    Surface(
                        tonalElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (hasExistingProfile) {
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = AmberWarning.copy(alpha = 0.1f)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "لديك سيرة ذاتية موجودة بالفعل داخل التطبيق:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = selectedStrategy == ImportSaveStrategy.REPLACE_ALL,
                                                onClick = { selectedStrategy = ImportSaveStrategy.REPLACE_ALL },
                                                label = { Text("استبدال البيانات الحالية", fontSize = 11.sp) }
                                            )
                                            FilterChip(
                                                selected = selectedStrategy == ImportSaveStrategy.MERGE_SMART,
                                                onClick = { selectedStrategy = ImportSaveStrategy.MERGE_SMART },
                                                label = { Text("دمج مع الحالية", fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val reviewed = initialModel.copy(
                                        fullName = fullName,
                                        headline = headline,
                                        email = email,
                                        phone = phone,
                                        city = city,
                                        country = country,
                                        addressLocation = if (city.isNotBlank() && country.isNotBlank()) "$city, $country" else city.ifBlank { country },
                                        linkedinUrl = linkedinUrl,
                                        githubUrl = githubUrl,
                                        summary = summary,
                                        experiences = experiences.toMutableList(),
                                        educations = educations.toMutableList(),
                                        skills = skills.toMutableList(),
                                        certifications = certifications.toMutableList(),
                                        projects = projects.toMutableList()
                                    )
                                    onConfirmImport(reviewed, selectedStrategy)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("commit_import_main_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("استيراد البيانات وفتح CV Studio مباشرة", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
                ) {
                    // --- Warnings Banner if any ---
                    if (initialModel.reviewWarnings.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = AmberWarning.copy(alpha = 0.12f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                                        Text(
                                            text = "ملاحظات وتنبيهات التدقيق:",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    initialModel.reviewWarnings.forEach { warn ->
                                        Text("• $warn", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }

                    // --- 1. Personal Details ---
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SectionHeaderTitle(icon = Icons.Default.Person, title = "البيانات الشخصية والتواصل")
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("الاسم الكامل / Full Name *") },
                                    modifier = Modifier.fillMaxWidth().testTag("review_fullname_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = headline,
                                    onValueChange = { headline = it },
                                    label = { Text("المسمى الوظيفي المستهدف / Professional Headline") },
                                    modifier = Modifier.fillMaxWidth().testTag("review_headline_input"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        label = { Text("البريد الإلكتروني / Email") },
                                        modifier = Modifier.weight(1f).testTag("review_email_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = { Text("رقم الهاتف / Phone") },
                                        modifier = Modifier.weight(1f).testTag("review_phone_input"),
                                        singleLine = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it },
                                        label = { Text("المدينة / City") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = country,
                                        onValueChange = { country = it },
                                        label = { Text("الدولة / Country") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = linkedinUrl,
                                    onValueChange = { linkedinUrl = it },
                                    label = { Text("رابط LinkedIn") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = githubUrl,
                                    onValueChange = { githubUrl = it },
                                    label = { Text("رابط GitHub / Portfolio") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    // --- 2. Professional Summary ---
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SectionHeaderTitle(icon = Icons.Default.Subject, title = "الملخص المهني / Professional Summary")
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = summary,
                                    onValueChange = { summary = it },
                                    label = { Text("نبذة عن خبراتك وأهدافك المهنية") },
                                    modifier = Modifier.fillMaxWidth().testTag("review_summary_input"),
                                    minLines = 3,
                                    maxLines = 6
                                )
                            }
                        }
                    }

                    // --- 3. Work Experiences ---
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SectionHeaderTitle(icon = Icons.Default.Work, title = "الخبرات المهنية (${experiences.size})")
                                    TextButton(onClick = {
                                        experiences.add(ExperienceEntity(company = "شركة جديدة", jobTitle = "مسمى وظيفي", isCurrent = true))
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("إضافة خبرة")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                if (experiences.isEmpty()) {
                                    Text("لم يتم رصد خبرات بعد. اضغط إضافة خبرة للبدء.", fontSize = 12.sp, color = Slate400)
                                } else {
                                    experiences.forEachIndexed { index, exp ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("خبرة #${index + 1}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = IndigoPrimary)
                                                    IconButton(onClick = { experiences.removeAt(index) }, modifier = Modifier.size(24.dp)) {
                                                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedTextField(
                                                        value = exp.jobTitle,
                                                        onValueChange = { experiences[index] = exp.copy(jobTitle = it) },
                                                        label = { Text("المسمى الوظيفي") },
                                                        modifier = Modifier.weight(1f),
                                                        singleLine = true
                                                    )
                                                    OutlinedTextField(
                                                        value = exp.company,
                                                        onValueChange = { experiences[index] = exp.copy(company = it) },
                                                        label = { Text("الشركة") },
                                                        modifier = Modifier.weight(1f),
                                                        singleLine = true
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedTextField(
                                                        value = exp.startDate,
                                                        onValueChange = { experiences[index] = exp.copy(startDate = it) },
                                                        label = { Text("البداية") },
                                                        modifier = Modifier.weight(1f),
                                                        singleLine = true
                                                    )
                                                    OutlinedTextField(
                                                        value = if (exp.isCurrent) "حتى الآن" else exp.endDate,
                                                        onValueChange = { experiences[index] = exp.copy(endDate = it) },
                                                        label = { Text("النهاية") },
                                                        modifier = Modifier.weight(1f),
                                                        singleLine = true
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                OutlinedTextField(
                                                    value = exp.achievements,
                                                    onValueChange = { experiences[index] = exp.copy(achievements = it) },
                                                    label = { Text("الإنجازات والمهام (نقاط)") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    minLines = 2,
                                                    maxLines = 4
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- 4. Educations ---
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SectionHeaderTitle(icon = Icons.Default.School, title = "التعليم والمؤهلات (${educations.size})")
                                    TextButton(onClick = {
                                        educations.add(EducationEntity(degree = "بكالوريوس", institution = "الجامعة", fieldOfStudy = "التخصص"))
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("إضافة مؤهل")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                educations.forEachIndexed { index, edu ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("مؤهل #${index + 1}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = IndigoPrimary)
                                                IconButton(onClick = { educations.removeAt(index) }, modifier = Modifier.size(24.dp)) {
                                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedTextField(
                                                    value = edu.degree,
                                                    onValueChange = { educations[index] = edu.copy(degree = it) },
                                                    label = { Text("الدرجة العلمية") },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                                OutlinedTextField(
                                                    value = edu.fieldOfStudy,
                                                    onValueChange = { educations[index] = edu.copy(fieldOfStudy = it) },
                                                    label = { Text("التخصص") },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedTextField(
                                                    value = edu.institution,
                                                    onValueChange = { educations[index] = edu.copy(institution = it) },
                                                    label = { Text("الجامعة / المؤسسة") },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                                OutlinedTextField(
                                                    value = edu.graduationYear,
                                                    onValueChange = { educations[index] = edu.copy(graduationYear = it) },
                                                    label = { Text("سنة التخرج") },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- 5. Skills Tags ---
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SectionHeaderTitle(icon = Icons.Default.Bolt, title = "المهارات المستخرجة (${skills.size})")
                                Spacer(modifier = Modifier.height(10.dp))

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    skills.forEachIndexed { index, sk ->
                                        InputChip(
                                            selected = true,
                                            onClick = { /* keep */ },
                                            label = { Text(sk.name, fontSize = 12.sp) },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "حذف",
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clickable { skills.removeAt(index) }
                                                )
                                            },
                                            colors = InputChipDefaults.inputChipColors(
                                                selectedContainerColor = IndigoLight.copy(alpha = 0.2f),
                                                selectedLabelColor = IndigoPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- 6. Certifications & Projects if present ---
                    if (certifications.isNotEmpty() || projects.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    SectionHeaderTitle(icon = Icons.Default.CardMembership, title = "الشهادات والمشاريع الإضافية")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    certifications.forEach { cert ->
                                        Text("🏆 ${cert.name} - ${cert.issuer} (${cert.issueDate})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    projects.forEach { prj ->
                                        Text("🚀 ${prj.title}: ${prj.description}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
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

@Composable
private fun SectionHeaderTitle(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(IndigoPrimary.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
