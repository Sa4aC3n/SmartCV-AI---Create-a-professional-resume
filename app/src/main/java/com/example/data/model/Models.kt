package com.example.data.model

import com.example.data.local.*

enum class MissingSeverity {
    CRITICAL,   // 🔴 Critical: الأساسيات الحرجة التي بدونها لا يمر الـ ATS
    IMPORTANT,  // 🟠 Important: معلومات ترفع النتيجة وتثبت التخصص
    OPTIONAL    // 🟢 Optional: معلومات إضافية داعمة
}

data class MissingDataItem(
    val title: String,
    val description: String,
    val severity: MissingSeverity,
    val category: String,
    val actionHint: String
) {
    val severityLabel: String
        get() = when (severity) {
            MissingSeverity.CRITICAL -> "حرج / Critical"
            MissingSeverity.IMPORTANT -> "مهم / Important"
            MissingSeverity.OPTIONAL -> "اختياري / Optional"
        }
    val suggestion: String get() = actionHint.ifBlank { description }
}

enum class RecommendationImpact {
    HIGH,
    MEDIUM,
    LOW
}

data class ScoreImprovementRecommendation(
    val id: String,
    val title: String,
    val description: String,
    val impact: RecommendationImpact,
    val targetArea: String
) {
    val impactLabel: String
        get() = when (impact) {
            RecommendationImpact.HIGH -> "عالي / High"
            RecommendationImpact.MEDIUM -> "متوسط / Medium"
            RecommendationImpact.LOW -> "منخفض / Low"
        }
    val action: String get() = description
}

