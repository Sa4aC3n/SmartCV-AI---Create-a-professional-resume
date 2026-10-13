package com.example.data.importer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.*
import com.example.data.model.CandidateProfileFull
import com.example.data.repository.CareerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

class CvImportManager(
    private val repository: CareerRepository,
    private val aiParser: CvAiParserService = CvAiParserService()
) {

    private val _currentStep = MutableStateFlow<ImportProcessingStep?>(null)
    val currentStep: StateFlow<ImportProcessingStep?> = _currentStep.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _parsedReviewData = MutableStateFlow<ParsedCvReviewModel?>(null)
    val parsedReviewData: StateFlow<ParsedCvReviewModel?> = _parsedReviewData.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Entry point for file upload flow:
     * 1. Validate & Read File
     * 2. Extract Text & OCR
     * 3. AI Parsing
     * 4. Organize Structured Data
     * 5. Emit Parsed Model for User Interactive Review
     */
    suspend fun processResumeFile(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        _isProcessing.value = true
        _errorMessage.value = null
        _parsedReviewData.value = null

        try {
            // Stage 1: Reading & Validation
            _currentStep.value = ImportProcessingStep.READING_FILE
            val (fileName, fileSizeBytes) = getFileInfo(context, uri)
            val format = SupportedImportFormat.fromFileName(fileName)
            val sizeFormatted = formatFileSize(fileSizeBytes)

            delay(350) // smooth step visual feedback

            // Stage 2: Extract text / OCR
            _currentStep.value = ImportProcessingStep.EXTRACTING_TEXT
            val extractionResult = CvTextExtractor.extractContent(context, uri, fileName)

            if (extractionResult.text.isBlank() && extractionResult.imageBase64.isNullOrBlank()) {
                _errorMessage.value = "تعذر قراءة محتوى الملف. يرجى التأكد من أن الملف بصيغة PDF أو Word أو صورة صالحة."
                _isProcessing.value = false
                _currentStep.value = null
                return@withContext false
            }

            delay(350)

            // Stage 3: AI Analysis
            _currentStep.value = ImportProcessingStep.AI_ANALYSIS
            val parsedModel = aiParser.parseResumeContent(
                extractionResult = extractionResult,
                fileName = fileName,
                fileSizeFormatted = sizeFormatted
            )

            delay(300)

            // Stage 4: Organizing Data
            _currentStep.value = ImportProcessingStep.ORGANIZING_DATA
            delay(300)

            // Stage 5: Preparing Interactive Review
            _currentStep.value = ImportProcessingStep.PREPARING_REVIEW
            delay(200)

            _currentStep.value = ImportProcessingStep.COMPLETED
            _parsedReviewData.value = parsedModel
            _isProcessing.value = false
            true
        } catch (e: Exception) {
            _errorMessage.value = "حدث خطأ أثناء معالجة السيرة الذاتية: ${e.localizedMessage ?: "يرجى المحاولة مرة أخرى."}"
            _isProcessing.value = false
            _currentStep.value = null
            false
        }
    }

    /**
     * Saves or merges the reviewed data into the Room Database according to chosen strategy.
     */
    suspend fun commitReviewedData(
        reviewedModel: ParsedCvReviewModel,
        strategy: ImportSaveStrategy
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            when (strategy) {
                ImportSaveStrategy.REPLACE_ALL -> {
                    // Update Profile Entity
                    val updatedProfile = CandidateProfileEntity(
                        id = 1L,
                        fullName = reviewedModel.fullName,
                        fullNameEn = reviewedModel.fullNameEn,
                        headline = reviewedModel.headline,
                        email = reviewedModel.email,
                        phone = reviewedModel.phone,
                        country = reviewedModel.country,
                        city = reviewedModel.city,
                        location = reviewedModel.addressLocation.ifBlank { "${reviewedModel.city}, ${reviewedModel.country}".trim(',', ' ') },
                        linkedinUrl = reviewedModel.linkedinUrl,
                        githubUrl = reviewedModel.githubUrl,
                        portfolioUrl = reviewedModel.portfolioUrl,
                        summary = reviewedModel.summary,
                        targetRole = reviewedModel.headline,
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.saveProfile(updatedProfile)

                    // Clear & Replace list collections
                    repository.clearAllAndInsertNew(
                        experiences = reviewedModel.experiences,
                        educations = reviewedModel.educations,
                        skills = reviewedModel.skills,
                        certifications = reviewedModel.certifications,
                        courses = reviewedModel.courses,
                        languages = reviewedModel.languages,
                        projects = reviewedModel.projects,
                        activitiesAwards = reviewedModel.activitiesAwards
                    )
                }

                ImportSaveStrategy.MERGE_SMART -> {
                    val currentProfile = repository.getFullProfileDirect()
                    
                    // Merge fields without overwriting non-empty existing data unless user provided new
                    val mergedProfile = currentProfile.profile.copy(
                        fullName = reviewedModel.fullName.ifBlank { currentProfile.profile.fullName },
                        fullNameEn = reviewedModel.fullNameEn.ifBlank { currentProfile.profile.fullNameEn },
                        headline = reviewedModel.headline.ifBlank { currentProfile.profile.headline },
                        email = reviewedModel.email.ifBlank { currentProfile.profile.email },
                        phone = reviewedModel.phone.ifBlank { currentProfile.profile.phone },
                        city = reviewedModel.city.ifBlank { currentProfile.profile.city },
                        country = reviewedModel.country.ifBlank { currentProfile.profile.country },
                        location = reviewedModel.addressLocation.ifBlank { currentProfile.profile.location },
                        linkedinUrl = reviewedModel.linkedinUrl.ifBlank { currentProfile.profile.linkedinUrl },
                        githubUrl = reviewedModel.githubUrl.ifBlank { currentProfile.profile.githubUrl },
                        portfolioUrl = reviewedModel.portfolioUrl.ifBlank { currentProfile.profile.portfolioUrl },
                        summary = reviewedModel.summary.ifBlank { currentProfile.profile.summary },
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.saveProfile(mergedProfile)

                    // Merge lists (append new items)
                    for (exp in reviewedModel.experiences) repository.addExperience(exp)
                    for (edu in reviewedModel.educations) repository.addEducation(edu)
                    
                    val existingSkillNames = currentProfile.skills.map { it.name.lowercase().trim() }.toSet()
                    for (sk in reviewedModel.skills) {
                        if (!existingSkillNames.contains(sk.name.lowercase().trim())) {
                            repository.addSkill(sk)
                        }
                    }

                    for (cert in reviewedModel.certifications) repository.addCertification(cert)
                    for (crs in reviewedModel.courses) repository.addCourse(crs)
                    for (lng in reviewedModel.languages) repository.addLanguage(lng)
                    for (prj in reviewedModel.projects) repository.addProject(prj)
                    for (awd in reviewedModel.activitiesAwards) repository.addActivityAward(awd)
                }

                ImportSaveStrategy.CREATE_NEW_PROFILE -> {
                    // Similar to replace all fresh
                    val newProfile = CandidateProfileEntity(
                        id = 1L,
                        fullName = reviewedModel.fullName,
                        fullNameEn = reviewedModel.fullNameEn,
                        headline = reviewedModel.headline,
                        email = reviewedModel.email,
                        phone = reviewedModel.phone,
                        country = reviewedModel.country,
                        city = reviewedModel.city,
                        location = reviewedModel.addressLocation,
                        linkedinUrl = reviewedModel.linkedinUrl,
                        githubUrl = reviewedModel.githubUrl,
                        portfolioUrl = reviewedModel.portfolioUrl,
                        summary = reviewedModel.summary,
                        targetRole = reviewedModel.headline,
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.saveProfile(newProfile)
                    repository.clearAllAndInsertNew(
                        experiences = reviewedModel.experiences,
                        educations = reviewedModel.educations,
                        skills = reviewedModel.skills,
                        certifications = reviewedModel.certifications,
                        courses = reviewedModel.courses,
                        languages = reviewedModel.languages,
                        projects = reviewedModel.projects,
                        activitiesAwards = reviewedModel.activitiesAwards
                    )
                }
            }

            // Reset review state once committed
            _parsedReviewData.value = null
            _currentStep.value = null
            true
        } catch (e: Exception) {
            _errorMessage.value = "فشل في حفظ وتطبيق بيانات الـ CV: ${e.localizedMessage}"
            false
        }
    }

    fun dismissReview() {
        _parsedReviewData.value = null
        _currentStep.value = null
        _errorMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun getFileInfo(context: Context, uri: Uri): Pair<String, Long> {
        var name = "resume_document"
        var size = 0L
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) name = cursor.getString(nameIndex) ?: name
                    if (sizeIndex != -1) size = cursor.getLong(sizeIndex)
                }
            }
        } catch (e: Exception) {
            // ignore
        }
        return Pair(name, size)
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes <= 0 -> "Unknown size"
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }
}
