package com.example.data.importer

import com.example.data.local.*
import com.example.data.model.CandidateProfileFull
import java.io.File

/**
 * Supported File Formats for CV Upload and Extraction
 */
enum class SupportedImportFormat(
    val extension: String,
    val mimeTypes: List<String>,
    val displayName: String,
    val iconEmoji: String
) {
    PDF("pdf", listOf("application/pdf"), "PDF Document", "📕"),
    DOCX("docx", listOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/zip"), "Word Document (.docx)", "📄"),
    DOC("doc", listOf("application/msword"), "Word Legacy (.doc)", "📝"),
    JPG("jpg", listOf("image/jpeg", "image/jpg"), "JPEG Image", "🖼️"),
    PNG("png", listOf("image/png"), "PNG Image", "🎨"),
    TXT("txt", listOf("text/plain"), "Text Document", "📋");

    companion object {
        fun fromExtension(ext: String): SupportedImportFormat? {
            val clean = ext.lowercase().trim().removePrefix(".")
            return values().firstOrNull { it.extension == clean || (clean == "jpeg" && it == JPG) }
        }

        fun fromFileName(fileName: String): SupportedImportFormat? {
            val dotIndex = fileName.lastIndexOf('.')
            if (dotIndex == -1) return null
            return fromExtension(fileName.substring(dotIndex + 1))
        }
    }
}

/**
 * Progress stages during file processing and AI parsing
 */
enum class ImportProcessingStep(val titleAr: String, val titleEn: String) {
    READING_FILE("قراءة الملف والتحقق من سلامته", "Reading file & verification"),
    EXTRACTING_TEXT("استخراج النص والمحتوى (Text / OCR)", "Extracting text & OCR"),
    AI_ANALYSIS("تحليل البيانات بالذكاء الاصطناعي", "AI analysis & section parsing"),
    ORGANIZING_DATA("تنظيم وتبويب المعلومات في الحقول", "Structuring data & mapping"),
    PREPARING_REVIEW("تجهيز شاشة المراجعة التفاعلية", "Preparing review interface"),
    COMPLETED("تم استخراج بيانات سيرتك الذاتية بنجاح!", "CV data extracted successfully!")
}

/**
 * Data Review & Verification status for each extracted fact
 */
enum class FieldVerificationStatus {
    CONFIRMED,       // High confidence, clearly present in CV
    NEEDS_REVIEW,    // Extracted but needs user attention/check
    OPTIONAL_EMPTY   // Was not found in CV
}

/**
 * Parsed Resume Data container for user review before merging/saving
 */
data class ParsedCvReviewModel(
    val rawExtractedText: String = "",
    val fileName: String = "",
    val fileSizeFormatted: String = "",
    val detectedLanguage: String = "ar", // "ar", "en", "mixed"
    val isScannedOcr: Boolean = false,
    
    // Extracted Counts & Confidence
    val extractedFactsCount: Int = 0,
    val highConfidenceCount: Int = 0,
    val reviewWarnings: List<String> = emptyList(),

    // 1. Personal & Contact Info
    var fullName: String = "",
    var fullNameEn: String = "",
    var headline: String = "",
    var email: String = "",
    var phone: String = "",
    var country: String = "",
    var city: String = "",
    var addressLocation: String = "",
    var linkedinUrl: String = "",
    var githubUrl: String = "",
    var portfolioUrl: String = "",

    // 2. Professional Summary
    var summary: String = "",

    // 3. Work Experiences
    val experiences: MutableList<ExperienceEntity> = mutableListOf(),

    // 4. Educations
    val educations: MutableList<EducationEntity> = mutableListOf(),

    // 5. Skills
    val skills: MutableList<SkillEntity> = mutableListOf(),

    // 6. Certifications
    val certifications: MutableList<CertificationEntity> = mutableListOf(),

    // 7. Courses & Training
    val courses: MutableList<CourseEntity> = mutableListOf(),

    // 8. Languages
    val languages: MutableList<LanguageProficiencyEntity> = mutableListOf(),

    // 9. Key Projects
    val projects: MutableList<ProjectEntity> = mutableListOf(),

    // 10. Activities, Honors & Awards
    val activitiesAwards: MutableList<ActivityAwardEntity> = mutableListOf()
) {
    fun calculateTotalFacts(): Int {
        var count = 0
        if (fullName.isNotBlank()) count++
        if (headline.isNotBlank()) count++
        if (email.isNotBlank()) count++
        if (phone.isNotBlank()) count++
        if (city.isNotBlank() || country.isNotBlank()) count++
        if (linkedinUrl.isNotBlank()) count++
        if (githubUrl.isNotBlank()) count++
        if (summary.isNotBlank()) count++
        count += experiences.size * 3
        count += educations.size * 2
        count += skills.size
        count += certifications.size
        count += courses.size
        count += languages.size
        count += projects.size
        count += activitiesAwards.size
        return count
    }
}

/**
 * User decision when existing profile data already exists
 */
enum class ImportSaveStrategy {
    REPLACE_ALL,       // Replace current CV data with new imported CV
    MERGE_SMART,       // Append new experiences, skills, certs without duplicating existing
    CREATE_NEW_PROFILE // Overwrite profile and keep backup
}