data class CandidateProfileFull(
    val profile: CandidateProfileEntity = CandidateProfileEntity(),
    val experiences: List<ExperienceEntity> = emptyList(),
    val educations: List<EducationEntity> = emptyList(),
    val skills: List<SkillEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val certifications: List<CertificationEntity> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val languages: List<LanguageProficiencyEntity> = emptyList(),
    val activitiesAwards: List<ActivityAwardEntity> = emptyList()
) {
    val activityAwards: List<ActivityAwardEntity> get() = activitiesAwards
    fun calculateReadiness(): ProfileReadinessReport {
        var score = 0
        val missingItemsList = mutableListOf<MissingDataItem>()
        val strengths = mutableListOf<String>()

        // 1. Personal Info (18 pts)
        if (profile.fullName.isNotBlank()) {
            score += 4
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "الاسم الكامل مفقود",
                    description = "يجب إضافة اسمك الكامل باللغة الأساسية",
                    severity = MissingSeverity.CRITICAL,
                    category = "Personal",
                    actionHint = "أدخل اسمك في قسم المعلومات الشخصية"
                )
            )
        }

        if (profile.fullNameEn.isNotBlank()) {
            score += 2
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "الاسم بالإنجليزية (Full Name English)",
                    description = "مهم لإنشاء السير الذاتية الدولية والتقديم للشركات العالمية",
                    severity = MissingSeverity.IMPORTANT,
                    category = "Personal",
                    actionHint = "أضف الاسم باللغة الإنجليزية"
                )
            )
        }

        if (profile.headline.isNotBlank()) {
            score += 4
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "المسمى الوظيفي الرئيسي مفقود",
                    description = "المسمى يحدد مطابقة الـ Job Title لدى أنظمة الـ ATS",
                    severity = MissingSeverity.CRITICAL,
                    category = "Personal",
                    actionHint = "حدد مسماك الوظيفي الحالي أو المستهدف"
                )
            )
        }

        if (profile.email.isNotBlank() && profile.phone.isNotBlank()) {
            score += 4
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "معلومات الاتصال (البريد والهاتف)",
                    description = "ضرورية للتواصل واستلام عروض المقابلات",
                    severity = MissingSeverity.CRITICAL,
                    category = "Personal",
                    actionHint = "أكمل البريد الإلكتروني ورقم الهاتف"
                )
            )
        }

        if (profile.country.isNotBlank() || profile.city.isNotBlank() || profile.location.isNotBlank()) {
            score += 2
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "الموقع الجغرافي (الدولة والمدينة)",
                    description = "يساعد مسؤولي التوظيف في فلترة الموقع ونوع العمل",
                    severity = MissingSeverity.IMPORTANT,
                    category = "Personal",
                    actionHint = "حدد دولتك ومدينتك"
                )
            )
        }

        if (profile.linkedinUrl.isNotBlank() || profile.githubUrl.isNotBlank() || profile.portfolioUrl.isNotBlank()) {
            score += 2
            strengths.add("روابط احترافية موثقة (LinkedIn/GitHub/Portfolio)")
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "رابط LinkedIn أو Portfolio",
                    description = "يضاعف مصداقية الملف الشخصي وفرص المراجعة البشرية",
                    severity = MissingSeverity.IMPORTANT,
                    category = "Links",
                    actionHint = "أضف رابط حسابك على LinkedIn أو معرض أعمالك"
                )
            )
        }

        // 2. Summary (12 pts)
        if (profile.summary.length >= 100) {
            score += 12
            strengths.add("نبذة مهنية تفصيلية وواضحة تبرز القيمة المضافة")
        } else if (profile.summary.isNotBlank()) {
            score += 6
            missingItemsList.add(
                MissingDataItem(
                    title = "توسيع النبذة المهنية (Summary)",
                    description = "النبذة الحالية قصيرة، يفضل أن تتجاوز 100 حرف وتوضح أهدافك ومجالات قوتك",
                    severity = MissingSeverity.IMPORTANT,
                    category = "Summary",
                    actionHint = "قم بتوسيع الملخص المهني"
                )
            )
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "النبذة المهنية (Professional Summary) فارغة",
                    description = "النبذة هي أول ما يقرأه مسؤول التوظيف ومحركات الفرز",
                    severity = MissingSeverity.CRITICAL,
                    category = "Summary",
                    actionHint = "اكتب نبذة مهنية تلخص مسارك وخبرتك"
                )
            )
        }

        // 3. Experiences (25 pts)
        if (experiences.isNotEmpty()) {
            val totalBullets = experiences.sumOf { it.achievements.lines().filter { l -> l.isNotBlank() }.size }
            val hasMetrics = experiences.any {
                it.kpisAchieved.isNotBlank() || it.resultsImpact.isNotBlank() ||
                Regex("(\\d+%|\\d+\\+|\\$\\d+|\\d+k|\\d+x|بنسبة \\d+%|أكثر من \\d+)").containsMatchIn(it.achievements)
            }
            score += 15
            if (totalBullets >= 4) {
                score += 5
                strengths.add("سجل خبرات مهنية موثق بنقاط إنجاز متعددة")
            } else {
                missingItemsList.add(
                    MissingDataItem(
                        title = "زيادة نقاط الإنجاز في الخبرات",
                        description = "أضف 3 إلى 5 نقاط إنجاز لكل دور وظيفي باستخدام Action Verbs",
                        severity = MissingSeverity.IMPORTANT,
                        category = "Experience",
                        actionHint = "أضف مهام وإنجازات محددة في تفاصيل الخبرة"
                    )
                )
            }

            if (hasMetrics) {
                score += 5
                strengths.add("تضمين إنجازات كمية وأرقام ومؤشرات أداء (KPIs)")
            } else {
                missingItemsList.add(
                    MissingDataItem(
                        title = "إضافة أرقام ونتائج كمية (Metrics & KPIs)",
                        description = "وضح نسب التحسن، توفير التكلفة، حجم الفرق أو عدد العملاء (صيغة XYZ)",
                        severity = MissingSeverity.CRITICAL,
                        category = "Experience",
                        actionHint = "أضف نسب مئوية أو أرقام كمية في خانة الإنجازات"
                    )
                )
            }
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "سجل الخبرات العملية فارغ",
                    description = "قسم الخبرات هو الركيزة الأساسية لتقييم الكفاءة والـ ATS",
                    severity = MissingSeverity.CRITICAL,
                    category = "Experience",
                    actionHint = "أضف خبرة وظيفية واحدة على الأقل"
                )
            )
        }

        // 4. Education (15 pts)
        if (educations.isNotEmpty()) {
            score += 15
            strengths.add("المؤهلات التعليمية والأكاديمية مكتملة")
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "إضافة المؤهل الأكاديمي أو الجامعي",
                    description = "الدرجة العلمية مطلوبة لمطابقة متطلبات التعليم الأساسية",
                    severity = MissingSeverity.CRITICAL,
                    category = "Education",
                    actionHint = "أضف درجتك الأكاديمية والجامعة"
                )
            )
        }

        // 5. Skills (15 pts)
        if (skills.size >= 6) {
            score += 15
            strengths.add("تنوع غني في المهارات الموثقة (${skills.size} مهارات مصنفة)")
        } else if (skills.isNotEmpty()) {
            score += 8
            missingItemsList.add(
                MissingDataItem(
                    title = "زيادة عدد المهارات المصنفة",
                    description = "ينصح بتسجيل 6 إلى 12 مهارة تشمل المهارات التقنية، الشخصية، والأدوات",
                    severity = MissingSeverity.IMPORTANT,
                    category = "Skills",
                    actionHint = "أضف المزيد من المهارات المعتمدة"
                )
            )
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "لم يتم إضافة أي مهارات",
                    description = "المهارات هي العمود الفقري لمطابقة الكلمات المفتاحية بالوظيفة",
                    severity = MissingSeverity.CRITICAL,
                    category = "Skills",
                    actionHint = "أضف مهاراتك التقنية والأدوات التي تتقنها"
                )
            )
        }

        // 6. Languages (5 pts)
        if (languages.isNotEmpty()) {
            score += 5
            strengths.add("إتقان لغوي موثق بمستويات معيارية (CEFR)")
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "تحديد مستوى اللغات (Languages)",
                    description = "حدد اللغات التي تجيدها ومستواك في القراءة والمحادثة",
                    severity = MissingSeverity.OPTIONAL,
                    category = "Languages",
                    actionHint = "أضف اللغات في قسم اللغات"
                )
            )
        }

        // 7. Certifications / Courses / Projects / Awards (10 pts)
        var extraCount = 0
        if (certifications.isNotEmpty()) extraCount++
        if (courses.isNotEmpty()) extraCount++
        if (projects.isNotEmpty()) extraCount++
        if (activitiesAwards.isNotEmpty()) extraCount++

        if (extraCount >= 2) {
            score += 10
            strengths.add("ملف معزز بمشاريع عملية وشهادات ودورات وجوائز داعمة")
        } else if (extraCount == 1) {
            score += 5
            missingItemsList.add(
                MissingDataItem(
                    title = "إضافة مشاريع أو شهادات احترافية إضافية",
                    description = "المشاريع الحية والشهادات المهنية تعطي أفضلية كبرى في التقييم النهائي",
                    severity = MissingSeverity.OPTIONAL,
                    category = "Projects & Certs",
                    actionHint = "أضف شهادة أو مشروع لإبراز تميزك"
                )
            )
        } else {
            missingItemsList.add(
                MissingDataItem(
                    title = "تعزيز الملف بالشهادات والدورات والمشاريع",
                    description = "إضافة شهادات معتمدة أو مشاريع عملية أو جوائز ترفع نقاط الملف",
                    severity = MissingSeverity.OPTIONAL,
                    category = "Projects & Certs",
                    actionHint = "أضف شهادة أو دورة أو مشروع"
                )
            )
        }

        val clampedScore = score.coerceIn(0, 100)
        return ProfileReadinessReport(
            readinessPercentage = clampedScore,
            isProfileReadyForApply = clampedScore >= 75,
            missingItems = missingItemsList.map { "${it.title}: ${it.description}" },
            missingDataItems = missingItemsList,
            strengths = strengths
        )
    }
}

