package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CandidateProfileFull
import com.example.data.model.CoverLetterData
import com.example.data.model.LinkedInOptimizationData
import com.example.ui.components.CopyShareActionBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiToolsScreen(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    coverLetter: CoverLetterData?,
    linkedInData: LinkedInOptimizationData?,
    isGenerating: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Cover Letter, 1: LinkedIn Optimization, 2: AI Gateway & Spec Kit

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Tab Selector
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = IndigoPrimary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("خطاب التقديم", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                icon = { Icon(Icons.Default.MailOutline, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("LinkedIn", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                icon = { Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("AI Gateway", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                icon = { Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            0 -> CoverLetterTabContent(
                viewModel = viewModel,
                profile = profile,
                coverLetter = coverLetter,
                isGenerating = isGenerating
            )
            1 -> LinkedInTabContent(
                viewModel = viewModel,
                profile = profile,
                linkedInData = linkedInData,
                isGenerating = isGenerating
            )
            else -> AiGatewayTabContent()
        }
    }
}

@Composable
private fun AiGatewayTabContent() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            Icon(Icons.Default.Hub, contentDescription = null, tint = IndigoPrimary)
                        }
                        Column {
                            Text(
                                text = "معمارية AI Gateway ونظام الموديلات المتدرجة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "فصل التطبيق عن موديلات الـ AI لتحقيق أعلى سرعة وتوفير التكلفة بنسبة 80%+",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Divider(color = Slate200.copy(alpha = 0.4f))

                    Text("مستويات الموديلات (Tiered Models):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                    // Tier 1
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldAccent.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tier 1 — Cheap / Flash", fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text("تكلفة 0.05x | <500ms", fontSize = 11.sp, color = EmeraldDark, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "المهام: استخراج الكلمات المفتاحية، كشف اللغة، تصنيف البيانات، تحويل JSON، وتدقيق قواعد البيانات.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Tier 2
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SkyInfo.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SkyInfo.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tier 2 — Balanced / Pro", fontWeight = FontWeight.Bold, color = SkyInfo)
                                Text("تكلفة 1.0x | 1-2s", fontSize = 11.sp, color = SkyInfo, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "المهام: إعادة صياغة السيرة الذاتية، توليد خطابات التقديم، أسئلة مقابلات STAR، وتحسين LinkedIn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Tier 3
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AmberWarning.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tier 3 — Deep Reasoning / Premium", fontWeight = FontWeight.Bold, color = AmberDark)
                                Text("تفكير عميق | 3-5s", fontSize = 11.sp, color = AmberDark, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "المهام: استراتيجيات التدرج المهني للقياديين، معالجة الفجوات الزمنية المعقدة، ومحاكاة المقابلات الصعبة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Divider(color = Slate200.copy(alpha = 0.4f))

                    Text("طبقة الأمان والموثوقية (Zero-Hallucination Guard):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "• قاعدة صارمة: يُمنع اختراع أي شركة، شهادة، أو مهارة لم يوثقها المرشح.\n• التحقق التلقائي بمقارنة مخرجات الـ AI مع السجل المنظم قبل اعتمادها.\n• كاش فوري للنتائج يمنع تكرار الاستدعاء ويوفر الاستهلاك.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CoverLetterTabContent(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    coverLetter: CoverLetterData?,
    isGenerating: Boolean
) {
    var role by remember { mutableStateOf(profile.profile.targetRole.ifBlank { "Senior Android Engineer" }) }
    var company by remember { mutableStateOf("TechCorp Global") }
    var tone by remember { mutableStateOf("Professional & Persuasive") }
    var lang by remember { mutableStateOf("ar") }
    var jdSnippet by remember { mutableStateOf("Looking for an experienced engineer to lead mobile products and improve performance.") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مولد خطابات التقديم المخصصة (Cover Letter)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("المسمى الوظيفي") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("اسم الشركة") }, modifier = Modifier.weight(1f), singleLine = true)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ar" to "🇸🇦 عربي", "en" to "🇺🇸 English").forEach { (code, label) ->
                            FilterChip(
                                selected = lang == code,
                                onClick = { lang = code },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = jdSnippet,
                        onValueChange = { jdSnippet = it },
                        label = { Text("أبرز متطلبات الوظيفة (اختياري)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Button(
                        onClick = {
                            viewModel.generateCoverLetter(role, company, jdSnippet, tone, lang)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("generate_cover_letter_button"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isGenerating && role.isNotBlank() && company.isNotBlank()
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("جاري الصياغة...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("توليد خطاب التقديم بالذكاء الاصطناعي")
                        }
                    }
                }
            }
        }

        if (coverLetter != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("cover_letter_result_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "خطاب التقديم المكتمل لـ ${coverLetter.companyName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = coverLetter.fullText,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        CopyShareActionBar(
                            textToCopy = coverLetter.fullText,
                            shareTitle = "Cover Letter - ${coverLetter.targetRole}"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinkedInTabContent(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    linkedInData: LinkedInOptimizationData?,
    isGenerating: Boolean
) {
    var targetJob by remember { mutableStateOf(profile.profile.targetRole.ifBlank { "Senior Mobile Engineer" }) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("حزمة تحسين الحساب والظهور على LinkedIn", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("توليد العناوين الرئيسية، النبذة السردية (About)، ونقاط الإنجاز الجاذبة لمسؤولي التوظيف.", style = MaterialTheme.typography.bodySmall, color = Slate400)

                    OutlinedTextField(
                        value = targetJob,
                        onValueChange = { targetJob = it },
                        label = { Text("المسمى الوظيفي / الكلمة المفتاحية المستهدفة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = { viewModel.generateLinkedIn(targetJob) },
                        modifier = Modifier.fillMaxWidth().testTag("generate_linkedin_button"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isGenerating && targetJob.isNotBlank()
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("توليد مقترحات تحسين LinkedIn")
                        }
                    }
                }
            }
        }

        if (linkedInData != null) {
            // 1. Headlines
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("💡 مقترحات العنوان الرئيسي (Headline Options):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = IndigoPrimary)
                        linkedInData.headlineOptions.forEachIndexed { idx, option ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("${idx + 1}.", fontWeight = FontWeight.Bold, color = IndigoPrimary)
                                    Text(option, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 2. About Summary
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📝 النبذة التعريفية (About Section):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = IndigoPrimary)
                        
                        Text("النسخة العربية:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(linkedInData.aboutSummaryAr, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp), lineHeight = 19.sp)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("English Version:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(linkedInData.aboutSummaryEn, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp), lineHeight = 19.sp)
                        }

                        CopyShareActionBar(
                            textToCopy = "${linkedInData.aboutSummaryAr}\n\n---\n\n${linkedInData.aboutSummaryEn}",
                            shareTitle = "LinkedIn About Summary"
                        )
                    }
                }
            }

            // 3. Recommended Skills & Boost Tips
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("🚀 نصائح لزيادة التفاعل والظهور (Boost Tips):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                        linkedInData.profileBoostTips.forEach { tip ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("✓", color = EmeraldAccent, fontWeight = FontWeight.Bold)
                                Text(tip, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Divider(color = Slate200.copy(alpha = 0.4f))

                        Text("المهارات الموصى بتثبيتها (Top Skills to Feature):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            linkedInData.recommendedSkillTags.forEach { skill ->
                                AssistChip(onClick = {}, label = { Text(skill, fontSize = 11.sp) })
                            }
                        }
                    }
                }
            }
        }
    }
}
