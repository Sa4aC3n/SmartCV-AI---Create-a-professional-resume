package com.example.data.repository

import com.example.data.ai.AtsEngine
import com.example.data.ai.GeminiCareerService
import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CareerRepository(
    private val database: AppDatabase,
    private val geminiService: GeminiCareerService = GeminiCareerService()
) {
    private val profileDao = database.profileDao()
    private val appDao = database.jobApplicationDao()

    val fullProfileFlow: Flow<CandidateProfileFull> = combine(
        combine(profileDao.getProfile(), profileDao.getExperiences(), profileDao.getEducations()) { p, exp, edu ->
            Triple(p, exp, edu)
        },
        combine(profileDao.getSkills(), profileDao.getProjects(), profileDao.getCertifications()) { sk, prj, cert ->
            Triple(sk, prj, cert)
        },
        combine(profileDao.getCourses(), profileDao.getLanguages(), profileDao.getActivitiesAwards()) { crs, lng, awd ->
            Triple(crs, lng, awd)
        }
    ) { group1, group2, group3 ->
        val (profile, experiences, educations) = group1
        val (skills, projects, certifications) = group2
        val (courses, languages, activitiesAwards) = group3
        CandidateProfileFull(
            profile = profile ?: CandidateProfileEntity(),
            experiences = experiences,
            educations = educations,
            skills = skills,
            projects = projects,
            certifications = certifications,
            courses = courses,
            languages = languages,
            activitiesAwards = activitiesAwards
        )
    }

    val allApplicationsFlow: Flow<List<JobApplicationEntity>> = appDao.getAllApplications()

    suspend fun getFullProfileDirect(): CandidateProfileFull {
        val profile = profileDao.getProfileDirect() ?: CandidateProfileEntity()
        val experiences = profileDao.getExperiencesDirect()
        val educations = profileDao.getEducationsDirect()
        val skills = profileDao.getSkillsDirect()
        val projects = profileDao.getProjectsDirect()
        val certifications = profileDao.getCertificationsDirect()
        val courses = profileDao.getCoursesDirect()
        val languages = profileDao.getLanguagesDirect()
        val activitiesAwards = profileDao.getActivitiesAwardsDirect()

        return CandidateProfileFull(
            profile = profile,
            experiences = experiences,
            educations = educations,
            skills = skills,
            projects = projects,
            certifications = certifications,
            courses = courses,
            languages = languages,
            activitiesAwards = activitiesAwards
        )
    }

    suspend fun saveProfile(profile: CandidateProfileEntity) {
        profileDao.insertOrUpdateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun addExperience(exp: ExperienceEntity) = profileDao.insertExperience(exp)
    suspend fun updateExperience(exp: ExperienceEntity) = profileDao.updateExperience(exp)
    suspend fun deleteExperience(id: Long) = profileDao.deleteExperienceById(id)

    suspend fun addEducation(edu: EducationEntity) = profileDao.insertEducation(edu)
    suspend fun updateEducation(edu: EducationEntity) = profileDao.updateEducation(edu)
    suspend fun deleteEducation(id: Long) = profileDao.deleteEducationById(id)

    suspend fun addSkill(skill: SkillEntity) = profileDao.insertSkill(skill)
    suspend fun deleteSkill(id: Long) = profileDao.deleteSkillById(id)

    suspend fun addProject(prj: ProjectEntity) = profileDao.insertProject(prj)
    suspend fun deleteProject(id: Long) = profileDao.deleteProjectById(id)

    suspend fun addCertification(cert: CertificationEntity) = profileDao.insertCertification(cert)
    suspend fun deleteCertification(id: Long) = profileDao.deleteCertificationById(id)

    suspend fun addCourse(course: CourseEntity) = profileDao.insertCourse(course)
    suspend fun deleteCourse(id: Long) = profileDao.deleteCourseById(id)

    suspend fun addLanguage(language: LanguageProficiencyEntity) = profileDao.insertLanguage(language)
    suspend fun deleteLanguage(id: Long) = profileDao.deleteLanguageById(id)

    suspend fun addActivityAward(award: ActivityAwardEntity) = profileDao.insertActivityAward(award)
    suspend fun deleteActivityAward(id: Long) = profileDao.deleteActivityAwardById(id)

    suspend fun saveJobApplication(app: JobApplicationEntity) = appDao.insertApplication(app)
    suspend fun updateApplicationStatus(id: Long, status: String) = appDao.updateStatus(id, status)
    suspend fun deleteJobApplication(id: Long) = appDao.deleteApplicationById(id)

    suspend fun analyzeJob(
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        aiLanguage: String = "ar"
    ): JobMatchResult {
        val profile = getFullProfileDirect()
        return AtsEngine.analyzeJobMatch(
            profile = profile,
            jobTitle = jobTitle,
            companyName = companyName,
            jobDescription = jobDescription,
            aiLanguage = aiLanguage
        )
    }

    suspend fun optimizeBullet(bullet: String, targetRole: String, tone: String): String {
        return geminiService.optimizeBullet(bullet, targetRole, tone)
    }

    suspend fun generateCoverLetter(
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        tone: String,
        language: String
    ): CoverLetterData {
        val profile = getFullProfileDirect()
        return geminiService.generateCoverLetter(
            profile = profile,
            jobTitle = jobTitle,
            companyName = companyName,
            jobDescription = jobDescription,
            tone = tone,
            language = language
        )
    }

    suspend fun generateLinkedInKit(targetJob: String): LinkedInOptimizationData {
        val profile = getFullProfileDirect()
        return geminiService.generateLinkedInOptimization(profile, targetJob)
    }

    suspend fun generateInterviewQuestions(
        jobTitle: String,
        companyName: String,
        jobDescription: String
    ): List<StarInterviewQuestion> {
        val profile = getFullProfileDirect()
        return geminiService.generateInterviewPrep(profile, jobTitle, companyName, jobDescription)
    }

    suspend fun generateTailoredCv(
        jobTitle: String,
        companyName: String,
        language: String
    ): String {
        val profile = getFullProfileDirect()
        return geminiService.generateFormattedCv(profile, jobTitle, companyName, language)
    }

    suspend fun createApplicationPackage(
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        language: String
    ): ApplicationPackageBundle {
        val profile = getFullProfileDirect()
        val analysis = AtsEngine.analyzeJobMatch(profile, jobTitle, companyName, jobDescription)
        val cvText = generateTailoredCv(jobTitle, companyName, language)
        val coverLetter = generateCoverLetter(jobTitle, companyName, jobDescription, "Professional", language)
        val interviewQuestions = generateInterviewQuestions(jobTitle, companyName, jobDescription)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        return ApplicationPackageBundle(
            candidateName = profile.profile.fullName.ifBlank { "Candidate" },
            jobTitle = jobTitle,
            companyName = companyName,
            language = language,
            matchScore = analysis.jobMatchScore,
            atsScore = analysis.atsScore.overallScore,
            tailoredCvContent = cvText,
            coverLetterContent = coverLetter.fullText,
            topMatchedSkills = analysis.matchedSkills.take(5).map { it.name },
            interviewPrepHighlights = interviewQuestions.take(3).map { "${it.questionAr.ifBlank { it.questionEn }} -> ${it.result}" },
            generatedAtFormatted = dateFormat.format(Date())
        )
    }

    suspend fun clearAllAndInsertNew(
        experiences: List<ExperienceEntity>,
        educations: List<EducationEntity>,
        skills: List<SkillEntity>,
        certifications: List<CertificationEntity>,
        courses: List<CourseEntity>,
        languages: List<LanguageProficiencyEntity>,
        projects: List<ProjectEntity>,
        activitiesAwards: List<ActivityAwardEntity>
    ) {
        val currentProfile = getFullProfileDirect()
        for (exp in currentProfile.experiences) profileDao.deleteExperienceById(exp.id)
        for (edu in currentProfile.educations) profileDao.deleteEducationById(edu.id)
        profileDao.clearSkills()
        for (cert in currentProfile.certifications) profileDao.deleteCertificationById(cert.id)
        for (crs in currentProfile.courses) profileDao.deleteCourseById(crs.id)
        for (lng in currentProfile.languages) profileDao.deleteLanguageById(lng.id)
        for (prj in currentProfile.projects) profileDao.deleteProjectById(prj.id)
        for (awd in currentProfile.activitiesAwards) profileDao.deleteActivityAwardById(awd.id)

        for (exp in experiences) profileDao.insertExperience(exp)
        for (edu in educations) profileDao.insertEducation(edu)
        for (sk in skills) profileDao.insertSkill(sk)
        for (cert in certifications) profileDao.insertCertification(cert)
        for (crs in courses) profileDao.insertCourse(crs)
        for (lng in languages) profileDao.insertLanguage(lng)
        for (prj in projects) profileDao.insertProject(prj)
        for (awd in activitiesAwards) profileDao.insertActivityAward(awd)
    }

    suspend fun populateInitialDataIfEmpty() {
        val existing = profileDao.getProfileDirect()
        if (existing == null || existing.fullName.isBlank()) {
            val sampleProfile = CandidateProfileEntity(
                id = 1L,
                fullName = "طارق المنصوري",
                fullNameEn = "Tariq Al-Mansoor",
                headline = "Senior Android Engineer & AI Specialist",
                email = "tariq.mansoor@example.com",
                phone = "+966 54 123 4567",
                country = "المملكة العربية السعودية",
                city = "الرياض",
                location = "الرياض، المملكة العربية السعودية",
                linkedinUrl = "linkedin.com/in/tariq-almansoor",
                githubUrl = "github.com/tariq-mansoor",
                portfolioUrl = "tariq-portfolio.dev",
                summary = "مهندس برمجيات وتطبيقات أندرويد أول بخبرة 6+ سنوات في بناء أنظمة عالية الأداء بالاعتماد على Jetpack Compose وKotlin وClean Architecture، مع تخصص متقدم في دمج نماذج الذكاء الاصطناعي التوليدي Gemini API وأتمتة مسارات التقديم الوظيفي.",
                targetRole = "Lead Android Engineer / Mobile Architect",
                targetIndustry = "FinTech / Tech Enterprise",
                yearsOfExperience = 6,
                workType = "Hybrid",
                relocationPreference = "نعم، مستعد للانتقال داخل وخارج المملكة",
                travelPreference = "حتى 25% / Up to 25%"
            )
            profileDao.insertOrUpdateProfile(sampleProfile)

            // Experiences
            profileDao.insertExperience(
                ExperienceEntity(
                    jobTitle = "Senior Android Engineer",
                    company = "FinTech Horizons Global",
                    location = "الرياض",
                    startDate = "2022",
                    endDate = "",
                    isCurrent = true,
                    achievements = "• قاد تطوير تطبيق الخدمات المالية الرئيسي باستخدام Jetpack Compose وCoroutines، مما خفض وقت تحميل الشاشات بنسبة 35%.\n• أطلق ميزة الأمان البيومتري والتحقق الثنائي الموثوق لأكثر من 500k مستخدم نشط يومياً.\n• طبق معايير Clean Architecture وأتمتة مسار الـ CI/CD مما قلل من وقت دورة الإصدارات بنسبة 50%."
                )
            )
            profileDao.insertExperience(
                ExperienceEntity(
                    jobTitle = "Mobile Software Engineer",
                    company = "CloudNova Solutions",
                    location = "دبي / عن بُعد",
                    startDate = "2019",
                    endDate = "2022",
                    isCurrent = false,
                    achievements = "• طور 4 تطبيقات متكاملة بنظام Kotlin & Retrofit & Room مع نسبة توافق بلغت 99.8% خالية من الأعطال (Crash-Free Users).\n• حسن استهلاك الذاكرة والبطارية بنسبة 22% عبر تحسين تدفقات الـ Flow والـ Background Workers."
                )
            )

            // Education
            profileDao.insertEducation(
                EducationEntity(
                    degree = "بكالوريوس (Bachelor's)",
                    institution = "جامعة الملك سعود / King Saud University",
                    faculty = "كلية علوم الحاسب والمعلومات",
                    fieldOfStudy = "هندسة البرمجيات والذكاء الاصطناعي",
                    startYear = "2015",
                    graduationYear = "2019",
                    grade = "ممتاز مع مرتبة الشرف الأولى (3.85 / 4.0)",
                    studyStatus = "متخرج / Graduated",
                    isPostgraduate = false
                )
            )
            profileDao.insertEducation(
                EducationEntity(
                    degree = "دبلوم عالي ودراسات عليا (Postgraduate Diploma)",
                    institution = "Google Developer Academy & Stanford Online",
                    faculty = "علوم البيانات المتقدمة والذكاء الاصطناعي",
                    fieldOfStudy = "تطوير تطبيقات الجوال والذكاء الاصطناعي التوليدي",
                    startYear = "2023",
                    graduationYear = "2024",
                    grade = "امتياز (Distinction)",
                    studyStatus = "متخرج / Graduated",
                    isPostgraduate = true
                )
            )

            // Skills
            val initialSkills = listOf(
                SkillEntity(name = "Kotlin", category = "Technical", proficiency = "Expert"),
                SkillEntity(name = "Jetpack Compose", category = "Technical", proficiency = "Expert"),
                SkillEntity(name = "Clean Architecture & MVVM", category = "Technical", proficiency = "Expert"),
                SkillEntity(name = "Room Database & Coroutines", category = "Technical", proficiency = "Advanced"),
                SkillEntity(name = "Gemini AI & REST APIs", category = "Technical", proficiency = "Advanced"),
                SkillEntity(name = "CI/CD & Git", category = "Tools", proficiency = "Advanced"),
                SkillEntity(name = "Leadership & Mentorship", category = "Soft", proficiency = "Advanced"),
                SkillEntity(name = "Problem Solving & Analytical Thinking", category = "Soft", proficiency = "Expert"),
                SkillEntity(name = "العربية (اللغة الأم)", category = "Language", proficiency = "Expert"),
                SkillEntity(name = "English (Professional Fluent)", category = "Language", proficiency = "Advanced")
            )
            initialSkills.forEach { profileDao.insertSkill(it) }

            // Project
            profileDao.insertProject(
                ProjectEntity(
                    title = "AI Career Suite & ATS Optimizer",
                    role = "Lead Architect & Developer",
                    description = "منصة متكاملة لتحليل السير الذاتية وتوليد خطابات التقديم ومطابقة الكلمات المفتاحية بالذكاء الاصطناعي.",
                    technologies = "Jetpack Compose, Room, Kotlin, Gemini API, M3 Design",
                    projectUrl = "https://github.com/tariq-mansoor/career-suite"
                )
            )

            // Certification
            profileDao.insertCertification(
                CertificationEntity(
                    name = "Google Associate Android Developer (AAD)",
                    issuer = "Google Developers Certification",
                    issueDate = "2023",
                    credentialUrl = "https://credential.google.com/verify/aad-12345"
                )
            )

            // Sample job application
            profileDao.getProfileDirect() // sync
            appDao.insertApplication(
                JobApplicationEntity(
                    jobTitle = "Staff Android Developer",
                    companyName = "Aramco Digital & Innovation",
                    location = "الظهران / الرياض",
                    salaryRange = "32,000 - 38,000 SAR",
                    jobDescription = "نبحث عن مهندس أندرويد أول لقيادة الجيل القادم من الأنظمة السحابية والحلول الذكية. المتطلبات: خبرة عميقة في Kotlin، Jetpack Compose، Clean Architecture، اختبارات الأداء Unit Testing، ومعرفة بتقنيات الذكاء الاصطناعي.",
                    status = "INTERVIEW",
                    appliedDate = System.currentTimeMillis() - (3 * 86400000L),
                    followUpDate = System.currentTimeMillis() + (2 * 86400000L),
                    atsScore = 88,
                    jobMatchScore = 92,
                    matchedSkills = "Kotlin, Jetpack Compose, Clean Architecture, Gemini AI",
                    partialSkills = "Unit Testing, Cloud Integration",
                    missingKeywords = "GraphQL, Microservices",
                    tailoredSummary = "مهندس أندرويد متخصص مع سجل إنجازات حافل في FinTech وتقديم أنظمة تخدم نصف مليون مستخدم، متحمس للانضمام لفريق أرامكو الرقمية.",
                    tailoredCoverLetter = "يسرني التقدم لمنصب Staff Android Developer لدى أرامكو الرقمية...",
                    notes = "المقابلة التقنية الأولى مجدولة يوم الخميس القادم الساعة 11:00 صباحاً مع قائد الفريق التقني."
                )
            )
        }
    }
}