data class ProfileReadinessReport(
    val readinessPercentage: Int,
    val isProfileReadyForApply: Boolean,
    val missingItems: List<String>,
    val missingDataItems: List<MissingDataItem> = emptyList(),
    val strengths: List<String> = emptyList()
) {
    val percentage: Int get() = readinessPercentage
}

data class LanguageItem(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val flag: String
)

val SupportedLanguages = listOf(
    LanguageItem("ar", "العربية", "Arabic", "🇸🇦"),
    LanguageItem("en", "English", "English", "🇬🇧"),
    LanguageItem("fr", "Français", "French", "🇫🇷"),
    LanguageItem("de", "Deutsch", "German", "🇩🇪"),
    LanguageItem("es", "Español", "Spanish", "🇪🇸"),
    LanguageItem("it", "Italiano", "Italian", "🇮🇹"),
    LanguageItem("pt", "Português", "Portuguese", "🇵🇹"),
    LanguageItem("tr", "Türkçe", "Turkish", "🇹🇷"),
    LanguageItem("nl", "Nederlands", "Dutch", "🇳🇱"),
    LanguageItem("ru", "Русский", "Russian", "🇷🇺"),
    LanguageItem("zh", "中文", "Chinese", "🇨🇳"),
    LanguageItem("ja", "日本語", "Japanese", "🇯🇵"),
    LanguageItem("ko", "한국어", "Korean", "🇰🇷")
)

