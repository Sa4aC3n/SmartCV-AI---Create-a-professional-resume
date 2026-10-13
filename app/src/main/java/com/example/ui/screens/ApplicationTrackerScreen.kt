package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.local.JobApplicationEntity
import com.example.data.model.ApplicationPackageBundle
import com.example.data.model.CandidateProfileFull
import com.example.ui.components.CopyShareActionBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationTrackerScreen(
    viewModel: CareerViewModel,
    profile: CandidateProfileFull,
    applications: List<JobApplicationEntity>,
    applicationPackage: ApplicationPackageBundle?,
    isGenerating: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showPackageDialog by remember { mutableStateOf(false) }

    val filteredApps = remember(applications, selectedFilter) {
        if (selectedFilter == "ALL") applications
        else applications.filter { it.status.equals(selectedFilter, ignoreCase = true) }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_application_fab"),
                containerColor = IndigoPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("إضافة وظيفة جديدة")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
        ) {
            // --- 1. Header Card ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = IndigoPrimary)
                            }
                            Column {
                                Text(
                                    text = "متابعة طلبات التوظيف وحزم التقديم",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "إدارة طلباتك وتصدير حزم التقديم المخصصة (Application Package)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // --- 2. Filter Pills ---
            item {
                val filterOptions = listOf(
                    "ALL" to "الكل (${applications.size})",
                    "SAVED" to "محفوظة",
                    "APPLIED" to "تم التقديم",
                    "INTERVIEW" to "مقابلة 🎯",
                    "OFFER" to "عرض وظيفي 🎉",
                    "REJECTED" to "مرفوضة"
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filterOptions) { (key, label) ->
                        FilterChip(
                            selected = selectedFilter == key,
                            onClick = { selectedFilter = key },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // --- 3. Application Cards List ---
            if (filteredApps.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Inbox, contentDescription = null, tint = Slate400, modifier = Modifier.size(40.dp))
                            Text("لا توجد طلبات في هذا التصنيف حالياً.", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                            Button(onClick = { showAddDialog = true }) {
                                Text("+ أضف وظيفة تتابعها")
                            }
                        }
                    }
                }
            } else {
                items(filteredApps) { app ->
                    ApplicationItemCard(
                        app = app,
                        onStatusChange = { newStatus -> viewModel.updateApplicationStatus(app.id, newStatus) },
                        onDelete = { viewModel.deleteApplication(app.id) },
                        onGeneratePackage = {
                            viewModel.generateApplicationPackage(
                                jobTitle = app.jobTitle,
                                companyName = app.companyName,
                                jobDescription = app.jobDescription
                            )
                            showPackageDialog = true
                        }
                    )
                }
            }
        }
    }

    // --- Add Application Dialog ---
    if (showAddDialog) {
        AddApplicationDialog(
            onDismiss = { showAddDialog = false },
            onSave = { app ->
                viewModel.saveJobApplicationFromAnalysis(
                    jobTitle = app.jobTitle,
                    companyName = app.companyName,
                    location = app.location,
                    jobDescription = app.jobDescription,
                    status = app.status
                )
                showAddDialog = false
            }
        )
    }

    // --- Full Application Package Modal ---
    if (showPackageDialog) {
        AlertDialog(
            onDismissRequest = { showPackageDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AllInclusive, contentDescription = null, tint = EmeraldAccent)
                    Text("حزمة التقديم الشاملة (Application Package)")
                }
            },
            text = {
                if (isGenerating || applicationPackage == null) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IndigoPrimary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "${applicationPackage.jobTitle} @ ${applicationPackage.companyName}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "تطابق الوظيفة: ${applicationPackage.matchScore}% | نتيجة الـ ATS: ${applicationPackage.atsScore}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        item {
                            Divider()
                            Text("📄 السيرة الذاتية المخصصة (Tailored CV):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = applicationPackage.tailoredCvContent.take(400) + "...\n[كامل المحتوى في الحافظة]",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        item {
                            Text("✉️ خطاب التقديم المخصص (Cover Letter):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = applicationPackage.coverLetterContent.take(350) + "...",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        item {
                            CopyShareActionBar(
                                textToCopy = "=== APPLICATION PACKAGE ===\nTarget: ${applicationPackage.jobTitle} - ${applicationPackage.companyName}\n\n--- COVER LETTER ---\n${applicationPackage.coverLetterContent}\n\n--- TAILORED RESUME ---\n${applicationPackage.tailoredCvContent}",
                                shareTitle = "Application Package - ${applicationPackage.jobTitle}"
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showPackageDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun ApplicationItemCard(
    app: JobApplicationEntity,
    onStatusChange: (String) -> Unit,
    onDelete: () -> Unit,
    onGeneratePackage: () -> Unit
) {
    var expandedStatusMenu by remember { mutableStateOf(false) }

    val statusColor = when (app.status) {
        "OFFER" -> EmeraldAccent
        "INTERVIEW" -> IndigoPrimary
        "APPLIED" -> SkyInfo
        "SAVED" -> AmberWarning
        else -> Slate400
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("application_card_${app.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.jobTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("${app.companyName} • ${app.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Box {
                    AssistChip(
                        onClick = { expandedStatusMenu = true },
                        label = { Text(app.status, fontWeight = FontWeight.Bold, color = statusColor) },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(16.dp)) }
                    )

                    DropdownMenu(
                        expanded = expandedStatusMenu,
                        onDismissRequest = { expandedStatusMenu = false }
                    ) {
                        listOf("SAVED", "APPLIED", "SCREENING", "INTERVIEW", "OFFER", "REJECTED").forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    onStatusChange(s)
                                    expandedStatusMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Scores Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldAccent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Match: ${app.jobMatchScore}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = IndigoPrimary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "ATS: ${app.atsScore}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (app.salaryRange.isNotBlank()) {
                    Text(app.salaryRange, style = MaterialTheme.typography.labelSmall, color = Slate400)
                }
            }

            if (app.notes.isNotBlank()) {
                Text("ملاحظات: ${app.notes}", style = MaterialTheme.typography.bodySmall, color = Slate400)
            }

            Divider(color = Slate200.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onGeneratePackage,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Inventory2, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حزمة التقديم (Package)", fontSize = 12.sp)
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun AddApplicationDialog(
    onDismiss: () -> Unit,
    onSave: (JobApplicationEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("الرياض") }
    var desc by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("APPLIED") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل وظيفة جديدة للمتابعة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("المسمى الوظيفي") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("اسم الشركة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("الموقع") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("الوصف أو الرابط") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && company.isNotBlank()) {
                        onSave(
                            JobApplicationEntity(
                                jobTitle = title,
                                companyName = company,
                                location = loc,
                                jobDescription = desc,
                                status = status
                            )
                        )
                    }
                }
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
