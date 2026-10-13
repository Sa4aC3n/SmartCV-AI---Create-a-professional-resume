package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.document.ExportedFileResult
import com.example.data.document.ResumeExportManager
import com.example.data.model.*
import com.example.ui.theme.*

/**
 * High-End Action Bar: [ معاينة | تعديل | حفظ | تصدير ]
 */
@Composable
fun ResumeWorkflowActionBar(
    onPreviewClick: () -> Unit,
    onEditClick: () -> Unit,
    onSaveClick: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("resume_workflow_action_bar"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Preview Button (معاينة)
            FilledTonalButton(
                onClick = onPreviewClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("workflow_preview_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SkyInfo.copy(alpha = 0.15f),
                    contentColor = SkyInfo
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Visibility, contentDescription = "Preview", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("معاينة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // 2. Edit Button (تعديل)
            FilledTonalButton(
                onClick = onEditClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("workflow_edit_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = AmberWarning.copy(alpha = 0.15f),
                    contentColor = AmberWarning
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تعديل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // 3. Save Button (حفظ)
            FilledTonalButton(
                onClick = onSaveClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("workflow_save_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = IndigoPrimary.copy(alpha = 0.15f),
                    contentColor = IndigoPrimary
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = "Save", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("حفظ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // 4. Export Primary Button (تصدير)
            Button(
                onClick = onExportClick,
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("workflow_export_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldAccent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = "Export", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تصدير CV", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Main Export Buttons (Word DOCX, PDF, JPG) with icons, clear format name, and loading indicators.
 */
@Composable
fun PrimaryExportButtonsGrid(
    isExporting: Boolean,
    onExportFormat: (ExportFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // PDF Button
            ExportCardButton(
                title = "تصدير PDF",
                formatExt = ".pdf",
                subtitle = "جودة طباعة A4 عالية",
                iconEmoji = "📕",
                iconVector = Icons.Default.PictureAsPdf,
                tintColor = Color(0xFFE11D48),
                isExporting = isExporting,
                modifier = Modifier.weight(1f),
                testTag = "export_pdf_button",
                onClick = { onExportFormat(ExportFormat.PDF) }
            )

            // Word DOCX Button
            ExportCardButton(
                title = "تصدير Word",
                formatExt = ".docx",
                subtitle = "ملف مفتوح قابل للتحرير",
                iconEmoji = "📄",
                iconVector = Icons.Default.Description,
                tintColor = Color(0xFF2563EB),
                isExporting = isExporting,
                modifier = Modifier.weight(1f),
                testTag = "export_docx_button",
                onClick = { onExportFormat(ExportFormat.DOCX) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // JPG Image Button
            ExportCardButton(
                title = "تصدير صورة",
                formatExt = ".jpg",
                subtitle = "للمشاركة على واتساب",
                iconEmoji = "🖼️",
                iconVector = Icons.Default.Image,
                tintColor = Color(0xFF059669),
                isExporting = isExporting,
                modifier = Modifier.weight(1f),
                testTag = "export_jpg_button",
                onClick = { onExportFormat(ExportFormat.JPG) }
            )

            // PNG Lossless Image Button
            ExportCardButton(
                title = "صورة فائقة",
                formatExt = ".png",
                subtitle = "دقة نقية عالية الجودة",
                iconEmoji = "🎨",
                iconVector = Icons.Default.PhotoLibrary,
                tintColor = Color(0xFF7C3AED),
                isExporting = isExporting,
                modifier = Modifier.weight(1f),
                testTag = "export_png_button",
                onClick = { onExportFormat(ExportFormat.PNG) }
            )
        }
    }
}

@Composable
private fun ExportCardButton(
    title: String,
    formatExt: String,
    subtitle: String,
    iconEmoji: String,
    iconVector: ImageVector,
    tintColor: Color,
    isExporting: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        enabled = !isExporting,
        modifier = modifier
            .testTag(testTag)
            .height(86.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, tintColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tintColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(iconEmoji, fontSize = 20.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = tintColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = formatExt,
                            color = tintColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Bottom Sheet / Dialog for selecting additional formats like HTML, TXT, JSON.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportBottomSheet(
    onDismiss: () -> Unit,
    onFormatSelected: (ExportFormat) -> Unit,
    isExporting: Boolean
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, tint = EmeraldAccent)
                    }
                    Text(
                        text = "اختر صيغة تصدير السيرة الذاتية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Text(
                text = "جميع الصيغ تدعم اللغة العربية والإنجليزية وتعتمد على نفس التصميم المختار لضمان أعلى توافق ونتائج ATS احترافية.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider(color = Slate200.copy(alpha = 0.5f))

            // Primary 3 Formats
            PrimaryExportButtonsGrid(
                isExporting = isExporting,
                onExportFormat = {
                    onFormatSelected(it)
                    onDismiss()
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text("صيغ إضافية متقدمة:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(ExportFormat.HTML, ExportFormat.TXT, ExportFormat.JSON).forEach { fmt ->
                    OutlinedButton(
                        onClick = {
                            onFormatSelected(fmt)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        Text(fmt.iconEmoji, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(fmt.extension.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Success Dialog after generating file, providing Open, Share, and metadata details.
 */
@Composable
fun ExportSuccessDialog(
    result: ExportedFileResult,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(EmeraldAccent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = EmeraldAccent)
                }
                Text("تم إنشاء الملف بنجاح! 🎉", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = result.fileName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = result.format.extension.uppercase(),
                                    color = EmeraldDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Divider(color = Slate200.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("حجم الملف:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(result.formattedSize, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }

                        if (result.format == ExportFormat.PDF) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("عدد الصفحات:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${result.pageCount} صفحة A4", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Text(
                    text = "الملف جاهز ومحفوظ في وحدة التخزين المؤقتة، يمكنك فتحه مباشرة أو مشاركته عبر واتساب وتطبيقات العمل:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    ResumeExportManager.shareFile(context, result, "مشاركة السيرة الذاتية - ${result.fileName}")
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مشاركة عبر التطبيقات 📲")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    ResumeExportManager.openFile(context, result)
                    onDismiss()
                }
            ) {
                Icon(Icons.Default.OpenInNew, contentDescription = "Open", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("فتح الملف")
            }
        }
    )
}

/**
 * Export Progress Dialog during background conversion
 */
@Composable
fun ExportProgressDialog(message: String) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = EmeraldAccent,
                    strokeWidth = 3.5.dp
                )
                Text(
                    text = message.ifBlank { "جاري تجهيز وتنسيق المستند..." },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "يتم تطبيق التنسيق والخطوط ومعايير ATS الآن...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Preview Before Export Dialog:
 * Displays full visual presentation with template switcher, live zoom/scroll, and direct export triggers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeLivePreviewDialog(
    profile: CandidateProfileFull,
    targetJob: String,
    companyName: String,
    selectedTemplate: ResumeTemplate,
    selectedLanguage: String,
    onTemplateChanged: (ResumeTemplate) -> Unit,
    onExportFormat: (ExportFormat) -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = selectedLanguage == "ar"
    val name = if (isAr) profile.profile.fullName.ifBlank { "الاسم الكامل" }
               else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
    val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (isAr) "المسمى المهني" else "Professional Title" } }

    val (primaryColorHex, accentColorHex) = when (selectedTemplate) {
        ResumeTemplate.STRICT_ATS -> Pair(Color(0xFF1E293B), Color(0xFF475569))
        ResumeTemplate.MODERN_PROFESSIONAL -> Pair(Color(0xFF4F46E5), Color(0xFF06B6D4))
        ResumeTemplate.EXECUTIVE_LEADERSHIP -> Pair(Color(0xFF0F172A), Color(0xFFB45309))
        ResumeTemplate.TECHNICAL_DEV -> Pair(Color(0xFF0284C7), Color(0xFF10B981))
        ResumeTemplate.ACADEMIC_RESEARCH -> Pair(Color(0xFF1E3A8A), Color(0xFF64748B))
        ResumeTemplate.FRESH_GRADUATE -> Pair(Color(0xFF0D9488), Color(0xFF6366F1))
        ResumeTemplate.SALES_MARKETING -> Pair(Color(0xFFE11D48), Color(0xFFF59E0B))
        ResumeTemplate.FINANCE_BANKING -> Pair(Color(0xFF15803D), Color(0xFF0F172A))
        ResumeTemplate.HEALTHCARE -> Pair(Color(0xFF0284C7), Color(0xFF059669))
        ResumeTemplate.HR_TALENT -> Pair(Color(0xFF7C3AED), Color(0xFFDB2777))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top Bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = EmeraldAccent)
                            Column {
                                Text(
                                    text = "معاينة السيرة الذاتية قبل التصدير",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "مطابقة 100% للتصميم ومقاس ورقة A4",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                // Template Switcher inside Preview
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ResumeTemplate.values()) { tmpl ->
                        FilterChip(
                            selected = selectedTemplate == tmpl,
                            onClick = { onTemplateChanged(tmpl) },
                            label = { Text(tmpl.titleAr, fontSize = 11.sp) }
                        )
                    }
                }

                // Scrollable Live Resume Sheet (Simulating real A4 page)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Slate100, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Resume Header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(primaryColorHex.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                    .border(1.dp, primaryColorHex.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = name,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = primaryColorHex
                                    )
                                    Text(
                                        text = title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColorHex
                                    )
                                    Text(
                                        text = "${profile.profile.email}  |  ${profile.profile.phone}  |  ${if (profile.profile.city.isNotBlank()) "${profile.profile.city}, ${profile.profile.country}" else profile.profile.location}",
                                        fontSize = 10.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }

                            // Summary Section
                            PreviewSection(title = if (isAr) "النبذة المهنية" else "Professional Summary", color = primaryColorHex) {
                                Text(
                                    text = profile.profile.summary.ifBlank { "محترف متمرس في تحقيق نتائج استثنائية وبناء حلول برمجية عالية الأداء." },
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = Slate700
                                )
                            }

                            // Skills Section
                            if (profile.skills.isNotEmpty()) {
                                PreviewSection(title = if (isAr) "المهارات والكفاءات" else "Core Competencies", color = primaryColorHex) {
                                    Text(
                                        text = profile.skills.joinToString("   •   ") { it.name },
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Slate800
                                    )
                                }
                            }

                            // Experience Section
                            if (profile.experiences.isNotEmpty()) {
                                PreviewSection(title = if (isAr) "الخبرات المهنية" else "Professional Experience", color = primaryColorHex) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        profile.experiences.forEach { exp ->
                                            val end = if (exp.isCurrent) (if (isAr) "حتى الآن" else "Present") else exp.endDate
                                            Column {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("${exp.jobTitle} — ${exp.company}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate900)
                                                    Text("${exp.startDate} - $end", fontSize = 10.sp, color = Slate600)
                                                }
                                                exp.achievements.lines().filter { it.isNotBlank() }.forEach { line ->
                                                    Text("• ${line.removePrefix("-").removePrefix("•").trim()}", fontSize = 10.sp, color = Slate700)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Education Section
                            if (profile.educations.isNotEmpty()) {
                                PreviewSection(title = if (isAr) "التعليم الأكاديمي" else "Education", color = primaryColorHex) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        profile.educations.forEach { edu ->
                                            val gpa = if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""
                                            Text("• ${edu.degree} in ${edu.fieldOfStudy} — ${edu.institution} (${edu.graduationYear})$gpa", fontSize = 10.sp, color = Slate800)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Instant Bottom Export Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("تصدير هذه المعاينة مباشرة الآن:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onExportFormat(ExportFormat.PDF)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("📕 PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    onExportFormat(ExportFormat.DOCX)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("📄 Word", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    onExportFormat(ExportFormat.JPG)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("🖼️ JPG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSection(
    title: String,
    color: Color,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title.uppercase(),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Divider(color = color.copy(alpha = 0.3f), thickness = 1.dp)
        content()
    }
}
