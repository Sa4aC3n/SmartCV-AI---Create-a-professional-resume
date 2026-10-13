package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "candidate_profile")
data class CandidateProfileEntity(
    @PrimaryKey val id: Long = 1L,
    val fullName: String = "",
    val fullNameEn: String = "",
    val headline: String = "",
    val email: String = "",
    val phone: String = "",
    val country: String = "",
    val city: String = "",
    val location: String = "",
    val linkedinUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = "",
    val summary: String = "",
    val targetRole: String = "",
    val targetIndustry: String = "",
    val yearsOfExperience: Int = 0,
    val workType: String = "Hybrid", // Remote, Hybrid, On-site, Any
    val relocationPreference: String = "مستعد للانتقال / Open to Relocate", // Yes, No, Domestic Only
    val travelPreference: String = "حتى 25% / Up to 25%", // None, Up to 25%, Up to 50%, Frequent
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "experiences")
data class ExperienceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val company: String,
    val jobTitle: String,
    val country: String = "",
    val city: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrent: Boolean = false,
    val responsibilities: String = "",
    val achievements: String = "", // newline separated bullet points
    val projectsExecuted: String = "",
    val toolsUsed: String = "",
    val softwareUsed: String = "",
    val teamSize: String = "",
    val budgetManaged: String = "",
    val branchesCount: String = "",
    val clientsCount: String = "",
    val kpisAchieved: String = "",
    val resultsImpact: String = "",
    val awardsReceived: String = "",
    val orderIndex: Int = 0
)

@Entity(tableName = "educations")
data class EducationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val degree: String, // بكالوريوس / ماجستير / دكتوراه / دبلوم / دراسات عليا
    val institution: String, // الجامعة أو المعهد
    val faculty: String = "", // الكلية
    val fieldOfStudy: String = "", // التخصص
    val startYear: String = "", // سنة البداية
    val graduationYear: String = "", // سنة التخرج
    val grade: String = "", // التقدير أو المعدل
    val studyStatus: String = "متخرج / Graduated", // متخرج / قيد الدراسة / متوقف
    val isPostgraduate: Boolean = false,
    val orderIndex: Int = 0
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val name: String,
    val category: String = "Technical Skills", // Technical Skills, Soft Skills, Management Skills, Industry Skills, Tools, Software, Platforms
    val proficiency: String = "Advanced", // Beginner, Intermediate, Advanced, Expert
    val isUserValidated: Boolean = true
)

@Entity(tableName = "certifications")
data class CertificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val name: String,
    val issuer: String = "",
    val issueDate: String = "",
    val expiryDate: String = "",
    val credentialId: String = "",
    val credentialUrl: String = ""
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val courseName: String,
    val provider: String = "",
    val instructor: String = "",
    val completionDate: String = "",
    val hoursCount: Int = 0,
    val hours: Int = 0,
    val skillsLearned: String = "",
    val acquiredSkills: String = ""
)

@Entity(tableName = "languages")
data class LanguageProficiencyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val languageName: String,
    val readingLevel: String = "C1", // A1, A2, B1, B2, C1, C2, Native
    val writingLevel: String = "C1",
    val speakingLevel: String = "C1",
    val listeningLevel: String = "C1",
    val overallLevel: String = "C1", // A1, A2, B1, B2, C1, C2, Native
    val proficiencyLevel: String = "C1"
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val title: String,
    val description: String = "",
    val role: String = "",
    val objective: String = "",
    val problemStatement: String = "",
    val userRole: String = "",
    val toolsUsed: String = "",
    val technologies: String = "",
    val resultsImpact: String = "",
    val projectUrl: String = ""
)

@Entity(tableName = "activities_awards")
data class ActivityAwardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val title: String,
    val type: String = "Award",
    val category: String = "Awards", // Awards, Honors, Volunteering, Professional Activities, Publications
    val organization: String = "",
    val date: String = "",
    val description: String = ""
)

@Entity(tableName = "score_history")
data class ScoreHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val dateFormatted: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val atsScore: Int = 0,
    val jobMatchScore: Int = 0,
    val profileReadinessScore: Int = 0
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val jobTitle: String,
    val companyName: String,
    val location: String = "",
    val salaryRange: String = "",
    val jobDescription: String = "",
    val status: String = "SAVED", // SAVED, APPLIED, SCREENING, INTERVIEW, OFFER, REJECTED
    val appliedDate: Long? = null,
    val followUpDate: Long? = null,
    val atsScore: Int = 0,
    val jobMatchScore: Int = 0,
    val matchedSkills: String = "", // comma-separated
    val partialSkills: String = "", // comma-separated
    val missingKeywords: String = "", // comma-separated
    val tailoredSummary: String = "",
    val tailoredCoverLetter: String = "",
    val notes: String = "",
    val interviewPrepJson: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
