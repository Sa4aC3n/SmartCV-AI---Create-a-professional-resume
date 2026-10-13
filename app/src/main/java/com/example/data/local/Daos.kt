package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM candidate_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<CandidateProfileEntity?>

    @Query("SELECT * FROM candidate_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileDirect(): CandidateProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: CandidateProfileEntity)

    // Experiences
    @Query("SELECT * FROM experiences WHERE profileId = 1 ORDER BY orderIndex ASC, id DESC")
    fun getExperiences(): Flow<List<ExperienceEntity>>

    @Query("SELECT * FROM experiences WHERE profileId = 1 ORDER BY orderIndex ASC, id DESC")
    suspend fun getExperiencesDirect(): List<ExperienceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperience(experience: ExperienceEntity): Long

    @Update
    suspend fun updateExperience(experience: ExperienceEntity)

    @Query("DELETE FROM experiences WHERE id = :id")
    suspend fun deleteExperienceById(id: Long)

    // Educations
    @Query("SELECT * FROM educations WHERE profileId = 1 ORDER BY orderIndex ASC, id DESC")
    fun getEducations(): Flow<List<EducationEntity>>

    @Query("SELECT * FROM educations WHERE profileId = 1 ORDER BY orderIndex ASC, id DESC")
    suspend fun getEducationsDirect(): List<EducationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEducation(education: EducationEntity): Long

    @Update
    suspend fun updateEducation(education: EducationEntity)

    @Query("DELETE FROM educations WHERE id = :id")
    suspend fun deleteEducationById(id: Long)

    // Skills
    @Query("SELECT * FROM skills WHERE profileId = 1 ORDER BY category ASC, name ASC")
    fun getSkills(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills WHERE profileId = 1 ORDER BY category ASC, name ASC")
    suspend fun getSkillsDirect(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity): Long

    @Query("DELETE FROM skills WHERE id = :id")
    suspend fun deleteSkillById(id: Long)

    @Query("DELETE FROM skills WHERE profileId = 1")
    suspend fun clearSkills()

    // Projects
    @Query("SELECT * FROM projects WHERE profileId = 1 ORDER BY id DESC")
    fun getProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE profileId = 1 ORDER BY id DESC")
    suspend fun getProjectsDirect(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    // Certifications
    @Query("SELECT * FROM certifications WHERE profileId = 1 ORDER BY id DESC")
    fun getCertifications(): Flow<List<CertificationEntity>>

    @Query("SELECT * FROM certifications WHERE profileId = 1 ORDER BY id DESC")
    suspend fun getCertificationsDirect(): List<CertificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertification(cert: CertificationEntity): Long

    @Query("DELETE FROM certifications WHERE id = :id")
    suspend fun deleteCertificationById(id: Long)

    // Courses
    @Query("SELECT * FROM courses WHERE profileId = 1 ORDER BY id DESC")
    fun getCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE profileId = 1 ORDER BY id DESC")
    suspend fun getCoursesDirect(): List<CourseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteCourseById(id: Long)

    // Languages
    @Query("SELECT * FROM languages WHERE profileId = 1 ORDER BY id ASC")
    fun getLanguages(): Flow<List<LanguageProficiencyEntity>>

    @Query("SELECT * FROM languages WHERE profileId = 1 ORDER BY id ASC")
    suspend fun getLanguagesDirect(): List<LanguageProficiencyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLanguage(language: LanguageProficiencyEntity): Long

    @Query("DELETE FROM languages WHERE id = :id")
    suspend fun deleteLanguageById(id: Long)

    // Activities & Awards
    @Query("SELECT * FROM activities_awards WHERE profileId = 1 ORDER BY id DESC")
    fun getActivitiesAwards(): Flow<List<ActivityAwardEntity>>

    @Query("SELECT * FROM activities_awards WHERE profileId = 1 ORDER BY id DESC")
    suspend fun getActivitiesAwardsDirect(): List<ActivityAwardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityAward(activity: ActivityAwardEntity): Long

    @Query("DELETE FROM activities_awards WHERE id = :id")
    suspend fun deleteActivityAwardById(id: Long)

    // Clear all data (for privacy & reset)
    @Query("DELETE FROM candidate_profile")
    suspend fun clearProfile()
}

@Dao
interface ScoreHistoryDao {
    @Query("SELECT * FROM score_history ORDER BY timestamp DESC")
    fun getAllScoreHistory(): Flow<List<ScoreHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScoreHistory(history: ScoreHistoryEntity): Long

    @Query("DELETE FROM score_history")
    suspend fun clearScoreHistory()
}

@Dao
interface JobApplicationDao {
    @Query("SELECT * FROM job_applications ORDER BY updatedAt DESC")
    fun getAllApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE id = :id LIMIT 1")
    suspend fun getApplicationById(id: Long): JobApplicationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(app: JobApplicationEntity): Long

    @Update
    suspend fun updateApplication(app: JobApplicationEntity)

    @Query("DELETE FROM job_applications WHERE id = :id")
    suspend fun deleteApplicationById(id: Long)

    @Query("UPDATE job_applications SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long = System.currentTimeMillis())
}
