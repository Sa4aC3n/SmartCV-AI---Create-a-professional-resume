package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CandidateProfileFull
import com.example.data.model.MissingSeverity
import com.example.data.model.ProfileReadinessReport
import com.example.ui.theme.*

/**
 * Represents a key milestone in the CV completion workflow
 */
data class CvWorkflowStep(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector,
    val weightPercent: Int,
    val isCompleted: Boolean,
    val description: String,
    val actionLabel: String,
    val onAction: () -> Unit
)

/**
 * A smooth animated progress bar for the CV building workflow.
 * Shows the user their real-time completion percentage, remaining profile gaps,
 * and next actionable steps with fluid spring/tween animations and vibrant visual states.
 */
@Composable
fun CvWorkflowProgressBar(
    profile: CandidateProfileFull,
    readiness: ProfileReadinessReport,
    onNavigateToSection: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    val percentage = readiness.readinessPercentage.coerceIn(0, 100)
    val remainingPercentage = 100 - percentage

    // Smooth fluid animated progress value
    val animatedProgress by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = tween(
            durationMillis = 1100,
            easing = FastOutSlowInEasing
        ),
        label = "WorkflowProgressAnimation"
    )

    // Dynamic gradient & colors depending on completion tier
    val progressGradient = when {
        percentage >= 85 -> Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF059669))) // Emerald
        percentage >= 65 -> Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF3B82F6))) // Indigo to Blue
        percentage >= 40 -> Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))) // Amber
        else -> Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316))) // Rose to Orange
    }

    val statusBadgeBg = when {
        percentage >= 85 -> EmeraldAccent.copy(alpha = 0.15f)
        percentage >= 65 -> IndigoLight.copy(alpha = 0.2f)
        percentage >= 40 -> AmberWarning.copy(alpha = 0.15f)
        else -> Color(0xFFEF4444).copy(alpha = 0.15f)
    }

    val statusBadgeTextColor = when {
        percentage >= 85 -> EmeraldDark
        percentage >= 65 -> IndigoPrimary
        percentage >= 40 -> AmberDark
        else -> Color(0xFFDC2626)
    }

    val statusTitle = when {
        percentage >= 100 -> "جاهز للتصدير والتقديم بنسبة 100% 🎉"
        percentage >= 85 -> "سيرة ذاتية متكاملة وقوية جداً ✨"
        percentage >= 65 -> "مستوى جيد، يتبقى القليل للاكتمال 🚀"
        percentage >= 40 -> "سيرة ذاتية قيد الإعداد (أكمل الأقسام الأساسية) 📝"
        else -> "الملف بحاجة إلى استكمال البيانات الأساسية ⚠️"
    }

    // Evaluate workflow milestones
    val hasBasics = profile.profile.fullName.isNotBlank() && profile.profile.headline.isNotBlank() &&
            (profile.profile.email.isNotBlank() || profile.profile.phone.isNotBlank())
    val hasSummary = profile.profile.summary.length >= 50
    val hasExperience = profile.experiences.isNotEmpty()
    val hasEducation = profile.educations.isNotEmpty()
    val hasSkills = profile.skills.size >= 3

    val workflowSteps = remember(profile, readiness) {
        listOf(
            CvWorkflowStep(
                id = "basics",
                titleAr = "البيانات والاتصال",
                titleEn = "Contact Info",
                icon = Icons.Default.Person,
                weightPercent = 20,
                isCompleted = hasBasics,
                description = if (hasBasics) "مكتمل (الاسم والاتصال)" else "مطلوب: الاسم، المسمى والبريد/الهاتف",
                actionLabel = "تعديل",
                onAction = { onNavigateToSection("basics") }
            ),
            CvWorkflowStep(
                id = "summary",
                titleAr = "النبذة المهنية",
                titleEn = "Summary",
                icon = Icons.Default.Article,
                weightPercent = 15,
                isCompleted = hasSummary,
                description = if (hasSummary) "نبذة مجهزة بشكل واضح" else "مطلوب: ملخص مهني لا يقل عن 50 حرفاً",
                actionLabel = "كتابة",
                onAction = { onNavigateToSection("summary") }
            ),
            CvWorkflowStep(
                id = "experience",
                titleAr = "الخبرات العملية",
                titleEn = "Experience",
                icon = Icons.Default.Work,
                weightPercent = 25,
                isCompleted = hasExperience,
                description = if (hasExperience) "${profile.experiences.size} خبرات مضافة" else "أضف خبراتك الوظيفية وإنجازاتك",
                actionLabel = "إضافة خبرة",
                onAction = { onNavigateToSection("experience") }
            ),
            CvWorkflowStep(
                id = "education",
                titleAr = "المؤهل العلمي",
                titleEn = "Education",
                icon = Icons.Default.School,
                weightPercent = 15,
                isCompleted = hasEducation,
                description = if (hasEducation) "${profile.educations.size} مؤهلات مضافة" else "أضف درجتك العلمية والجامعة",
                actionLabel = "إضافة مؤهل",
                onAction = { onNavigateToSection("education") }
            ),
            CvWorkflowStep(
                id = "skills",
                titleAr = "المهارات (3+)",
                titleEn = "Key Skills",
                icon = Icons.Default.Star,
                weightPercent = 25,
                isCompleted = hasSkills,
                description = if (hasSkills) "${profile.skills.size} مهارات مسجلة" else "أضف 3 مهارات تقنية أو لينة على الأقل",
                actionLabel = "إضافة مهارات",
                onAction = { onNavigateToSection("skills") }
            )
        )
    }

    val completedCount = workflowSteps.count { it.isCompleted }
    val totalCount = workflowSteps.size

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cv_workflow_progress_bar_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (percentage >= 85) EmeraldAccent.copy(alpha = 0.35f) else IndigoPrimary.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Title & Completion %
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(IndigoPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Workflow Progress",
                            tint = IndigoPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "مستوى اكتمال السيرة الذاتية",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = statusBadgeBg
                            ) {
                                Text(
                                    text = "$completedCount من $totalCount مراحل",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusBadgeTextColor
                                )
                            }
                        }
                        Text(
                            text = if (remainingPercentage > 0) "يتبقى $remainingPercentage% لتجهيز ملفك بنسبة 100%" else "تم استكمال كل الأقسام المطلوبة!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Percentage Badge
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusBadgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Smooth Animated Progress Track & Indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Slate200.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f))
                        .clip(RoundedCornerShape(6.dp))
                        .background(progressGradient)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Status message & expand button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isExpanded) "إخفاء التفاصيل" else "عرض المهام المتبقية (${totalCount - completedCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndigoPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand Steps",
                        tint = IndigoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Expanded Breakdown: Step-by-Step Milestones
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Divider(color = Slate200.copy(alpha = 0.5f))

                    workflowSteps.forEach { step ->
                        WorkflowStepItem(
                            step = step,
                            onClickAction = {
                                step.onAction()
                            }
                        )
                    }

                    // Quick Summary of missing items if any
                    if (readiness.missingItems.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberWarning.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, AmberWarning.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = AmberWarning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "نصيحة: إضافة الأقسام المتبقية يرفع فوراً فرص اجتياز فلاتر الـ ATS ومطابقة الوظائف بنسبة تصل إلى +40%",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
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

@Composable
private fun WorkflowStepItem(
    step: CvWorkflowStep,
    onClickAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = if (step.isCompleted) EmeraldAccent.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp,
            if (step.isCompleted) EmeraldAccent.copy(alpha = 0.3f) else Slate200.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Status icon circle
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (step.isCompleted) EmeraldAccent else Slate300),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (step.isCompleted) Icons.Default.Check else step.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = step.titleAr,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "(${step.titleEn})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = if (step.isCompleted) EmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!step.isCompleted) {
                OutlinedButton(
                    onClick = onClickAction,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IndigoPrimary.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = step.actionLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldAccent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "مكتمل ✓",
                        color = EmeraldDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
