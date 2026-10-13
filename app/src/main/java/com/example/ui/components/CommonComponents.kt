package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AtsRubricScore
import com.example.ui.theme.*

@Composable
fun ImportantNoticeBanner(
    modifier: Modifier = Modifier,
    customText: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("important_notice_banner"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AmberWarning.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Notice",
                    tint = AmberWarning,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "إشعار توضيحي هام / Transparency Notice",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = customText
                        ?: "مهم: ATS Score وJob Match Score تقديريان مبنيان على محرك تحليل شفاف وقابل للتفسير لمساعدتك في سد الفجوات، ولا يمثلان نتيجة فعلية لأي نظام ATS محدد ولا يضمنان الحصول على مقابلة أو وظيفة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun CircularScoreGauge(
    score: Int,
    label: String,
    subLabel: String = "",
    size: Dp = 100.dp,
    strokeWidth: Dp = 8.dp,
    primaryColor: Color = IndigoPrimary,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(durationMillis = 900),
        label = "ScoreProgress"
    )

    val gaugeColor = when {
        score >= 80 -> EmeraldAccent
        score >= 60 -> SkyInfo
        score >= 40 -> AmberWarning
        else -> Color(0xFFEF4444)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.testTag("score_gauge_$label")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.size(size)) {
                // Background Track
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.25f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
                // Progress
                drawArc(
                    color = gaugeColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$score%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (subLabel.isNotBlank()) {
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AtsRubricBreakdownCard(
    rubric: AtsRubricScore,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ats_rubric_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = IndigoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "تقييم الـ ATS الشامل (Rubric)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (rubric.overallScore >= 80) EmeraldAccent.copy(alpha = 0.15f) else AmberWarning.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = rubric.tierLabel,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rubric.overallScore >= 80) EmeraldDark else AmberWarning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "انقر لعرض تفصيل الـ 8 محاور الأساسية",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sub = rubric.subScores
                    RubricItem(title = "1. مطابقة الكلمات المفتاحية (Keywords)", score = sub.keywords, maxScore = 100, icon = Icons.Default.Key)
                    RubricItem(title = "2. مطابقة المسمى المستهدف (Job Title)", score = sub.jobTitleMatch, maxScore = 100, icon = Icons.Default.Badge)
                    RubricItem(title = "3. تغطية المهارات الأساسية (Skills)", score = sub.skillsMatch, maxScore = 100, icon = Icons.Default.CheckCircle)
                    RubricItem(title = "4. ملاءمة الخبرات العملية (Experience)", score = sub.experienceRelevance, maxScore = 100, icon = Icons.Default.Work)
                    RubricItem(title = "5. سهولة القراءة الآلية (Readability)", score = sub.readability, maxScore = 100, icon = Icons.Default.MenuBook)
                    RubricItem(title = "6. سلامة الهيكلية والأقسام (Structure)", score = sub.structure, maxScore = 100, icon = Icons.Default.ViewAgenda)
                    RubricItem(title = "7. معايير التنسيق (Formatting)", score = sub.formatting, maxScore = 100, icon = Icons.Default.FormatAlignLeft)
                    RubricItem(title = "8. اتساق التواريخ والبيانات (Consistency)", score = sub.consistency, maxScore = 100, icon = Icons.Default.DoneAll)

                    Divider(modifier = Modifier.padding(vertical = 4.dp), color = Slate200.copy(alpha = 0.3f))
                    Text(
                        text = rubric.breakdownExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun JobMatchBreakdownCard(
    matchSubScores: com.example.data.model.JobMatchSubScores,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("job_match_breakdown_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Scoreboard,
                        contentDescription = null,
                        tint = IndigoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "تفصيل محاور مطابقة الوظيفة (Job Match Breakdown)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تحليل نسب التطابق عبر 6 أبعاد وظيفية",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RubricItem(title = "نسبة مطابقة المهارات (Skills Match)", score = matchSubScores.skillsMatchPercentage, maxScore = 100, icon = Icons.Default.Check)
                    RubricItem(title = "نسبة مطابقة الخبرات (Experience Match)", score = matchSubScores.experienceMatchPercentage, maxScore = 100, icon = Icons.Default.WorkHistory)
                    RubricItem(title = "نسبة مطابقة التعليم (Education Match)", score = matchSubScores.educationMatchPercentage, maxScore = 100, icon = Icons.Default.School)
                    RubricItem(title = "نسبة مطابقة الشهادات والدورات (Certifications)", score = matchSubScores.certificationMatchPercentage, maxScore = 100, icon = Icons.Default.WorkspacePremium)
                    RubricItem(title = "نسبة مطابقة المسؤوليات (Responsibilities)", score = matchSubScores.responsibilitiesMatchPercentage, maxScore = 100, icon = Icons.Default.FactCheck)
                    RubricItem(title = "نسبة مطابقة مجال الصناعة (Industry Alignment)", score = matchSubScores.industryMatchPercentage, maxScore = 100, icon = Icons.Default.BusinessCenter)
                }
            }
        }
    }
}

@Composable
private fun RubricItem(
    title: String,
    score: Int,
    maxScore: Int,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = IndigoPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text(
            text = "$score / $maxScore",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (score >= (maxScore * 0.7)) EmeraldAccent else AmberWarning
        )
    }
}

@Composable
fun SkillBadgeChip(
    skillName: String,
    type: String = "MATCHED", // MATCHED, PARTIAL, MISSING
    onDelete: (() -> Unit)? = null
) {
    val (bg, textColor, icon) = when (type) {
        "MATCHED" -> Triple(EmeraldAccent.copy(alpha = 0.15f), EmeraldDark, Icons.Default.CheckCircle)
        "PARTIAL" -> Triple(SkyInfo.copy(alpha = 0.15f), SkyInfo, Icons.Default.ChangeCircle)
        else -> Triple(AmberWarning.copy(alpha = 0.15f), AmberWarning, Icons.Default.AddCircleOutline)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = skillName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            if (onDelete != null) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete",
                    tint = textColor,
                    modifier = Modifier
                        .size(14.dp)
                        .clickable { onDelete() }
                )
            }
        }
    }
}

@Composable
fun CopyShareActionBar(
    textToCopy: String,
    shareTitle: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText(shareTitle, textToCopy)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "تم النسخ إلى الحافظة / Copied to Clipboard", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.testTag("copy_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("نسخ / Copy", fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = {
                val sendIntent: Intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, textToCopy)
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, shareTitle)
                context.startActivity(shareIntent)
            },
            modifier = Modifier.testTag("share_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("مشاركة / Share", fontSize = 12.sp)
        }
    }
}
