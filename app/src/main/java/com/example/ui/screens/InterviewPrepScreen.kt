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
import com.example.data.model.CandidateProfileFull
import com.example.data.model.StarInterviewQuestion
import com.example.ui.components.CopyShareActionBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewPrepScreen(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    questions: List<StarInterviewQuestion>,
    isGenerating: Boolean,
    modifier: Modifier = Modifier
) {
    var jobTitle by remember { mutableStateOf(profile.profile.targetRole.ifBlank { "Senior Android Engineer" }) }
    var companyName by remember { mutableStateOf("TechCorp Global") }
    var jdContext by remember { mutableStateOf("Leading development, Clean Architecture, performance optimization, and problem solving.") }

    LaunchedEffect(Unit) {
        if (questions.isEmpty()) {
            viewModel.generateInterviewPrep(jobTitle, companyName, jdContext)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // --- 1. Header Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("interview_prep_header"),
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
                                .size(40.dp)
                                .background(IndigoPrimary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = IndigoPrimary)
                        }
                        Column {
                            Text(
                                text = "محاكي المقابلات الوظيفية (STAR Method)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تدرب على أسئلة المقابلات السلوكية والتقنية بنموذج STAR المثالي",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = jobTitle,
                            onValueChange = { jobTitle = it },
                            label = { Text("المسمى الوظيفي") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("اسم الشركة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.generateInterviewPrep(jobTitle, companyName, jdContext)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_interview_questions_button"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isGenerating && jobTitle.isNotBlank()
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("جاري استخراج الأسئلة النموذجية...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("توليد أسئلة وإجابات STAR مخصصة 🎯")
                        }
                    }
                }
            }
        }

        // --- 2. Questions List ---
        if (questions.isEmpty() && isGenerating) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = IndigoPrimary)
                }
            }
        } else {
            items(questions) { question ->
                StarQuestionCard(question = question)
            }
        }
    }
}

@Composable
private fun StarQuestionCard(
    question: StarInterviewQuestion
) {
    var expanded by remember { mutableStateOf(true) }
    var candidateNotes by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("star_question_card_${question.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Category & Expand
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (question.category) {
                        "Technical" -> IndigoPrimary.copy(alpha = 0.15f)
                        "Behavioral" -> EmeraldAccent.copy(alpha = 0.15f)
                        "Situational" -> SkyInfo.copy(alpha = 0.15f)
                        else -> AmberWarning.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = question.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (question.category) {
                            "Technical" -> IndigoPrimary
                            "Behavioral" -> EmeraldDark
                            "Situational" -> SkyInfo
                            else -> AmberWarning
                        }
                    )
                }

                IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = question.questionAr.ifBlank { question.questionEn },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (question.questionEn.isNotBlank() && question.questionAr.isNotBlank()) {
                Text(
                    text = question.questionEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (question.whyInterviewerAsks.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.HelpOutline, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("لماذا يسأل المقابِل هذا السؤال؟", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text(question.whyInterviewerAsks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    // STAR Breakdown
                    Text("نموذج الإجابة المثالي (STAR Model Answer):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = IndigoPrimary)

                    StarLetterItem(letter = "S", title = "Situation (الموقف والسياق)", content = question.situation)
                    StarLetterItem(letter = "T", title = "Task (المهمة والتحدي)", content = question.task)
                    StarLetterItem(letter = "A", title = "Action (الإجراءات العملية)", content = question.action)
                    StarLetterItem(letter = "R", title = "Result (النتيجة والأرقام)", content = question.result)

                    if (question.expertTip.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldAccent.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("نصيحة الخبير للإجابة:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                    Text(question.expertTip, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    // Notes for user practice
                    OutlinedTextField(
                        value = candidateNotes,
                        onValueChange = { candidateNotes = it },
                        label = { Text("ملاحظاتك وموقفك الشخصي للتدريب...") },
                        placeholder = { Text("سجل تفاصيل الموقف الذي ستحكيه في المقابلة...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    CopyShareActionBar(
                        textToCopy = "${question.questionAr}\n\nS: ${question.situation}\nT: ${question.task}\nA: ${question.action}\nR: ${question.result}\n\nنصيحة: ${question.expertTip}",
                        shareTitle = "سؤال مقابلة STAR"
                    )
                }
            }
        }
    }
}

@Composable
private fun StarLetterItem(
    letter: String,
    title: String,
    content: String
) {
    if (content.isBlank()) return

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(IndigoPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(letter, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(content, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
        }
    }
}