data class MultiLanguageConfig(
    val appLanguage: String = "ar",
    val resumeLanguage: String = "en",
    val jobDescriptionLanguage: String = "en",
    val aiResponseLanguage: String = "ar"
)

// Dynamic Probing Interview models
data class SmartProbingQuestion(
    val id: String,
    val title: String,
    val question: String,
    val whyImportant: String,
    val targetCategory: String, // SKILL, METRIC, CERTIFICATION, SUMMARY, TEAM_SIZE, REVENUE, TOOL
    val targetKey: String,
    val quickOptions: List<String> = emptyList(),
    val isAnswered: Boolean = false,
    val answeredValue: String = "",
    val followUpPrompt: String = "",
    val extractedFact: String = ""
)

data class AtsSubScores(
    val readability: Int = 92,
    val structure: Int = 90,
    val keywords: Int = 88,
    val jobTitleMatch: Int = 95,
    val skillsMatch: Int = 89,
    val experienceRelevance: Int = 86,
    val formatting: Int = 94,
    val consistency: Int = 91
)

data class JobMatchSubScores(
    val skillsMatchPercentage: Int = 91,
    val experienceMatchPercentage: Int = 88,
    val educationMatchPercentage: Int = 100,
    val certificationMatchPercentage: Int = 75,
    val responsibilitiesMatchPercentage: Int = 85,
    val industryMatchPercentage: Int = 90
)

data class AtsRubricScore(
    val overallScore: Int = 0,
    val tierLabel: String = "Excellent", // Excellent, Very Good, Good, Needs Improvement, Needs Attention
    val keywordRelevanceScore: Int = 0, // max 30
    val formattingStructureScore: Int = 0, // max 25
    val actionVerbDensityScore: Int = 0, // max 25
    val measurableMetricsScore: Int = 0, // max 20
    val subScores: AtsSubScores = AtsSubScores(),
    val breakdownExplanation: String = ""
)

data class SkillMatchItem(
    val name: String,
    val category: String = "Technical",
    val matchType: String = "MATCHED", // MATCHED, PARTIAL MATCH, NOT FOUND IN RESUME
    val importance: String = "HIGH", // HIGH, MEDIUM, NICE_TO_HAVE
    val contextSnippet: String = ""
)

data class ParsedJobDescription(
    val jobTitle: String,
    val seniority: String = "Mid-Senior",
    val requiredSkills: List<String> = emptyList(),
    val preferredSkills: List<String> = emptyList(),
    val responsibilities: List<String> = emptyList(),
    val educationRequirements: String = "",
    val certificationRequirements: List<String> = emptyList(),
    val experienceYearsRequired: String = "3+ years",
    val tools: List<String> = emptyList(),
    val industry: String = "Technology & Software",
    val keywords: List<String> = emptyList(),
    val softSkills: List<String> = emptyList(),
    val mustHaveList: List<String> = emptyList(),
    val niceToHaveList: List<String> = emptyList()
)

data class CvOptimizationItem(
    val id: String,
    val section: String, // Summary, Experience, Skills, Keywords, Job Alignment
    val originalText: String,
    val suggestedText: String,
    val explanation: String,
    val status: String = "PENDING" // PENDING, ACCEPTED, REJECTED, EDITED
) {
    val reason: String get() = explanation
}

data class JobMatchResult(
    val jobTitle: String,
    val companyName: String,
    val parsedJd: ParsedJobDescription = ParsedJobDescription(jobTitle = jobTitle),
    val atsScore: AtsRubricScore,
    val jobMatchScore: Int,
    val matchSubScores: JobMatchSubScores = JobMatchSubScores(),
    val matchedSkills: List<SkillMatchItem>,
    val partialMatches: List<SkillMatchItem>,
    val notFoundInResume: List<SkillMatchItem>,
    val missingKeywords: List<String>,
    val missingDataItems: List<MissingDataItem> = emptyList(),
    val strengths: List<String>,
    val recommendations: List<String>,
    val scoreImprovementPlan: List<ScoreImprovementRecommendation> = emptyList(),
    val tailoredSummary: String = "",
    val suggestedImprovements: List<String> = emptyList(),
    val probingQuestions: List<SmartProbingQuestion> = emptyList(),
    val optimizationItems: List<CvOptimizationItem> = emptyList()
) {
    val missingDataCategorized: List<MissingDataItem> get() = missingDataItems
    val improvementPlan: List<ScoreImprovementRecommendation> get() = scoreImprovementPlan
    val aiOptimizationItems: List<CvOptimizationItem> get() = optimizationItems
}

