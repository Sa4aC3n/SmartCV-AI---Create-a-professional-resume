package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.model.LanguageItem
import com.example.data.model.MultiLanguageConfig
import com.example.data.model.SupportedLanguages
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSettingsDialog(
    currentConfig: MultiLanguageConfig,
    onSaveConfig: (MultiLanguageConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var appLang by remember { mutableStateOf(currentConfig.appLanguage) }
    var resumeLang by remember { mutableStateOf(currentConfig.resumeLanguage) }
    var jdLang by remember { mutableStateOf(currentConfig.jobDescriptionLanguage) }
    var aiLang by remember { mutableStateOf(currentConfig.aiResponseLanguage) }

    val appStringsLang = appLang

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .testTag("language_settings_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(IndigoPrimary.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = IndigoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = AppStrings.langConfigTitle(appStringsLang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "4 إعدادات مستقلة للتحكم الكامل",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Quick Presets
                item {
                    Text(
                        text = "نماذج سريعة جاهزة (Quick Presets):",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SuggestionChip(
                            onClick = {
                                appLang = "ar"
                                resumeLang = "en"
                                jdLang = "en"
                                aiLang = "ar"
                            },
                            label = { Text("عربي + CV إنجليزي", fontSize = 10.sp) }
                        )
                        SuggestionChip(
                            onClick = {
                                appLang = "ar"
                                resumeLang = "ar"
                                jdLang = "ar"
                                aiLang = "ar"
                            },
                            label = { Text("عربي كامل 🇸🇦", fontSize = 10.sp) }
                        )
                        SuggestionChip(
                            onClick = {
                                appLang = "en"
                                resumeLang = "en"
                                jdLang = "en"
                                aiLang = "en"
                            },
                            label = { Text("Full EN 🇬🇧", fontSize = 10.sp) }
                        )
                    }
                }

                // 1. App Language
                item {
                    LanguageSelectorRow(
                        title = AppStrings.appLangLabel(appStringsLang),
                        description = "لغة القوائم والأزرار والعناصر المرئية",
                        selectedCode = appLang,
                        onSelect = { appLang = it }
                    )
                }

                // 2. Resume Language
                item {
                    LanguageSelectorRow(
                        title = AppStrings.resumeLangLabel(appStringsLang),
                        description = "اللغة التي يتم بها صياغة وتوليد الـ CV النهائي",
                        selectedCode = resumeLang,
                        onSelect = { resumeLang = it }
                    )
                }

                // 3. Job Description Language
                item {
                    LanguageSelectorRow(
                        title = AppStrings.jdLangLabel(appStringsLang),
                        description = "لغة الإعلان والوصف الوظيفي المدخل للتحليل",
                        selectedCode = jdLang,
                        onSelect = { jdLang = it }
                    )
                }

                // 4. AI Response Language
                item {
                    LanguageSelectorRow(
                        title = AppStrings.aiResponseLangLabel(appStringsLang),
                        description = "لغة النصائح وأسئلة المقابلات والتقييمات",
                        selectedCode = aiLang,
                        onSelect = { aiLang = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveConfig(
                        MultiLanguageConfig(
                            appLanguage = appLang,
                            resumeLanguage = resumeLang,
                            jobDescriptionLanguage = jdLang,
                            aiResponseLanguage = aiLang
                        )
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(AppStrings.saveConfigButton(appStringsLang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (appStringsLang == "en") "Cancel" else "إلغاء")
            }
        }
    )
}

@Composable
private fun LanguageSelectorRow(
    title: String,
    description: String,
    selectedCode: String,
    onSelect: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SupportedLanguages) { item ->
                    val isSelected = item.code == selectedCode
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) IndigoPrimary else Slate200
                        ),
                        modifier = Modifier.clickable { onSelect(item.code) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = item.flag, fontSize = 14.sp)
                            Text(
                                text = item.nativeName,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
