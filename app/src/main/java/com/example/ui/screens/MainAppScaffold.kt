package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MultiLanguageConfig
import com.example.ui.components.LanguageSettingsDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareerViewModel

enum class NavDestination(
    val title: String,
    val titleEn: String,
    val iconFilled: ImageVector,
    val iconOutlined: ImageVector
) {
    PROFILE("الملف الشخصي", "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    ANALYZER("محلل ATS", "ATS Match", Icons.Filled.Analytics, Icons.Outlined.Analytics),
    CV_STUDIO("استوديو CV", "CV Studio", Icons.Filled.Description, Icons.Outlined.Description),
    AI_TOOLS("خطابات & LinkedIn", "AI Tools", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    INTERVIEW("محاكي المقابلات", "Interview", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    TRACKER("متابعة الطلبات", "Tracker", Icons.Filled.FolderSpecial, Icons.Outlined.FolderSpecial)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
    viewModel: CareerViewModel,
    modifier: Modifier = Modifier
) {
    var currentDestination by remember { mutableStateOf(NavDestination.ANALYZER) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val readiness by viewModel.readinessState.collectAsStateWithLifecycle()
    val applications by viewModel.applicationsState.collectAsStateWithLifecycle()
    val matchResult by viewModel.jobMatchResult.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val generatedCvText by viewModel.generatedCvText.collectAsStateWithLifecycle()
    val coverLetter by viewModel.generatedCoverLetter.collectAsStateWithLifecycle()
    val linkedInData by viewModel.generatedLinkedIn.collectAsStateWithLifecycle()
    val interviewQuestions by viewModel.interviewQuestions.collectAsStateWithLifecycle()
    val applicationPackage by viewModel.applicationPackage.collectAsStateWithLifecycle()
    val languageConfig by viewModel.languageConfig.collectAsStateWithLifecycle()

    val currentLang = languageConfig.appLanguage
    val isRtl = currentLang == "ar"
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    if (showLanguageDialog) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            LanguageSettingsDialog(
                currentConfig = languageConfig,
                onSaveConfig = { newConfig ->
                    viewModel.updateLanguageConfig(newConfig)
                    Toast.makeText(context, "تم تطبيق إعدادات اللغات بنجاح / Language updated", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { showLanguageDialog = false }
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            androidx.compose.ui.graphics.Brush.linearGradient(
                                                listOf(IndigoPrimary, SkyInfo)
                                            ),
                                            RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stars,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = AppStrings.getAppName(currentLang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = AppStrings.getAppSubtitle(currentLang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            // 4-Way Language Configuration Button
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = IndigoSoftBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, IndigoLight.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .clickable { showLanguageDialog = true }
                                    .testTag("open_language_settings_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = "Languages",
                                        tint = IndigoPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${languageConfig.appLanguage.uppercase()} | CV:${languageConfig.resumeLanguage.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = IndigoPrimary
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        NavDestination.values().forEach { dest ->
                            val isSelected = currentDestination == dest
                            val labelText = when (dest) {
                                NavDestination.PROFILE -> AppStrings.navProfile(currentLang)
                                NavDestination.ANALYZER -> AppStrings.navAnalyzer(currentLang)
                                NavDestination.CV_STUDIO -> AppStrings.navCvStudio(currentLang)
                                NavDestination.AI_TOOLS -> AppStrings.navAiTools(currentLang)
                                NavDestination.INTERVIEW -> AppStrings.navInterview(currentLang)
                                NavDestination.TRACKER -> AppStrings.navTracker(currentLang)
                            }

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) dest.iconFilled else dest.iconOutlined,
                                        contentDescription = dest.titleEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = labelText,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = IndigoPrimary,
                                    selectedTextColor = IndigoPrimary,
                                    unselectedIconColor = Slate400,
                                    unselectedTextColor = Slate600,
                                    indicatorColor = IndigoSoftBg
                                ),
                                modifier = Modifier.testTag("nav_item_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            modifier = modifier
        ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentDestination,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { target ->
                when (target) {
                    NavDestination.PROFILE -> {
                        ProfileScreen(
                            viewModel = viewModel,
                            profile = profile,
                            readiness = readiness
                        )
                    }
                    NavDestination.ANALYZER -> {
                        JobAnalyzerScreen(
                            viewModel = viewModel,
                            profile = profile,
                            jobMatchResult = matchResult,
                            isAnalyzing = isAnalyzing,
                            onNavigateToCv = { currentDestination = NavDestination.CV_STUDIO },
                            onNavigateToCoverLetter = { currentDestination = NavDestination.AI_TOOLS }
                        )
                    }
                    NavDestination.CV_STUDIO -> {
                        CvStudioScreen(
                            viewModel = viewModel,
                            profile = profile,
                            readiness = readiness,
                            generatedCvText = generatedCvText,
                            isGenerating = isAiGenerating,
                            onNavigateToProfile = { currentDestination = NavDestination.PROFILE }
                        )
                    }
                    NavDestination.AI_TOOLS -> {
                        AiToolsScreen(
                            viewModel = viewModel,
                            profile = profile,
                            coverLetter = coverLetter,
                            linkedInData = linkedInData,
                            isGenerating = isAiGenerating
                        )
                    }
                    NavDestination.INTERVIEW -> {
                        InterviewPrepScreen(
                            viewModel = viewModel,
                            profile = profile,
                            questions = interviewQuestions,
                            isGenerating = isAiGenerating
                        )
                    }
                    NavDestination.TRACKER -> {
                        ApplicationTrackerScreen(
                            viewModel = viewModel,
                            profile = profile,
                            applications = applications,
                            applicationPackage = applicationPackage,
                            isGenerating = isAiGenerating
                        )
                    }
                }
            }
        }
    }
}
}