data class StarInterviewQuestion(
    val id: String,
    val category: String, // Behavioral, Technical, Situational, Culture
    val questionAr: String,
    val questionEn: String,
    val whyInterviewerAsks: String,
    val situation: String,
    val task: String,
    val action: String,
    val result: String,
    val expertTip: String
)

data class LinkedInOptimizationData(
    val headlineOptions: List<String>,
    val aboutSummaryAr: String,
    val aboutSummaryEn: String,
    val experienceHighlights: List<String>,
    val recommendedSkillTags: List<String>,
    val profileBoostTips: List<String>
)

data class CoverLetterData(
    val targetRole: String,
    val companyName: String,
    val language: String,
    val recipient: String = "Hiring Manager",
    val opening: String,
    val coreQualifications: String,
    val companyAlignment: String,
    val callToAction: String,
    val fullText: String
)

data class ApplicationPackageBundle(
    val candidateName: String,
    val jobTitle: String,
    val companyName: String,
    val language: String,
    val matchScore: Int,
    val atsScore: Int,
    val tailoredCvContent: String,
    val tailoredCvEnContent: String = "",
    val atsPlainTextCv: String = "",
    val coverLetterContent: String,
    val linkedInContent: LinkedInOptimizationData? = null,
    val topMatchedSkills: List<String>,
    val interviewQuestions: List<StarInterviewQuestion> = emptyList(),
    val interviewPrepHighlights: List<String> = emptyList(),
    val generatedAtFormatted: String
)

// Spec Kit Architecture Enums & Data Classes
enum class AiModelTier(val tierName: String, val costLevel: String, val speedLevel: String) {
    TIER1_CHEAP("Tier 1 - Cheap / Flash", "Ultra Low / 0.05x", "Ultra Fast (<500ms)"),
    TIER2_BALANCED("Tier 2 - Balanced / Pro", "Moderate / 1.0x", "Fast (1-2s)"),
    TIER3_STRONG("Tier 3 - Premium / Reasoning", "High / 4.0x", "Deep Reasoning (3-5s)")
}

enum class ExportFormat(val extension: String, val mimeType: String, val label: String, val iconEmoji: String) {
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Word (.docx)", "📄"),
    PDF("pdf", "application/pdf", "PDF (.pdf)", "📕"),
    JPG("jpg", "image/jpeg", "صورة (.jpg)", "🖼️"),
    PNG("png", "image/png", "صورة (.png)", "🎨"),
    HTML("html", "text/html", "ويب HTML (.html)", "🌐"),
    TXT("txt", "text/plain", "نص ATS (.txt)", "📝"),
    JSON("json", "application/json", "بيانات JSON (.json)", "📦")
}

enum class ResumeTemplate(val templateId: String, val titleAr: String, val titleEn: String, val atsRating: Int) {
    STRICT_ATS("strict_ats", "ATS القياسي الصارم", "Strict Clean ATS", 99),
    MODERN_PROFESSIONAL("modern_pro", "المهني الحديث", "Modern Professional", 96),
    EXECUTIVE_LEADERSHIP("executive", "القيادي والتنفيذي", "Executive Leadership", 94),
    TECHNICAL_DEV("tech_engineer", "التقني والبرمجي", "Technical & Software", 97),
    ACADEMIC_RESEARCH("academic", "الأكاديمي والبحثي", "Academic & Research", 95),
    FRESH_GRADUATE("fresh_grad", "حديث التخرج والبدايات", "Fresh Graduate & Entry", 98),
    SALES_MARKETING("sales_mktg", "المبيعات والتسويق", "Sales & Marketing", 95),
    FINANCE_BANKING("finance_acc", "المالية والمحاسبة", "Finance & Banking", 96),
    HEALTHCARE("healthcare", "الرعاية الصحية والطبية", "Healthcare & Medical", 95),
    HR_TALENT("hr_talent", "الموارد البشرية والتوظيف", "HR & Talent Acquisition", 96)
}

data class AiExecutionLog(
    val id: String,
    val taskName: String,
    val tier: AiModelTier,
    val promptTokens: Int,
    val completionTokens: Int,
    val latencyMs: Long,
    val cached: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
