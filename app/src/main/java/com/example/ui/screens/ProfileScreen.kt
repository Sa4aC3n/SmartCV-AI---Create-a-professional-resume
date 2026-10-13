@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.data.model.CandidateProfileFull
import com.example.data.model.ProfileReadinessReport
import com.example.ui.components.CircularScoreGauge
import com.example.ui.components.CvWorkflowProgressBar
import com.example.ui.components.SkillBadgeChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    readiness: ProfileReadinessReport,
    modifier: Modifier = Modifier
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddExpDialog by remember { mutableStateOf(false) }
    var showAddEduDialog by remember { mutableStateOf(false) }
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var showAddProjectDialog by remember { mutableStateOf(false) }
    var showAddCertDialog by remember { mutableStateOf(false) }
    var showAddCourseDialog by remember { mutableStateOf(false) }
    var showAddLanguageDialog by remember { mutableStateOf(false) }
    var showAddAwardDialog by remember { mutableStateOf(false) }
    var showMissingDataExpander by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // --- 0. Smooth Animated CV Building Workflow Progress Bar ---
        item {
            CvWorkflowProgressBar(
                profile = profile,
                readiness = readiness,
                onNavigateToSection = { sectionKey ->
                    when (sectionKey) {
                        "basics", "summary" -> showEditProfileDialog = true
                        "experience" -> showAddExpDialog = true
                        "education" -> showAddEduDialog = true
                        "skills" -> showAddSkillDialog = true
                    }
                }
            )
        }

        // --- 1. Top Readiness & Profile Header Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_header_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(IndigoPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = profile.profile.fullName.ifBlank { "المرشح / Candidate" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (profile.profile.fullNameEn.isNotBlank()) {
                                        Text(
                                            text = "(${profile.profile.fullNameEn})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate400,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Text(
                                    text = profile.profile.headline.ifBlank { "أضف المسمى الوظيفي المستهدف" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val loc = when {
                                    profile.profile.city.isNotBlank() && profile.profile.country.isNotBlank() ->
                                        "${profile.profile.city}، ${profile.profile.country}"
                                    profile.profile.location.isNotBlank() -> profile.profile.location
                                    profile.profile.country.isNotBlank() -> profile.profile.country
                                    else -> ""
                                }
                                if (loc.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Slate400,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = loc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate400
                                        )
                                    }
                                }
                            }
                        }

                        CircularScoreGauge(
                            score = readiness.readinessPercentage,
                            label = "جاهزية الملف",
                            subLabel = if (readiness.isProfileReadyForApply) "جاهز للتقديم" else "بحاجة لإكمال",
                            size = 80.dp,
                            strokeWidth = 7.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Badges row: Experience, Work Type, Target Role, Relocation
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (profile.profile.yearsOfExperience > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = IndigoLight.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "💼 ${profile.profile.yearsOfExperience} سنوات خبرة",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IndigoDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (profile.profile.targetRole.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldAccent.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "🎯 يستهدف: ${profile.profile.targetRole}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (profile.profile.workType.isNotBlank()) {
                            val icon = when (profile.profile.workType.lowercase()) {
                                "remote" -> "🌐"
                                "on-site", "onsite" -> "🏢"
                                else -> "🔄"
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AmberWarning.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "$icon ${profile.profile.workType}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AmberDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (profile.profile.relocationPreference.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Slate100
                            ) {
                                Text(
                                    text = "✈️ ${profile.profile.relocationPreference}",
                                    fontSize = 11.sp,
                                    color = Slate600,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Contact & Links row
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (profile.profile.email.isNotBlank()) {
                            AssistChip(
                                onClick = {},
                                label = { Text(profile.profile.email, fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Email, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        if (profile.profile.phone.isNotBlank()) {
                            AssistChip(
                                onClick = {},
                                label = { Text(profile.profile.phone, fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Phone, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        if (profile.profile.linkedinUrl.isNotBlank()) {
                            AssistChip(
                                onClick = {},
                                label = { Text("LinkedIn", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Link, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        if (profile.profile.githubUrl.isNotBlank()) {
                            AssistChip(
                                onClick = {},
                                label = { Text("GitHub", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Code, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        if (profile.profile.portfolioUrl.isNotBlank()) {
                            AssistChip(
                                onClick = {},
                                label = { Text("Portfolio", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Public, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تعديل البيانات الشخصية / Edit Profile")
                    }
                }
            }
        }

        // --- 2. Missing Data Report & Readiness Checklist ---
        if (readiness.missingItems.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("missing_data_report_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = AmberWarning.copy(alpha = 0.08f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMissingDataExpander = !showMissingDataExpander },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = AmberWarning,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "تقرير البيانات الناقصة (${readiness.missingItems.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = if (showMissingDataExpander) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null
                            )
                        }

                        AnimatedVisibility(visible = showMissingDataExpander) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                readiness.missingItems.forEach { item ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("•", color = AmberWarning, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. Summary Section ---
        item {
            SectionHeader(
                title = "النبذة المهنية / Professional Summary",
                icon = Icons.Default.Article,
                onAddClick = { showEditProfileDialog = true },
                addLabel = "تعديل"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = profile.profile.summary.ifBlank { "لم يتم إضافة نبذة مهنية بعد. اضغط تعديل لإضافة ملخص احترافي يبرز خبراتك وأهدافك." },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp),
                    lineHeight = 22.sp,
                    color = if (profile.profile.summary.isBlank()) Slate400 else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // --- 4. Work Experience Section ---
        item {
            SectionHeader(
                title = "الخبرات المهنية / Work Experience (${profile.experiences.size})",
                icon = Icons.Default.Work,
                onAddClick = { showAddExpDialog = true },
                addLabel = "+ إضافة خبرة"
            )
        }

        if (profile.experiences.isEmpty()) {
            item {
                EmptySectionPlaceholder(
                    message = "لا توجد خبرات مسجلة بعد. أضف خبراتك السابقة مع نقاط إنجاز قابلة للقياس.",
                    onAddClick = { showAddExpDialog = true }
                )
            }
        } else {
            items(profile.experiences) { exp ->
                ExperienceCard(
                    experience = exp,
                    onDelete = { viewModel.deleteExperience(exp.id) },
                    onOptimizeBullet = { bullet ->
                        viewModel.optimizeBullet(bullet, exp.jobTitle)
                    }
                )
            }
        }

        // --- 5. Education Section ---
        item {
            SectionHeader(
                title = "المؤهلات الأكاديمية / Education (${profile.educations.size})",
                icon = Icons.Default.School,
                onAddClick = { showAddEduDialog = true },
                addLabel = "+ إضافة مؤهل"
            )
        }

        if (profile.educations.isEmpty()) {
            item {
                EmptySectionPlaceholder(
                    message = "لم يتم إضافة مؤهلات تعليمية.",
                    onAddClick = { showAddEduDialog = true }
                )
            }
        } else {
            items(profile.educations) { edu ->
                EducationCard(education = edu, onDelete = { viewModel.deleteEducation(edu.id) })
            }
        }

        // --- 6. Skills Section ---
        item {
            SectionHeader(
                title = "المهارات / Skills (${profile.skills.size})",
                icon = Icons.Default.Stars,
                onAddClick = { showAddSkillDialog = true },
                addLabel = "+ إضافة مهارة"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (profile.skills.isEmpty()) {
                        Text(
                            text = "أضف المهارات التقنية، الأدوات، والمهارات الشخصية لتعزيز قوة الـ ATS Match.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            profile.skills.forEach { skill ->
                                SkillBadgeChip(
                                    skillName = "${skill.name} (${skill.proficiency})",
                                    type = if (skill.category == "Technical") "MATCHED" else "PARTIAL",
                                    onDelete = { viewModel.deleteSkill(skill.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 7. Projects & Certifications ---
        item {
            SectionHeader(
                title = "المشاريع والشهادات / Projects & Certifications",
                icon = Icons.Default.EmojiEvents,
                onAddClick = { showAddProjectDialog = true },
                addLabel = "+ إضافة مشروع"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showAddProjectDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Code, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ مشروع", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { showAddCertDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CardMembership, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ شهادة", fontSize = 12.sp)
                }
            }
        }

        items(profile.projects) { prj ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prj.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        if (prj.description.isNotBlank()) Text(prj.description, style = MaterialTheme.typography.bodySmall)
                        if (prj.technologies.isNotBlank()) {
                            Text("التقنيات: ${prj.technologies}", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        }
                    }
                    IconButton(onClick = { viewModel.deleteProject(prj.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
                    }
                }
            }
        }

        items(profile.certifications) { cert ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cert.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("${cert.issuer} • ${cert.issueDate}", style = MaterialTheme.typography.bodySmall, color = Slate400)
                    }
                    IconButton(onClick = { viewModel.deleteCertification(cert.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
                    }
                }
            }
        }

        // --- 8. Courses Section ---
        item {
            SectionHeader(
                title = "الدورات التدريبية / Courses (${profile.courses.size})",
                icon = Icons.Default.MenuBook,
                onAddClick = { showAddCourseDialog = true },
                addLabel = "+ إضافة دورة"
            )
        }
        items(profile.courses) { course ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(course.courseName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("${course.provider} ${if (course.instructor.isNotBlank()) "• ${course.instructor}" else ""} • ${course.completionDate}", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        if (course.acquiredSkills.isNotBlank()) {
                            Text("المهارات: ${course.acquiredSkills}", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        }
                    }
                    IconButton(onClick = { viewModel.deleteCourse(course.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
                    }
                }
            }
        }

        // --- 9. Languages Section ---
        item {
            SectionHeader(
                title = "اللغات وإتقانها / Languages (${profile.languages.size})",
                icon = Icons.Default.Translate,
                onAddClick = { showAddLanguageDialog = true },
                addLabel = "+ إضافة لغة"
            )
        }
        items(profile.languages) { lang ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang.languageName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("مستوى الإتقان: ${lang.proficiencyLevel} (قراءة: ${lang.readingLevel} | كتابة: ${lang.writingLevel} | محادثة: ${lang.speakingLevel})", style = MaterialTheme.typography.bodySmall, color = Slate400)
                    }
                    IconButton(onClick = { viewModel.deleteLanguage(lang.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
                    }
                }
            }
        }

        // --- 10. Activities & Awards Section ---
        item {
            SectionHeader(
                title = "الجوائز والأنشطة والتطوع / Awards & Volunteer (${profile.activityAwards.size})",
                icon = Icons.Default.MilitaryTech,
                onAddClick = { showAddAwardDialog = true },
                addLabel = "+ إضافة نشاط/جائزة"
            )
        }
        items(profile.activityAwards) { award ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${award.type}: ${award.title}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("${award.organization} • ${award.date}", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        if (award.description.isNotBlank()) {
                            Text(award.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    IconButton(onClick = { viewModel.deleteActivityAward(award.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
                    }
                }
            }
        }
    }

    // --- Dialogs ---
    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = profile.profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updated ->
                viewModel.saveProfile(updated)
                showEditProfileDialog = false
            }
        )
    }

    if (showAddExpDialog) {
        AddExperienceDialog(
            onDismiss = { showAddExpDialog = false },
            onSave = { exp ->
                viewModel.addExperience(exp)
                showAddExpDialog = false
            }
        )
    }

    if (showAddEduDialog) {
        AddEducationDialog(
            onDismiss = { showAddEduDialog = false },
            onSave = { edu ->
                viewModel.addEducation(edu)
                showAddEduDialog = false
            }
        )
    }

    if (showAddSkillDialog) {
        AddSkillDialog(
            onDismiss = { showAddSkillDialog = false },
            onSave = { name, cat, prof ->
                viewModel.addSkill(name, cat, prof)
                showAddSkillDialog = false
            }
        )
    }

    if (showAddProjectDialog) {
        AddProjectDialog(
            onDismiss = { showAddProjectDialog = false },
            onSave = { prj ->
                viewModel.addProject(prj)
                showAddProjectDialog = false
            }
        )
    }

    if (showAddCertDialog) {
        AddCertDialog(
            onDismiss = { showAddCertDialog = false },
            onSave = { cert ->
                viewModel.addCertification(cert)
                showAddCertDialog = false
            }
        )
    }

    if (showAddCourseDialog) {
        AddCourseDialog(
            onDismiss = { showAddCourseDialog = false },
            onSave = { course ->
                viewModel.addCourse(course)
                showAddCourseDialog = false
            }
        )
    }

    if (showAddLanguageDialog) {
        AddLanguageDialog(
            onDismiss = { showAddLanguageDialog = false },
            onSave = { lang ->
                viewModel.addLanguage(lang)
                showAddLanguageDialog = false
            }
        )
    }

    if (showAddAwardDialog) {
        AddAwardDialog(
            onDismiss = { showAddAwardDialog = false },
            onSave = { award ->
                viewModel.addActivityAward(award)
                showAddAwardDialog = false
            }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onAddClick: () -> Unit,
    addLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        TextButton(onClick = onAddClick) {
            Text(addLabel, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ExperienceCard(
    experience: ExperienceEntity,
    onDelete: () -> Unit,
    onOptimizeBullet: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exp_card_${experience.id}"),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = experience.jobTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${experience.company} • ${experience.startDate} - ${if (experience.isCurrent) "حتى الآن / Present" else experience.endDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400, modifier = Modifier.size(18.dp))
                }
            }

            if (experience.achievements.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                experience.achievements.lines().filter { it.isNotBlank() }.forEach { bullet ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("• ", color = IndigoPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = bullet.removePrefix("-").removePrefix("•").trim(),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EducationCard(
    education: EducationEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("edu_card_${education.id}"),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = education.degree,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (education.isPostgraduate) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = IndigoLight.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "دراسات عليا / Postgrad",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = IndigoPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                val majorFaculty = buildString {
                    if (education.fieldOfStudy.isNotBlank()) append(education.fieldOfStudy)
                    if (education.faculty.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(education.faculty)
                    }
                }
                if (majorFaculty.isNotBlank()) {
                    Text(text = majorFaculty, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "🏛️ ${education.institution}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val durationText = when {
                        education.startYear.isNotBlank() && education.graduationYear.isNotBlank() ->
                            "📅 ${education.startYear} - ${education.graduationYear}"
                        education.graduationYear.isNotBlank() -> "📅 سنة التخرج: ${education.graduationYear}"
                        else -> ""
                    }
                    if (durationText.isNotBlank()) {
                        Text(text = durationText, style = MaterialTheme.typography.labelSmall, color = Slate400)
                    }
                    if (education.grade.isNotBlank()) {
                        Text(text = "⭐ ${education.grade}", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    }
                    if (education.studyStatus.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (education.studyStatus.contains("متخرج") || education.studyStatus.contains("Graduated"))
                                EmeraldAccent.copy(alpha = 0.15f) else AmberWarning.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = education.studyStatus,
                                fontSize = 10.sp,
                                color = if (education.studyStatus.contains("متخرج") || education.studyStatus.contains("Graduated"))
                                    EmeraldDark else AmberDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400)
            }
        }
    }
}

@Composable
private fun EmptySectionPlaceholder(
    message: String,
    onAddClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAddClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = IndigoPrimary)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Dialogs implementations

@Composable
private fun EditProfileDialog(
    profile: CandidateProfileEntity,
    onDismiss: () -> Unit,
    onSave: (CandidateProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(profile.fullName) }
    var nameEn by remember { mutableStateOf(profile.fullNameEn) }
    var headline by remember { mutableStateOf(profile.headline) }
    var targetRole by remember { mutableStateOf(profile.targetRole) }
    var yearsOfExp by remember { mutableStateOf(profile.yearsOfExperience.toString()) }
    var email by remember { mutableStateOf(profile.email) }
    var phone by remember { mutableStateOf(profile.phone) }
    var country by remember { mutableStateOf(profile.country) }
    var city by remember { mutableStateOf(profile.city) }
    var linkedin by remember { mutableStateOf(profile.linkedinUrl) }
    var github by remember { mutableStateOf(profile.githubUrl) }
    var portfolio by remember { mutableStateOf(profile.portfolioUrl) }
    var workType by remember { mutableStateOf(profile.workType.ifBlank { "Hybrid" }) }
    var relocation by remember { mutableStateOf(profile.relocationPreference.ifBlank { "نعم، مستعد للانتقال / Open to Relocate" }) }
    var travel by remember { mutableStateOf(profile.travelPreference.ifBlank { "حتى 25% / Up to 25%" }) }
    var summary by remember { mutableStateOf(profile.summary) }

    val workTypes = listOf("Remote", "Hybrid", "On-site", "Any")
    val relocationOptions = listOf(
        "نعم، مستعد للانتقال / Open to Relocate",
        "داخل الدولة فقط / Domestic Only",
        "غير مستعد للانتقال / Not Open to Relocate"
    )
    val travelOptions = listOf(
        "حتى 25% / Up to 25%",
        "حتى 50% / Up to 50%",
        "سفر متكرر / Frequent Travel",
        "بدون سفر / No Travel"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Badge, contentDescription = null, tint = IndigoPrimary)
                Text("تعديل بيانات المستخدم الشاملة / Profile", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Section 1: Basic Info
                item {
                    Text(
                        text = "1. المعلومات الشخصية والمهنية",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("الاسم الكامل (بالعربية أو اللغة الأساسية)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = { nameEn = it },
                        label = { Text("الاسم بالإنجليزية / Full Name (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = headline,
                        onValueChange = { headline = it },
                        label = { Text("المسمى الوظيفي الحالي / Current Job Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = targetRole,
                            onValueChange = { targetRole = it },
                            label = { Text("المسمى المستهدف") },
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = yearsOfExp,
                            onValueChange = { yearsOfExp = it.filter { ch -> ch.isDigit() } },
                            label = { Text("سنوات الخبرة") },
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }

                // Section 2: Contact & Links
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "2. التواصل والموقع والروابط المهنية",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("البريد / Email") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("الهاتف / Phone") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = country,
                            onValueChange = { country = it },
                            label = { Text("الدولة / Country") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("المدينة / City") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = linkedin,
                        onValueChange = { linkedin = it },
                        label = { Text("رابط LinkedIn") },
                        leadingIcon = { Icon(Icons.Default.Link, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = github,
                        onValueChange = { github = it },
                        label = { Text("رابط GitHub") },
                        leadingIcon = { Icon(Icons.Default.Code, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = portfolio,
                        onValueChange = { portfolio = it },
                        label = { Text("رابط Portfolio / موقع الأعمال") },
                        leadingIcon = { Icon(Icons.Default.Public, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Section 3: Work Preferences
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "3. تفضيلات العمل والانتقال والسفر",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                }
                item {
                    Text("نوع العمل المطلوب (Work Type):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        workTypes.forEach { type ->
                            FilterChip(
                                selected = workType == type,
                                onClick = { workType = type },
                                label = { Text(type, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                item {
                    Text("الاستعداد للانتقال (Relocation):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        relocationOptions.forEach { opt ->
                            FilterChip(
                                selected = relocation == opt,
                                onClick = { relocation = opt },
                                label = { Text(opt, fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                item {
                    Text("الاستعداد للسفر (Travel):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        travelOptions.forEach { opt ->
                            FilterChip(
                                selected = travel == opt,
                                onClick = { travel = opt },
                                label = { Text(opt, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                // Section 4: Summary
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "4. النبذة المهنية (Professional Summary)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("النبذة المهنية الشاملة") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val expInt = yearsOfExp.toIntOrNull() ?: profile.yearsOfExperience
                    val resolvedLocation = when {
                        city.isNotBlank() && country.isNotBlank() -> "$city, $country"
                        country.isNotBlank() -> country
                        else -> profile.location
                    }
                    onSave(
                        profile.copy(
                            fullName = name,
                            fullNameEn = nameEn,
                            headline = headline,
                            targetRole = targetRole,
                            yearsOfExperience = expInt,
                            email = email,
                            phone = phone,
                            country = country,
                            city = city,
                            location = resolvedLocation,
                            linkedinUrl = linkedin,
                            githubUrl = github,
                            portfolioUrl = portfolio,
                            workType = workType,
                            relocationPreference = relocation,
                            travelPreference = travel,
                            summary = summary
                        )
                    )
                }
            ) {
                Text("حفظ التغييرات / Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء / Cancel") }
        }
    )
}

@Composable
private fun AddExperienceDialog(
    onDismiss: () -> Unit,
    onSave: (ExperienceEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var isCurrent by remember { mutableStateOf(false) }
    var achievements by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة خبرة مهنية / Add Experience") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("المسمى الوظيفي / Job Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("اسم الشركة / Company") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("البداية (2022)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("النهاية (2024)") },
                        enabled = !isCurrent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isCurrent, onCheckedChange = { isCurrent = it })
                    Text("أعمل هنا حالياً / Current Role", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = achievements,
                    onValueChange = { achievements = it },
                    label = { Text("الإنجازات والمهام (نقطة في كل سطر)") },
                    placeholder = { Text("• قاد تحسين أداء النظام بنسبة 30%\n• أطلق ميزة جديدة خدمت 100k مستخدم") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && company.isNotBlank()) {
                        onSave(
                            ExperienceEntity(
                                jobTitle = title,
                                company = company,
                                location = location,
                                startDate = startDate,
                                endDate = if (isCurrent) "" else endDate,
                                isCurrent = isCurrent,
                                achievements = achievements
                            )
                        )
                    }
                }
            ) {
                Text("إضافة / Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddEducationDialog(
    onDismiss: () -> Unit,
    onSave: (EducationEntity) -> Unit
) {
    var degree by remember { mutableStateOf("بكالوريوس (Bachelor's)") }
    var institution by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var field by remember { mutableStateOf("") }
    var startYear by remember { mutableStateOf("") }
    var graduationYear by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var studyStatus by remember { mutableStateOf("متخرج / Graduated") }
    var isPostgraduate by remember { mutableStateOf(false) }

    val degreePresets = listOf(
        "بكالوريوس (Bachelor's)",
        "ماجستير (Master's)",
        "دكتوراه (PhD)",
        "دبلوم (Diploma)",
        "دراسات عليا (Postgraduate)",
        "شهادة مهنية متقدمة"
    )

    val statusPresets = listOf(
        "متخرج / Graduated",
        "قيد الدراسة / In Progress",
        "متوقف / Paused"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = IndigoPrimary)
                Text("إضافة مؤهل تعليمي / Add Education", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("الدرجة الأكاديمية (Degree):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        degreePresets.forEach { deg ->
                            FilterChip(
                                selected = degree == deg,
                                onClick = {
                                    degree = deg
                                    if (deg.contains("ماجستير") || deg.contains("دكتوراه") || deg.contains("دراسات عليا") || deg.contains("Master") || deg.contains("PhD") || deg.contains("Postgraduate")) {
                                        isPostgraduate = true
                                    }
                                },
                                label = { Text(deg, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = degree,
                        onValueChange = { degree = it },
                        label = { Text("الدرجة أو المسمى المخصص") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = institution,
                        onValueChange = { institution = it },
                        label = { Text("الجامعة أو المعهد الأكاديمي / University") },
                        leadingIcon = { Icon(Icons.Default.AccountBalance, null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = faculty,
                        onValueChange = { faculty = it },
                        label = { Text("الكلية (مثل: كلية الحاسبات والمعلومات / Faculty)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = field,
                        onValueChange = { field = it },
                        label = { Text("التخصص الدقيق (مثل: هندسة البرمجيات / Major)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = startYear,
                            onValueChange = { startYear = it },
                            label = { Text("سنة البداية (2018)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = graduationYear,
                            onValueChange = { graduationYear = it },
                            label = { Text("سنة التخرج (2022)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = grade,
                        onValueChange = { grade = it },
                        label = { Text("التقدير أو المعدل (ممتاز / 3.8 من 4 / First Class)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("حالة الدراسة (Study Status):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        statusPresets.forEach { st ->
                            FilterChip(
                                selected = studyStatus == st,
                                onClick = { studyStatus = st },
                                label = { Text(st, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isPostgraduate = !isPostgraduate }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(checked = isPostgraduate, onCheckedChange = { isPostgraduate = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("مؤهل دراسات عليا (Postgraduate Degree)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("ماجستير / دكتوراه / دبلومات تخصصية عليا", style = MaterialTheme.typography.labelSmall, color = Slate400)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (degree.isNotBlank() && institution.isNotBlank()) {
                        onSave(
                            EducationEntity(
                                degree = degree,
                                institution = institution,
                                faculty = faculty,
                                fieldOfStudy = field,
                                startYear = startYear,
                                graduationYear = graduationYear,
                                grade = grade,
                                studyStatus = studyStatus,
                                isPostgraduate = isPostgraduate
                            )
                        )
                    }
                }
            ) {
                Text("إضافة المؤهل / Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء / Cancel") }
        }
    )
}

@Composable
private fun AddSkillDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Technical") }
    var proficiency by remember { mutableStateOf("Advanced") }

    val categories = listOf("Technical", "Soft", "Tool", "Language")
    val proficiencies = listOf("Beginner", "Intermediate", "Advanced", "Expert")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مهارة جديدة / Add Skill") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المهارة (Kotlin, Leadership...)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("التصنيف:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                Text("مستوى الإتقان:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    proficiencies.forEach { prof ->
                        FilterChip(
                            selected = proficiency == prof,
                            onClick = { proficiency = prof },
                            label = { Text(prof, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name, category, proficiency) }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddProjectDialog(
    onDismiss: () -> Unit,
    onSave: (ProjectEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var technologies by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مشروع عملي / Add Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان المشروع") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("وصف المشروع والأثر") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = technologies, onValueChange = { technologies = it }, label = { Text("التقنيات المستخدمة") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onSave(ProjectEntity(title = title, description = description, technologies = technologies)) }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddCertDialog(
    onDismiss: () -> Unit,
    onSave: (CertificationEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var issuer by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة شهادة مهنية / Add Certification") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الشهادة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = issuer, onValueChange = { issuer = it }, label = { Text("الجهة المانحة (Google, AWS...)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("تاريخ الإصدار (2023)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(CertificationEntity(name = name, issuer = issuer, issueDate = date)) }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddCourseDialog(
    onDismiss: () -> Unit,
    onSave: (CourseEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("40") }
    var skills by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة دورة تدريبية / Add Course") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الدورة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = provider, onValueChange = { provider = it }, label = { Text("الجهة / المنصة (Coursera, Udemy...)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = instructor, onValueChange = { instructor = it }, label = { Text("المدرب (اختياري)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("عدد الساعات") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("المهارات المكتسبة") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        CourseEntity(
                            courseName = name,
                            provider = provider,
                            instructor = instructor,
                            completionDate = date,
                            hours = hours.toIntOrNull() ?: 0,
                            acquiredSkills = skills
                        )
                    )
                }
            }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddLanguageDialog(
    onDismiss: () -> Unit,
    onSave: (LanguageProficiencyEntity) -> Unit
) {
    var name by remember { mutableStateOf("العربية") }
    var proficiency by remember { mutableStateOf("Native") }
    var reading by remember { mutableStateOf("Native") }
    var writing by remember { mutableStateOf("Native") }
    var speaking by remember { mutableStateOf("Native") }
    var listening by remember { mutableStateOf("Native") }

    val levels = listOf("Beginner", "Intermediate", "Advanced", "Fluent", "Native")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة لغة / Add Language") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم اللغة (العربية، English...)") }, modifier = Modifier.fillMaxWidth())
                Text("المستوى العام:", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    levels.take(4).forEach { lvl ->
                        FilterChip(
                            selected = proficiency == lvl,
                            onClick = { proficiency = lvl },
                            label = { Text(lvl, fontSize = 10.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = reading, onValueChange = { reading = it }, label = { Text("القراءة") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = writing, onValueChange = { writing = it }, label = { Text("الكتابة") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = speaking, onValueChange = { speaking = it }, label = { Text("المحادثة") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = listening, onValueChange = { listening = it }, label = { Text("الاستماع") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        LanguageProficiencyEntity(
                            languageName = name,
                            proficiencyLevel = proficiency,
                            readingLevel = reading,
                            writingLevel = writing,
                            speakingLevel = speaking,
                            listeningLevel = listening
                        )
                    )
                }
            }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddAwardDialog(
    onDismiss: () -> Unit,
    onSave: (ActivityAwardEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Award") } // Award, Volunteer, Activity, Leadership
    var org by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    val types = listOf("Award", "Volunteer", "Activity", "Leadership")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة جائزة أو نشاط تطوعي") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان / الجائزة / المبادرة") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t, fontSize = 10.sp) }
                        )
                    }
                }
                OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("الجهة / المنظمة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ (2024)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("تفاصيل الإنجاز / الأثر") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        ActivityAwardEntity(
                            title = title,
                            type = type,
                            organization = org,
                            date = date,
                            description = desc
                        )
                    )
                }
            }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
