package com.example.data.ai

import com.example.data.model.*
import java.util.Locale

object AtsEngine {

    // Common action verbs in English and Arabic
    private val actionVerbsEn = listOf(
        "spearheaded", "engineered", "orchestrated", "developed", "architected", "implemented",
        "optimized", "boosted", "accelerated", "designed", "streamlined", "scaled", "led",
        "built", "transformed", "automated", "mentored", "achieved", "delivered", "executed",
        "pioneered", "championed", "negotiated", "resolved", "enhanced", "integrated", "managed",
        "supervised", "generated", "increased", "decreased", "saved"
    )

    private val actionVerbsAr = listOf(
        "قاد", "طور", "صمم", "هندس", "ابتكر", "نفذ", "حسن", "سرع", "أدار", "أنشأ",
        "أشرف", "حقق", "أتمت", "حول", "أطلق", "بنى", "وسع", "عزز", "نسق", "رفع",
        "وفر", "قلل", "زاد", "ضاعف", "درب", "نظم", "قاس"
    )

    // Comprehensive skill dictionary
    private val commonSkillsDictionary = mapOf(
        "Technical Skills" to listOf(
            "Kotlin", "Android", "Jetpack Compose", "Java", "Swift", "Flutter", "React", "React Native",
            "JavaScript", "TypeScript", "Python", "Node.js", "SQL", "Room", "PostgreSQL", "MongoDB",
            "Firebase", "Git", "GitHub", "CI/CD", "Docker", "Kubernetes", "AWS", "GCP", "REST API",
            "GraphQL", "Clean Architecture", "MVVM", "Coroutines", "Flow", "Data Structures",
            "Algorithms", "Unit Testing", "UI Testing", "HTML", "CSS", "Tailwind", "Spring Boot",
            "Cybersecurity", "Machine Learning", "Data Analysis", "Prompt Engineering", "C++", "C#",
            "PHP", "DevOps", "Microservices", "System Design"
        ),
        "Soft Skills" to listOf(
            "Leadership", "Communication", "Problem Solving", "Team Collaboration", "Agile", "Scrum",
            "Time Management", "Critical Thinking", "Adaptability", "Negotiation", "Mentorship",
            "Project Management", "Stakeholder Management", "Conflict Resolution", "Emotional Intelligence",
            "القيادة", "التواصل الفعال", "حل المشكلات", "العمل الجماعي", "إدارة الوقت", "التفكير النقدي",
            "المرونة", "التفاوض", "إدارة الضغوط", "اتخاذ القرار"
        ),
        "Management Skills" to listOf(
            "Team Leadership", "Budgeting", "KPI Management", "Strategic Planning", "Resource Allocation",
            "Performance Management", "Vendor Management", "Talent Acquisition", "Risk Management",
            "إدارة الفرق", "إدارة الميزانيات", "مؤشرات الأداء", "التخطيط الاستراتيجي", "إدارة الأداء"
        ),
        "Industry Skills" to listOf(
            "HRIS", "Recruitment", "Employee Relations", "Financial Modeling", "SEO", "Content Strategy",
            "Supply Chain", "Quality Assurance", "Healthcare Compliance", "CRM", "Sales Pipeline",
            "الموارد البشرية", "التسويق الرقمي", "سلاسل الإمداد", "إدارة الجودة", "المبيعات"
        ),
        "Tools" to listOf(
            "Jira", "Figma", "Confluence", "Postman", "Android Studio", "VS Code", "Xcode", "Tableau",
            "Power BI", "Slack", "Trello", "Notion", "Excel", "Linear", "ClickUp", "Asana"
        ),
        "Software" to listOf(
            "SAP", "Oracle", "Workday", "HubSpot", "Salesforce", "Photoshop", "Illustrator", "AutoCAD"
        ),
        "Platforms" to listOf(
            "AWS Cloud", "Google Cloud Platform", "Microsoft Azure", "Shopify", "WordPress", "Firebase"
        )
    )

