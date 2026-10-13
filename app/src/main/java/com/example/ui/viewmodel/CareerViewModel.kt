package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.importer.*
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.repository.CareerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CareerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = CareerRepository(database)
    val importManager = CvImportManager(repository)

    val importStep: StateFlow<ImportProcessingStep?> = importManager.currentStep
    val isImportProcessing: StateFlow<Boolean> = importManager.isProcessing
    val parsedReviewData: StateFlow<ParsedCvReviewModel?> = importManager.parsedReviewData
    val importErrorMessage: StateFlow<String?> = importManager.errorMessage

    val profileState: StateFlow<CandidateProfileFull> = repository.fullProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CandidateProfileFull()
        )

    val readinessState: StateFlow<ProfileReadinessReport> = profileState
        .map { it.calculateReadiness() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileReadinessReport(0, false, emptyList(), emptyList())
        )

    val applicationsState: StateFlow<List<JobApplicationEntity>> = repository.allApplicationsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _jobMatchResult = MutableStateFlow<JobMatchResult?>(null)
    val jobMatchResult: StateFlow<JobMatchResult?> = _jobMatchResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _generatedCoverLetter = MutableStateFlow<CoverLetterData?>(null)
    val generatedCoverLetter: StateFlow<CoverLetterData?> = _generatedCoverLetter.asStateFlow()

    private val _generatedLinkedIn = MutableStateFlow<LinkedInOptimizationData?>(null)
    val generatedLinkedIn: StateFlow<LinkedInOptimizationData?> = _generatedLinkedIn.asStateFlow()

    private val _interviewQuestions = MutableStateFlow<List<StarInterviewQuestion>>(emptyList())
    val interviewQuestions: StateFlow<List<StarInterviewQuestion>> = _interviewQuestions.asStateFlow()

    private val _generatedCvText = MutableStateFlow("")
    val generatedCvText: StateFlow<String> = _generatedCvText.asStateFlow()

    private val _applicationPackage = MutableStateFlow<ApplicationPackageBundle?>(null)
    val applicationPackage: StateFlow<ApplicationPackageBundle?> = _applicationPackage.asStateFlow()

    private val _optimizedBulletResult = MutableStateFlow("")
    val optimizedBulletResult: StateFlow<String> = _optimizedBulletResult.asStateFlow()

    private val _languageConfig = MutableStateFlow(
        MultiLanguageConfig(
            appLanguage = "ar",
            resumeLanguage = "en",
            jobDescriptionLanguage = "en",
            aiResponseLanguage = "ar"
        )
    )
    val languageConfig: StateFlow<MultiLanguageConfig> = _languageConfig.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("ar") // legacy helper
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private var lastJobTitle: String = ""
    private var lastCompanyName: String = ""
    private var lastJobDescription: String = ""

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.populateInitialDataIfEmpty()
        }
    }

    fun updateLanguageConfig(config: MultiLanguageConfig) {
        _languageConfig.value = config
        _selectedLanguage.value = config.appLanguage
    }

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
        _languageConfig.value = _languageConfig.value.copy(appLanguage = lang)
    }

    fun saveProfile(profile: CandidateProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            _toastMessage.emit("تم حفظ الملف الشخصي بنجاح / Profile Saved")
        }
    }

    fun updateProfileSummary(newSummary: String, newRole: String = "") {
        viewModelScope.launch {
            val current = profileState.value.profile
            val updated = current.copy(
                summary = newSummary,
                targetRole = if (newRole.isNotBlank()) newRole else current.targetRole
            )
            repository.saveProfile(updated)
        }
    }

    fun addExperience(exp: ExperienceEntity) {
        viewModelScope.launch {
            repository.addExperience(exp)
            _toastMessage.emit("تمت إضافة الخبرة المهنية / Experience Added")
        }
    }

    fun updateExperience(exp: ExperienceEntity) {
        viewModelScope.launch {
            repository.updateExperience(exp)
            _toastMessage.emit("تم تحديث الخبرة / Experience Updated")
        }
    }

    fun deleteExperience(id: Long) {
        viewModelScope.launch {
            repository.deleteExperience(id)
            _toastMessage.emit("تم حذف الخبرة / Experience Deleted")
        }
    }

    fun addEducation(edu: EducationEntity) {
        viewModelScope.launch {
            repository.addEducation(edu)
            _toastMessage.emit("تمت إضافة المؤهل التعليمي / Education Added")
        }
    }

    fun deleteEducation(id: Long) {
        viewModelScope.launch {
            repository.deleteEducation(id)
        }
    }

    fun addSkill(name: String, category: String, proficiency: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addSkill(SkillEntity(name = name.trim(), category = category, proficiency = proficiency))
        }
    }

    fun deleteSkill(id: Long) {
        viewModelScope.launch {
            repository.deleteSkill(id)
        }
    }

    fun addProject(prj: ProjectEntity) {
        viewModelScope.launch {
            repository.addProject(prj)
            _toastMessage.emit("تمت إضافة المشروع / Project Added")
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
        }
    }

    fun addCertification(cert: CertificationEntity) {
        viewModelScope.launch {
            repository.addCertification(cert)
            _toastMessage.emit("تمت إضافة الشهادة / Certification Added")
        }
    }

    fun deleteCertification(id: Long) {
        viewModelScope.launch {
            repository.deleteCertification(id)
        }
    }

    fun addCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.addCourse(course)
            _toastMessage.emit("تمت إضافة الدورة التدريبية / Course Added")
        }
    }

    fun deleteCourse(id: Long) {
        viewModelScope.launch {
            repository.deleteCourse(id)
            _toastMessage.emit("تم حذف الدورة")
        }
    }

    fun addLanguage(lang: LanguageProficiencyEntity) {
        viewModelScope.launch {
            repository.addLanguage(lang)
            _toastMessage.emit("تمت إضافة اللغة / Language Added")
        }
    }

    fun deleteLanguage(id: Long) {
        viewModelScope.launch {
            repository.deleteLanguage(id)
            _toastMessage.emit("تم حذف اللغة")
        }
    }

    fun addActivityAward(act: ActivityAwardEntity) {
        viewModelScope.launch {
            repository.addActivityAward(act)
            _toastMessage.emit("تمت إضافة الجائزة/النشاط / Award Added")
        }
    }

    fun deleteActivityAward(id: Long) {
        viewModelScope.launch {
            repository.deleteActivityAward(id)
            _toastMessage.emit("تم حذف النشاط")
        }
    }

    fun applyOptimizationItem(item: CvOptimizationItem, approvedText: String) {
        viewModelScope.launch {
            val currentProfile = profileState.value
            when (item.section) {
                "Summary" -> {
                    repository.saveProfile(currentProfile.profile.copy(summary = approvedText))
                }
                "Experience" -> {
                    if (currentProfile.experiences.isNotEmpty()) {
                        val firstExp = currentProfile.experiences.first()
                        val updatedAchievements = firstExp.achievements.replace(item.originalText, approvedText)
                        if (updatedAchievements != firstExp.achievements) {
                            repository.updateExperience(firstExp.copy(achievements = updatedAchievements))
                        } else {
                            repository.updateExperience(firstExp.copy(achievements = "${firstExp.achievements}\n• $approvedText"))
                        }
                    }
                }
            }
            _toastMessage.emit("تم اعتماد التعديل وتحديث السيرة الذاتية بنجاح! 🎉")

            // Re-analyze
            if (lastJobTitle.isNotBlank()) {
                val updatedResult = repository.analyzeJob(
                    jobTitle = lastJobTitle,
                    companyName = lastCompanyName,
                    jobDescription = lastJobDescription,
                    aiLanguage = _languageConfig.value.aiResponseLanguage
                )
                _jobMatchResult.value = updatedResult
            }
        }
    }

    fun analyzeJob(jobTitle: String, companyName: String, jobDescription: String) {
        if (jobTitle.isBlank() && jobDescription.isBlank()) return
        lastJobTitle = jobTitle
        lastCompanyName = companyName
        lastJobDescription = jobDescription
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = repository.analyzeJob(
                    jobTitle = jobTitle,
                    companyName = companyName,
                    jobDescription = jobDescription,
                    aiLanguage = _languageConfig.value.aiResponseLanguage
                )
                _jobMatchResult.value = result
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun applyProbingAnswer(
        question: SmartProbingQuestion,
        answer: String,
        currentJobTitle: String = lastJobTitle,
        currentCompanyName: String = lastCompanyName,
        currentJd: String = lastJobDescription
    ) {
        if (answer.isBlank()) return
        viewModelScope.launch {
            when (question.targetCategory) {
                "SKILL" -> {
                    // Add skill to user profile
                    repository.addSkill(
                        SkillEntity(
                            name = question.targetKey.ifBlank { answer.take(30) },
                            category = "Technical",
                            proficiency = "Proficient"
                        )
                    )
                }
                "METRIC" -> {
                    // Enrich first experience or add to profile summary
                    val currentProfile = profileState.value
                    if (currentProfile.experiences.isNotEmpty()) {
                        val firstExp = currentProfile.experiences.first()
                        val updatedAchievements = if (firstExp.achievements.isNotBlank()) {
                            "${firstExp.achievements}\n• $answer"
                        } else {
                            "• $answer"
                        }
                        repository.updateExperience(firstExp.copy(achievements = updatedAchievements))
                    } else {
                        val currentSummary = currentProfile.profile.summary
                        val updatedSummary = if (currentSummary.isNotBlank()) "$currentSummary | $answer" else answer
                        repository.saveProfile(currentProfile.profile.copy(summary = updatedSummary))
                    }
                }
                "CERTIFICATION" -> {
                    repository.addCertification(
                        CertificationEntity(
                            name = answer.take(50),
                            issuer = "Verified Credential",
                            issueDate = "2024"
                        )
                    )
                }
                else -> {
                    repository.addSkill(
                        SkillEntity(name = answer.take(30), category = "General", proficiency = "Proficient")
                    )
                }
            }

            _toastMessage.emit("تم تطبيق الإجابة وتحديث الملف وإعادة احتساب ATS بنجاح! 🎉")

            // Re-run job analysis with updated profile data
            val jTitle = currentJobTitle.ifBlank { lastJobTitle }
            val cName = currentCompanyName.ifBlank { lastCompanyName }
            val jDesc = currentJd.ifBlank { lastJobDescription }
            if (jTitle.isNotBlank()) {
                val updatedResult = repository.analyzeJob(
                    jobTitle = jTitle,
                    companyName = cName,
                    jobDescription = jDesc,
                    aiLanguage = _languageConfig.value.aiResponseLanguage
                )
                _jobMatchResult.value = updatedResult
            }
        }
    }

    fun optimizeBullet(bullet: String, targetRole: String, tone: String = "Impactful") {
        if (bullet.isBlank()) return
        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val result = repository.optimizeBullet(bullet, targetRole, tone)
                _optimizedBulletResult.value = result
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun generateCoverLetter(
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        tone: String = "Professional",
        language: String = _selectedLanguage.value
    ) {
        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val cl = repository.generateCoverLetter(jobTitle, companyName, jobDescription, tone, language)
                _generatedCoverLetter.value = cl
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun generateLinkedIn(targetJob: String) {
        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val li = repository.generateLinkedInKit(targetJob)
                _generatedLinkedIn.value = li
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun generateInterviewPrep(jobTitle: String, companyName: String, jobDescription: String) {
        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val qList = repository.generateInterviewQuestions(jobTitle, companyName, jobDescription)
                _interviewQuestions.value = qList
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    private val _selectedTemplate = MutableStateFlow(ResumeTemplate.STRICT_ATS)
    val selectedTemplate: StateFlow<ResumeTemplate> = _selectedTemplate.asStateFlow()

    private val _selectedExportFormat = MutableStateFlow(ExportFormat.HTML)
    val selectedExportFormat: StateFlow<ExportFormat> = _selectedExportFormat.asStateFlow()

    private val _exportedDocumentContent = MutableStateFlow("")
    val exportedDocumentContent: StateFlow<String> = _exportedDocumentContent.asStateFlow()

    fun setSelectedTemplate(template: ResumeTemplate) {
        _selectedTemplate.value = template
        refreshDocumentExport()
    }

    fun setSelectedExportFormat(format: ExportFormat) {
        _selectedExportFormat.value = format
        refreshDocumentExport()
    }

    fun refreshDocumentExport() {
        val currentProfile = profileState.value
        val doc = com.example.data.document.ResumeDocumentEngine.generateDocument(
            profile = currentProfile,
            targetJob = lastJobTitle.ifBlank { currentProfile.profile.headline.ifBlank { "Professional" } },
            companyName = lastCompanyName.ifBlank { "Company" },
            template = _selectedTemplate.value,
            format = _selectedExportFormat.value,
            language = _selectedLanguage.value
        )
        _exportedDocumentContent.value = doc
    }

    fun answerProbingQuestion(questionId: String, answer: String) {
        val current = _jobMatchResult.value ?: return
        val updatedQuestions = current.probingQuestions.map { q ->
            if (q.id == questionId) q.copy(isAnswered = true, answeredValue = answer) else q
        }
        _jobMatchResult.value = current.copy(probingQuestions = updatedQuestions)
        viewModelScope.launch {
            _toastMessage.emit("تم حفظ الإجابة وتحديث بيانات التخصيص!")
        }
    }

    fun applyOptimizationItem(itemId: String, accepted: Boolean) {
        val current = _jobMatchResult.value ?: return
        val updatedItems = current.optimizationItems.map { opt ->
            if (opt.id == itemId) opt.copy(status = if (accepted) "ACCEPTED" else "REJECTED") else opt
        }
        _jobMatchResult.value = current.copy(optimizationItems = updatedItems)
        viewModelScope.launch {
            _toastMessage.emit(if (accepted) "تم تطبيق التحسين بنجاح!" else "تم رفض المقترح")
        }
    }

    fun generateTailoredCv(jobTitle: String, companyName: String, language: String) {
        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val cv = repository.generateTailoredCv(jobTitle, companyName, language)
                _generatedCvText.value = cv
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun generateApplicationPackage(
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        language: String = _selectedLanguage.value
    ) {
        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val pkg = repository.createApplicationPackage(jobTitle, companyName, jobDescription, language)
                _applicationPackage.value = pkg
                _toastMessage.emit("تم تجهيز حزمة التقديم الشاملة بنجاح!")
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun saveJobApplicationFromAnalysis(
        jobTitle: String,
        companyName: String,
        location: String,
        jobDescription: String,
        status: String = "SAVED"
    ) {
        val analysis = _jobMatchResult.value
        val app = JobApplicationEntity(
            jobTitle = jobTitle,
            companyName = companyName,
            location = location,
            jobDescription = jobDescription,
            status = status,
            appliedDate = if (status == "APPLIED") System.currentTimeMillis() else null,
            atsScore = analysis?.atsScore?.overallScore ?: 75,
            jobMatchScore = analysis?.jobMatchScore ?: 80,
            matchedSkills = analysis?.matchedSkills?.joinToString(", ") { it.name } ?: "",
            partialSkills = analysis?.partialMatches?.joinToString(", ") { it.name } ?: "",
            missingKeywords = analysis?.missingKeywords?.joinToString(", ") ?: "",
            tailoredSummary = analysis?.tailoredSummary ?: "",
            tailoredCoverLetter = _generatedCoverLetter.value?.fullText ?: "",
            notes = "تم إنشاؤها عبر محلل الوظائف الذكي"
        )
        viewModelScope.launch {
            repository.saveJobApplication(app)
            _toastMessage.emit("تمت إضافة الوظيفة إلى سجل المتابعة / Application Saved")
        }
    }

    fun updateApplicationStatus(id: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateApplicationStatus(id, newStatus)
            _toastMessage.emit("تم تحديث حالة الطلب إلى $newStatus")
        }
    }

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgressMessage = MutableStateFlow("")
    val exportProgressMessage: StateFlow<String> = _exportProgressMessage.asStateFlow()

    private val _exportedFileResult = MutableStateFlow<com.example.data.document.ExportedFileResult?>(null)
    val exportedFileResult: StateFlow<com.example.data.document.ExportedFileResult?> = _exportedFileResult.asStateFlow()

    private val _exportError = MutableStateFlow<String?>(null)
    val exportError: StateFlow<String?> = _exportError.asStateFlow()

    private val _showExportSuccessDialog = MutableStateFlow(false)
    val showExportSuccessDialog: StateFlow<Boolean> = _showExportSuccessDialog.asStateFlow()

    private val _showPreviewDialog = MutableStateFlow(false)
    val showPreviewDialog: StateFlow<Boolean> = _showPreviewDialog.asStateFlow()

    fun setShowPreviewDialog(show: Boolean) {
        _showPreviewDialog.value = show
    }

    fun dismissExportSuccessDialog() {
        _showExportSuccessDialog.value = false
    }

    fun clearExportError() {
        _exportError.value = null
    }

    fun exportResumeDocument(
        context: android.content.Context,
        format: ExportFormat,
        targetJob: String,
        companyName: String,
        language: String
    ) {
        viewModelScope.launch {
            _isExporting.value = true
            _exportProgressMessage.value = "جاري إعداد وتصدير ملف ${format.label}..."
            _exportError.value = null

            try {
                val profile = profileState.value
                val result = com.example.data.document.ResumeExportManager.exportResume(
                    context = context,
                    profile = profile,
                    targetJob = targetJob.ifBlank { profile.profile.headline.ifBlank { "Professional" } },
                    companyName = companyName.ifBlank { "Company" },
                    template = _selectedTemplate.value,
                    format = format,
                    language = language
                )

                if (result.isSuccess) {
                    val exportResult = result.getOrThrow()
                    _exportedFileResult.value = exportResult
                    _showExportSuccessDialog.value = true
                    _toastMessage.emit("تم تصدير ${exportResult.fileName} بنجاح! (${exportResult.formattedSize})")
                } else {
                    val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "حدث خطأ أثناء التصدير"
                    _exportError.value = errorMsg
                    _toastMessage.emit("فشل التصدير: $errorMsg")
                }
            } catch (e: Exception) {
                val errorMsg = e.localizedMessage ?: "حدث خطأ غير متوقع"
                _exportError.value = errorMsg
                _toastMessage.emit("فشل التصدير: $errorMsg")
            } finally {
                _isExporting.value = false
                _exportProgressMessage.value = ""
            }
        }
    }

    fun deleteApplication(id: Long) {
        viewModelScope.launch {
            repository.deleteJobApplication(id)
            _toastMessage.emit("تم حذف الطلب")
        }
    }

    fun importResumeFile(context: Context, uri: Uri) {
        viewModelScope.launch {
            val success = importManager.processResumeFile(context, uri)
            if (success) {
                _toastMessage.emit("تم استخراج بيانات سيرتك الذاتية بنجاح! يرجى مراجعتها.")
            }
        }
    }

    fun commitImportedCv(
        reviewedModel: ParsedCvReviewModel,
        strategy: ImportSaveStrategy,
        onSuccessNavigateToCvStudio: () -> Unit
    ) {
        viewModelScope.launch {
            val success = importManager.commitReviewedData(reviewedModel, strategy)
            if (success) {
                _toastMessage.emit("تم استيراد وتطبيق بيانات السيرة الذاتية بنجاح في CV Studio 🎉")
                onSuccessNavigateToCvStudio()
            }
        }
    }

    fun dismissImportReview() {
        importManager.dismissReview()
    }
}