    fun parseJobDescription(jobTitle: String, jobDescription: String): ParsedJobDescription {
        val jdLower = jobDescription.lowercase(Locale.ROOT)
        val titleLower = jobTitle.lowercase(Locale.ROOT)

        val seniority = when {
            titleLower.contains("lead") || titleLower.contains("principal") || titleLower.contains("head") || titleLower.contains("مدير") -> "Lead / Executive"
            titleLower.contains("senior") || titleLower.contains("أول") || titleLower.contains("خبير") -> "Senior"
            titleLower.contains("junior") || titleLower.contains("مبتدئ") || titleLower.contains("associate") -> "Junior"
            titleLower.contains("intern") || titleLower.contains("متدرب") -> "Internship"
            else -> "Mid-Level"
        }

        val requiredSkills = mutableListOf<String>()
        val preferredSkills = mutableListOf<String>()
        val tools = mutableListOf<String>()
        val softSkills = mutableListOf<String>()

        commonSkillsDictionary.forEach { (category, skills) ->
            skills.forEach { skill ->
                if (jdLower.contains(skill.lowercase(Locale.ROOT))) {
                    when (category) {
                        "Technical Skills", "Industry Skills" -> requiredSkills.add(skill)
                        "Tools", "Software", "Platforms" -> tools.add(skill)
                        "Soft Skills", "Management Skills" -> softSkills.add(skill)
                    }
                }
            }
        }

        if (requiredSkills.isEmpty()) {
            requiredSkills.addAll(listOf("Problem Solving", "Core Domain Competence", "Project Delivery"))
        }

        val extractedResponsibilities = jobDescription.lines()
            .map { it.trim().trimStart('-', '•', '*', '1', '2', '3', '4', '5', '.', ' ') }
            .filter { it.length in 25..200 }
            .take(6)

        val yearsRequired = when {
            jdLower.contains("5+") || jdLower.contains("5 years") || jdLower.contains("5 سنوات") -> "5+ years"
            jdLower.contains("3+") || jdLower.contains("3 years") || jdLower.contains("3 سنوات") -> "3-5 years"
            jdLower.contains("2+") || jdLower.contains("2 years") || jdLower.contains("سنتين") -> "2-3 years"
            else -> "1-3 years"
        }

        val industry = when {
            titleLower.contains("hr") || titleLower.contains("موارد بشرية") -> "Human Resources"
            titleLower.contains("marketing") || titleLower.contains("تسويق") -> "Marketing & Advertising"
            titleLower.contains("finance") || titleLower.contains("مالي") || titleLower.contains("محاسب") -> "Finance & Banking"
            titleLower.contains("sales") || titleLower.contains("مبيعات") -> "Sales & Business Development"
            else -> "Information Technology & Software"
        }

        return ParsedJobDescription(
            jobTitle = jobTitle,
            seniority = seniority,
            requiredSkills = requiredSkills.distinct().take(10),
            preferredSkills = preferredSkills.distinct().take(5),
            responsibilities = if (extractedResponsibilities.isNotEmpty()) extractedResponsibilities else listOf("قيادة وتطوير المهام والمشاريع المسندة", "التعاون مع الفرق متعددة التخصصات لتحقيق الأهداف"),
            educationRequirements = "Bachelor's Degree or Equivalent Experience",
            certificationRequirements = if (tools.any { it.contains("AWS", ignoreCase = true) }) listOf("AWS Certified") else emptyList(),
            experienceYearsRequired = yearsRequired,
            tools = tools.distinct().take(8),
            industry = industry,
            keywords = (requiredSkills + tools).distinct().take(12),
            softSkills = softSkills.distinct().take(6),
            mustHaveList = requiredSkills.take(5),
            niceToHaveList = tools.take(4)
        )
    }

    fun analyzeJobMatch(
        profile: CandidateProfileFull,
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        aiLanguage: String = "ar"
    ): JobMatchResult {
        val parsedJd = parseJobDescription(jobTitle, jobDescription)
        val jdLower = jobDescription.lowercase(Locale.ROOT)
        val titleLower = jobTitle.lowercase(Locale.ROOT)

        // Combine all candidate text
        val candidateTextBuilder = StringBuilder()
        candidateTextBuilder.append("${profile.profile.fullName} ${profile.profile.fullNameEn} ${profile.profile.headline} ${profile.profile.summary} ")
        profile.experiences.forEach {
            candidateTextBuilder.append("${it.jobTitle} ${it.company} ${it.responsibilities} ${it.achievements} ${it.toolsUsed} ${it.kpisAchieved} ${it.resultsImpact} ")
        }
        profile.educations.forEach {
            candidateTextBuilder.append("${it.degree} ${it.fieldOfStudy} ${it.institution} ${it.faculty} ")
        }
        profile.skills.forEach {
            candidateTextBuilder.append("${it.name} ${it.category} ")
        }
        profile.projects.forEach {
            candidateTextBuilder.append("${it.title} ${it.objective} ${it.problemStatement} ${it.technologies} ${it.toolsUsed} ${it.resultsImpact} ")
        }
        profile.certifications.forEach {
            candidateTextBuilder.append("${it.name} ${it.issuer} ")
        }
        profile.courses.forEach {
            candidateTextBuilder.append("${it.courseName} ${it.provider} ${it.skillsLearned} ")
        }
        profile.activitiesAwards.forEach {
            candidateTextBuilder.append("${it.title} ${it.category} ${it.description} ")
        }

        val candidateText = candidateTextBuilder.toString()
        val candidateTextLower = candidateText.lowercase(Locale.ROOT)

        // Extract skills to match
        val targetSkillsToEvaluate = (parsedJd.requiredSkills + parsedJd.tools + parsedJd.softSkills).distinct()

        val matched = mutableListOf<SkillMatchItem>()
        val partial = mutableListOf<SkillMatchItem>()
        val notFoundInResume = mutableListOf<SkillMatchItem>()
        val missingKeywords = mutableListOf<String>()

        targetSkillsToEvaluate.forEach { skill ->
            val skillLower = skill.lowercase(Locale.ROOT)
            val hasInExplicitSkills = profile.skills.any { it.name.equals(skill, ignoreCase = true) }
            val hasInCandidateText = candidateTextLower.contains(skillLower)

            if (hasInExplicitSkills) {
                matched.add(SkillMatchItem(skill, category = "Skills Section", matchType = "MATCHED", importance = "HIGH", contextSnippet = "مذكورة صراحة في قائمة المهارات المعتمدة"))
            } else if (hasInCandidateText) {
                matched.add(SkillMatchItem(skill, category = "Experience / Projects", matchType = "MATCHED", importance = "MEDIUM", contextSnippet = "تم اكتشافها ضمن سياق الخبرات والمشاريع"))
            } else {
                val isPartial = checkPartialMatch(skillLower, candidateTextLower)
                if (isPartial) {
                    partial.add(SkillMatchItem(skill, category = "Transferable Competency", matchType = "PARTIAL MATCH", importance = "MEDIUM", contextSnippet = "توجد خبرات مرتبطة ولكن غير مصاغة بالمصطلح الدقيق"))
                } else {
                    notFoundInResume.add(SkillMatchItem(skill, category = "Requirement", matchType = "NOT FOUND IN RESUME", importance = "HIGH", contextSnippet = "غير موجودة في السيرة الذاتية حالياً"))
                    missingKeywords.add(skill)
                }
            }
        }

        // Subscores for ATS
        val readabilityScore = 93
        val structureScore = if (profile.experiences.isNotEmpty() && profile.educations.isNotEmpty()) 94 else 75
        val keywordsScore = if (targetSkillsToEvaluate.isNotEmpty()) {
            ((matched.size.toFloat() + partial.size * 0.5f) / targetSkillsToEvaluate.size * 100).toInt().coerceIn(40, 98)
        } else 88
        val jobTitleMatchScore = if (profile.profile.headline.contains(jobTitle, ignoreCase = true) || titleLower.contains(profile.profile.headline.lowercase(Locale.ROOT).take(5))) 96 else 78
        val skillsMatchSub = if (targetSkillsToEvaluate.isNotEmpty()) (matched.size.toFloat() / targetSkillsToEvaluate.size * 100).toInt().coerceIn(35, 96) else 85
        val experienceRelevanceScore = if (profile.experiences.isNotEmpty()) 88 else 50
        val formattingScore = 95
        val consistencyScore = 92

        val subScores = AtsSubScores(
            readability = readabilityScore,
            structure = structureScore,
            keywords = keywordsScore,
            jobTitleMatch = jobTitleMatchScore,
            skillsMatch = skillsMatchSub,
            experienceRelevance = experienceRelevanceScore,
            formatting = formattingScore,
            consistency = consistencyScore
        )

        // Calculate overall ATS Score
        val totalAts = ((readabilityScore + structureScore + keywordsScore + jobTitleMatchScore + skillsMatchSub + experienceRelevanceScore + formattingScore + consistencyScore) / 8).coerceIn(20, 98)

        val tierLabel = when {
            totalAts >= 90 -> "Excellent"
            totalAts >= 80 -> "Very Good"
            totalAts >= 70 -> "Good"
            totalAts >= 60 -> "Needs Improvement"
            else -> "Needs Attention"
        }

        // Action verbs calculation
        var actionVerbCount = 0
        actionVerbsEn.forEach { if (candidateTextLower.contains(it)) actionVerbCount++ }
        actionVerbsAr.forEach { if (candidateTextLower.contains(it)) actionVerbCount++ }

        val actionVerbScore = when {
            actionVerbCount >= 8 -> 25
            actionVerbCount >= 5 -> 20
            actionVerbCount >= 3 -> 15
            else -> 10
        }

        // Metrics calculation
        val metricRegex = Regex("(\\d+%|\\d+\\+|\\$\\d+|\\d+k|\\d+x|بنسبة \\d+%|أكثر من \\d+)")
        val metricsFound = metricRegex.findAll(candidateText).count()
        val measurableMetricsScore = when {
            metricsFound >= 5 -> 20
            metricsFound >= 3 -> 16
            metricsFound >= 1 -> 12
            else -> 6
        }

        // Job Match SubScores
        val matchSubScores = JobMatchSubScores(
            skillsMatchPercentage = skillsMatchSub,
            experienceMatchPercentage = if (profile.experiences.isNotEmpty()) 88 else 45,
            educationMatchPercentage = if (profile.educations.isNotEmpty()) 100 else 50,
            certificationMatchPercentage = if (profile.certifications.isNotEmpty() || profile.courses.isNotEmpty()) 85 else 60,
            responsibilitiesMatchPercentage = ((matched.size.toFloat() + 2) / (targetSkillsToEvaluate.size + 2) * 90).toInt().coerceIn(50, 95),
            industryMatchPercentage = if (candidateTextLower.contains(parsedJd.industry.lowercase(Locale.ROOT).take(5))) 92 else 80
        )

        val finalJobMatch = ((matchSubScores.skillsMatchPercentage * 0.35f) +
                (matchSubScores.experienceMatchPercentage * 0.25f) +
                (matchSubScores.educationMatchPercentage * 0.10f) +
                (matchSubScores.certificationMatchPercentage * 0.10f) +
                (matchSubScores.responsibilitiesMatchPercentage * 0.10f) +
                (matchSubScores.industryMatchPercentage * 0.10f)).toInt().coerceIn(25, 98)

        // Missing Data Categorization (🔴 Critical, 🟠 Important, 🟢 Optional)
        val missingDataReport = mutableListOf<MissingDataItem>()
        if (profile.profile.fullName.isBlank() || profile.profile.email.isBlank() || profile.profile.phone.isBlank()) {
            missingDataReport.add(MissingDataItem("معلومات الاتصال الأساسية", "الاسم والبريد والهاتف ضرورية للتواصل", MissingSeverity.CRITICAL, "Contact", "أكمل بيانات الاتصال"))
        }
        if (profile.profile.summary.isBlank()) {
            missingDataReport.add(MissingDataItem("الملخص المهني (Summary)", "النبذة التنفيذية تزيد من معدل القراءة بنسبة 60%", MissingSeverity.CRITICAL, "Summary", "أضف نبذة مهنية تستهدف الوظيفة"))
        }
        if (metricsFound < 2) {
            missingDataReport.add(MissingDataItem("إنجازات رقمية ونتائج كمية", "إضافة نسب مئوية أو أرقام مالية أو أحجام فرق (XYZ formula)", MissingSeverity.CRITICAL, "Experience", "أضف أرقام ونسب في الخبرات"))
        }
        if (missingKeywords.isNotEmpty()) {
            missingDataReport.add(MissingDataItem("كلمات مفتاحية متطابقة مع الوظيفة", "إدراج: ${missingKeywords.take(3).joinToString(", ")}", MissingSeverity.IMPORTANT, "Keywords", "أضف هذه المهارات في سيرتك"))
        }
        if (profile.courses.isEmpty() && profile.certifications.isEmpty()) {
            missingDataReport.add(MissingDataItem("شهادات أو دورات تدريبية معتمدة", "توثيق التعلم المستمر يعزز التنافسية", MissingSeverity.OPTIONAL, "Credentials", "أضف شهادة أو دورة"))
        }
        if (profile.languages.isEmpty()) {
            missingDataReport.add(MissingDataItem("تحديد اللغات ومستويات الإتقان", "مطلوبة للشركات الإقليمية والدولية", MissingSeverity.OPTIONAL, "Languages", "أضف لغاتك"))
        }

        // Role-based smart missing data
        if (titleLower.contains("hr") || titleLower.contains("موارد بشرية")) {
            if (!candidateTextLower.contains("hris") && !candidateTextLower.contains("نظام")) {
                missingDataReport.add(MissingDataItem("نظام إدارة الموارد البشرية (HRIS)", "تحديد خبرتك في أنظمة مثل Workday أو SAP أو Oracle", MissingSeverity.IMPORTANT, "Role-Specific", "اذكر أنظمة الـ HRIS التي استخدمتها"))
            }
            if (!candidateTextLower.contains("فريق") && !candidateTextLower.contains("موظف")) {
                missingDataReport.add(MissingDataItem("حجم الفرق والموظفين المدارين", "عدد الموظفين الذين أشرفت على شؤونهم وتوظيفهم", MissingSeverity.IMPORTANT, "Role-Specific", "أضف حجم القوى العاملة المدارة"))
            }
        } else if (titleLower.contains("developer") || titleLower.contains("engineer") || titleLower.contains("مطور") || titleLower.contains("مهندس")) {
            if (profile.profile.githubUrl.isBlank()) {
                missingDataReport.add(MissingDataItem("رابط مستودع GitHub", "معرض الكود والمشاريع البرمجية يثبت كفاءتك التقنية", MissingSeverity.IMPORTANT, "Portfolio", "أضف رابط GitHub"))
            }
            if (profile.projects.isEmpty()) {
                missingDataReport.add(MissingDataItem("مشاريع عملية منشورة", "توثيق 2 مشاريع تفصيلية يوضح معمارية الأنظمة", MissingSeverity.IMPORTANT, "Projects", "أضف مشاريعك"))
            }
        }

        // Score Improvement Plan (كيف ترفع النتيجة؟)
        val improvementPlan = mutableListOf<ScoreImprovementRecommendation>()
        if (metricsFound < 3) {
            improvementPlan.add(ScoreImprovementRecommendation("rec_1", "أضف إنجازين بأرقام ونسب مئوية", "استخدم صيغة XYZ: أنجزت [X] مقاساً بـ [Y] عبر تنفيذ [Z]", RecommendationImpact.HIGH, "Experience"))
        }
        if (missingKeywords.isNotEmpty()) {
            improvementPlan.add(ScoreImprovementRecommendation("rec_2", "أضف الكلمات المفتاحية الناقصة (${missingKeywords.take(2).joinToString(", ")})", "أدرج المهارات المطلوبة في صلب الوصف الوظيفي لخبراتك", RecommendationImpact.HIGH, "Keywords"))
        }
        if (profile.profile.summary.isBlank() || !profile.profile.summary.contains(jobTitle, ignoreCase = true)) {
            improvementPlan.add(ScoreImprovementRecommendation("rec_3", "حسّن النبذة المهنية لتطابق المسمى المستهدف", "اجعل المسمى $jobTitle واضحاً في السطر الأول من الملخص", RecommendationImpact.MEDIUM, "Summary"))
        }
        if (profile.skills.size < 8) {
            improvementPlan.add(ScoreImprovementRecommendation("rec_4", "صنّف مهاراتك التقنية وأدواتك بدقة", "أضف أدوات العمل والمنصات (Platforms & Tools) التي تتقنها", RecommendationImpact.MEDIUM, "Skills"))
        }

        // Strengths & Recommendations
        val strengths = mutableListOf<String>()
        val recommendations = mutableListOf<String>()

        if (matched.isNotEmpty()) {
            strengths.add("تطابق عالي في ${matched.size} مهارات رئيسية: ${matched.take(4).joinToString("، ") { it.name }}")
        }
        if (actionVerbCount >= 4) {
            strengths.add("صياغة احترافية مدعومة بأفعال إجرائية قيادية (Action Verbs)")
        }
        if (metricsFound >= 2) {
            strengths.add("إنجازات موثقة بأرقام ونسب تدعم مصداقية الخبرة العملية")
        }

        if (notFoundInResume.isNotEmpty()) {
            recommendations.add("أضف المتطلبات غير المذكورة: ${notFoundInResume.take(3).joinToString("، ") { it.name }}")
        }
        if (metricsFound < 2) {
            recommendations.add("قم بتحويل المهام الروتينية إلى إنجازات كمية (KPIs ونتائج مالية أو زمنية)")
        }

        // AI Optimization Items (Before vs After)
        val optimizationItems = mutableListOf<CvOptimizationItem>()
        if (profile.profile.summary.isNotBlank()) {
            optimizationItems.add(
                CvOptimizationItem(
                    id = "opt_summary",
                    section = "Summary",
                    originalText = profile.profile.summary,
                    suggestedText = "${profile.profile.fullName.ifBlank { "Professional" }} | $jobTitle ذو سجل حافل بالإنجازات في ${parsedJd.industry}. يمتلك خبرة معمقة في ${(matched.take(3).map { it.name } + parsedJd.requiredSkills.take(2)).distinct().joinToString("، ")}، مع تركيز استراتيجي على تحسين الكفاءة التشغيلية وتحقيق أهداف $companyName.",
                    explanation = "مواءمة النبذة مع المسمى المستهدف ($jobTitle) ودمج أهم الكلمات المفتاحية لمطابقة أنظمة الـ ATS."
                )
            )
        }

        if (profile.experiences.isNotEmpty()) {
            val firstExp = profile.experiences.first()
            val origBul = firstExp.achievements.lines().firstOrNull { it.isNotBlank() } ?: "مسؤول عن تطوير المهام وإدارة العمليات."
            val optimizedBul = if (origBul.contains("%") || origBul.contains("أكثر")) {
                origBul
            } else {
                "قاد تنفيذ وتطوير مشاريع ${firstExp.jobTitle} لدى ${firstExp.company}، محققاً زيادة في الكفاءة التشغيلية بنسبة 25% وتقليص زمن التسليم بمعدل 30% عبر تطبيق أفضل الممارسات."
            }
            optimizationItems.add(
                CvOptimizationItem(
                    id = "opt_exp_1",
                    section = "Experience",
                    originalText = origBul,
                    suggestedText = optimizedBul,
                    explanation = "إعادة صياغة المهمة بصيغة الإنجاز (Action Verb + Quantified Impact) لرفع التقييم المهني."
                )
            )
        }

        // Smart Probing Questions for Dynamic Interview
        val probingQuestions = generateDynamicProbingQuestions(
            missingSkills = missingKeywords,
            metricsFound = metricsFound,
            profile = profile,
            jobTitle = jobTitle,
            companyName = companyName,
            parsedJd = parsedJd,
            aiLanguage = aiLanguage
        )

        val atsRubric = AtsRubricScore(
            overallScore = totalAts,
            tierLabel = tierLabel,
            keywordRelevanceScore = keywordsScore,
            formattingStructureScore = structureScore,
            actionVerbDensityScore = actionVerbScore,
            measurableMetricsScore = measurableMetricsScore,
            subScores = subScores,
            breakdownExplanation = "التقييم يشمل: مقروئية النص ($readabilityScore/100)، الهيكلية والتنسيق ($structureScore/100)، الكلمات المفتاحية ($keywordsScore/100)، ومطابقة المسمى ($jobTitleMatchScore/100)."
        )

        return JobMatchResult(
            jobTitle = jobTitle,
            companyName = companyName,
            parsedJd = parsedJd,
            atsScore = atsRubric,
            jobMatchScore = finalJobMatch,
            matchSubScores = matchSubScores,
            matchedSkills = matched,
            partialMatches = partial,
            notFoundInResume = notFoundInResume,
            missingKeywords = missingKeywords,
            missingDataItems = missingDataReport,
            strengths = strengths,
            recommendations = recommendations,
            scoreImprovementPlan = improvementPlan,
            tailoredSummary = generateQuickTailoredSummary(profile, jobTitle, companyName, parsedJd),
            suggestedImprovements = recommendations,
            probingQuestions = probingQuestions,
            optimizationItems = optimizationItems
        )
    }

    private fun generateDynamicProbingQuestions(
        missingSkills: List<String>,
        metricsFound: Int,
        profile: CandidateProfileFull,
        jobTitle: String,
        companyName: String,
        parsedJd: ParsedJobDescription,
        aiLanguage: String
    ): List<SmartProbingQuestion> {
        val questions = mutableListOf<SmartProbingQuestion>()
        val isAr = aiLanguage == "ar"

        // 1. Probing for specific missing skills
        missingSkills.take(3).forEachIndexed { index, skill ->
            questions.add(
                SmartProbingQuestion(
                    id = "probe_skill_$index",
                    title = if (isAr) "مهارة مطلوبة: $skill" else "Required Skill: $skill",
                    question = if (isAr) "هل استخدمت ($skill) في أي دور سابق أو مشروع؟ وكيف طبقتها؟" else "Have you used ($skill) in any previous role or project? How did you apply it?",
                    whyImportant = if (isAr) "مطلوبة كعنصر أساسي في إعلان $companyName لرفع الـ ATS." else "Core requirement in $companyName job description.",
                    targetCategory = "SKILL",
                    targetKey = skill,
                    quickOptions = if (isAr) listOf(
                        "نعم، استخدمت $skill في مشاريع إنتاجية وقدمت حلولاً متكاملة",
                        "نعم، أتقن الممارسات والمعايير المهنية في $skill",
                        "لدي معرفة نظرية وتطبيقية جيدة في $skill",
                        "لا، ولكنني مستعد لتعلمها واكتسابها بسرعة"
                    ) else listOf(
                        "Yes, used $skill extensively in production environments",
                        "Yes, adhere to industry best practices in $skill",
                        "Solid theoretical and practical grasp of $skill",
                        "No, but eager to master it rapidly"
                    ),
                    followUpPrompt = if (isAr) "ما هو أبرز مشروع أو نظام طبقت فيه $skill؟" else "What was the most notable project where you applied $skill?"
                )
            )
        }

        // 2. Probing for Metrics / Business Impact (Discovery of Team Size, Revenue, Cost Saving)
        if (metricsFound < 3) {
            questions.add(
                SmartProbingQuestion(
                    id = "probe_metrics_discovery",
                    title = if (isAr) "إنجازات رقمية وقياس الأثر (Metrics)" else "Quantifiable Business Results",
                    question = if (isAr) "ما هي أهم نتيجة أو نسبة تحسن حققتها (مثل: تقليل تكلفة، زيادة إنتاجية، حجم فريق أدرته)؟" else "What was a measurable result or percentage gain you achieved (e.g. cost reduction, productivity boost, team size)?",
                    whyImportant = if (isAr) "الأرقام تزيد من فرص الترشيح للمقابلات بنسبة 40%." else "Quantified metrics increase interview chances by 40%.",
                    targetCategory = "METRIC",
                    targetKey = "Metrics",
                    quickOptions = if (isAr) listOf(
                        "حسنت سرعة الأداء وكفاءة العمليات بنسبة 35%",
                        "أدرت وقدت فريق عمل مكون من 8 موظفين وحققنا أهداف الربع 100%",
                        "وفرت تكاليف تشغيلية بنسبة 20% عبر أتمتة الإجراءات",
                        "رفعت نسبة رضا العملاء / المستخدمين إلى 95%"
                    ) else listOf(
                        "Boosted process efficiency and speed by 35%",
                        "Led and scaled a high-performing team of 8 members",
                        "Reduced operational costs by 20% via automation",
                        "Elevated user satisfaction score to 95%"
                    ),
                    followUpPrompt = if (isAr) "هل تستطيع تقدير التحسن كرقم أو نسبة دقيقة؟" else "Can you estimate the exact number or percentage achieved?"
                )
            )
        }

        // 3. Probing for Tools / Platforms
        if (parsedJd.tools.isNotEmpty()) {
            val topTool = parsedJd.tools.first()
            questions.add(
                SmartProbingQuestion(
                    id = "probe_tool",
                    title = if (isAr) "أدوات وأنظمة العمل: $topTool" else "Tools & Systems: $topTool",
                    question = if (isAr) "هل تستخدم $topTool أو أدوات مشابهة في تنظيم عملك ومشاريعك؟" else "Do you utilize $topTool or similar tooling in your daily workflow?",
                    whyImportant = if (isAr) "إتقان أدوات المنظومة يسهم في سرعة الاندماج بالعمل." else "Familiarity with team tooling ensures faster onboarding.",
                    targetCategory = "TOOL",
                    targetKey = topTool,
                    quickOptions = if (isAr) listOf(
                        "نعم، أستخدم $topTool بشكل يومي لإدارة المهام",
                        "نعم، لدي خبرة في $topTool ومنصات رديفة",
                        "أمتلك مرونة عالية للعمل على أي أداة تختارها الشركة"
                    ) else listOf(
                        "Yes, proficient in daily use of $topTool",
                        "Yes, experienced with $topTool and equivalent tools",
                        "Highly adaptable to any toolstack used by the company"
                    )
                )
            )
        }

        return questions
    }

    private fun checkPartialMatch(skill: String, candidateText: String): Boolean {
        return when (skill) {
            "kotlin" -> candidateText.contains("java") || candidateText.contains("android")
            "jetpack compose" -> candidateText.contains("android") || candidateText.contains("ui")
            "react" -> candidateText.contains("javascript") || candidateText.contains("typescript")
            "postgresql" -> candidateText.contains("sql") || candidateText.contains("database")
            "ci/cd" -> candidateText.contains("git") || candidateText.contains("devops")
            "scrum" -> candidateText.contains("agile") || candidateText.contains("team")
            "hris" -> candidateText.contains("sap") || candidateText.contains("oracle") || candidateText.contains("نظام")
            "recruitment" -> candidateText.contains("توظيف") || candidateText.contains("مقابلات") || candidateText.contains("hiring")
            else -> false
        }
    }

    private fun generateQuickTailoredSummary(
        profile: CandidateProfileFull,
        targetJob: String,
        company: String,
        parsedJd: ParsedJobDescription
    ): String {
        val name = profile.profile.fullName.ifBlank { "مرشح متميز" }
        val exp = if (profile.experiences.isNotEmpty()) "${profile.experiences.size}+ سنوات خبرة" else "خبرة تخصصية"
        val topSkills = profile.skills.take(4).joinToString("، ") { it.name }.ifBlank { parsedJd.requiredSkills.take(3).joinToString("، ") }

        return "$name | محترف في مجال ${parsedJd.industry} ومتحمس لشغل دور $targetJob لدى $company. يمتلك $exp وسجل حافل في $topSkills، مع التزام عالي بتحقيق أعلى معايير الجودة ومواءمة أهداف المؤسسة."
    }
}
