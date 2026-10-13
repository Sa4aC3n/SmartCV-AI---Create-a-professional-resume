package com.example.data.importer

import com.example.BuildConfig
import com.example.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CvAiParserService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Parses raw CV text or an image (via Gemini Multimodal / OCR) into a comprehensive structured review model.
     */
    suspend fun parseResumeContent(
        extractionResult: ExtractionResult,
        fileName: String,
        fileSizeFormatted: String
    ): ParsedCvReviewModel = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback smart regex parser if API key is not configured
            return@withContext parseWithLocalHeuristics(extractionResult.text, fileName, fileSizeFormatted)
        }

        try {
            val responseJson = if (extractionResult.isImage && !extractionResult.imageBase64.isNullOrBlank()) {
                callGeminiMultimodalApi(apiKey, extractionResult.imageBase64, extractionResult.text)
            } else {
                callGeminiTextApi(apiKey, extractionResult.text)
            }

            parseJsonToReviewModel(responseJson, extractionResult.text, fileName, fileSizeFormatted)
        } catch (e: Exception) {
            // If AI call encounters network or parse error, fallback safely to local heuristics
            parseWithLocalHeuristics(extractionResult.text, fileName, fileSizeFormatted)
        }
    }

    private fun callGeminiTextApi(apiKey: String, textContent: String): JSONObject {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val prompt = """
            You are an advanced, world-class Resume and CV Parser AI specializing in multi-lingual (Arabic, English, mixed) resumes of any layout (single/multi-column, tables, freeform).
            Extract and structure every single detail from the following resume text.
            Do NOT hallucinate or assume values that aren't mentioned. Extract all data faithfully.
            
            RESUME CONTENT:
            $textContent

            Respond ONLY with a valid JSON object matching this schema:
            {
              "detectedLanguage": "ar" or "en" or "mixed",
              "fullName": "Candidate full name in primary language",
              "fullNameEn": "Full name in English if available or transliterated",
              "headline": "Current title / Professional Headline / Target role",
              "email": "Email address",
              "phone": "Phone / Mobile number",
              "country": "Country",
              "city": "City",
              "addressLocation": "Full address or location string",
              "linkedinUrl": "LinkedIn profile link or handle",
              "githubUrl": "GitHub link",
              "portfolioUrl": "Portfolio/Website link",
              "summary": "Professional Summary / Career Objective / About Me paragraph",
              "experiences": [
                {
                  "company": "Company Name",
                  "jobTitle": "Job Title / Role",
                  "location": "City, Country or Remote",
                  "startDate": "Start date e.g. 2021-03 or Mar 2021 or 2020",
                  "endDate": "End date e.g. 2023-05 or Present",
                  "isCurrent": true/false,
                  "responsibilities": "Main duties summary",
                  "achievements": "Bullet points separated by newline with metrics and impact"
                }
              ],
              "educations": [
                {
                  "degree": "Degree e.g. Bachelor / Master / PhD / Diploma",
                  "institution": "University / College / Institute",
                  "faculty": "Faculty / School",
                  "fieldOfStudy": "Major / Field of study",
                  "graduationYear": "Year or date of graduation e.g. 2022",
                  "grade": "GPA / Grade / Honors if present"
                }
              ],
              "skills": [
                {
                  "name": "Skill name",
                  "category": "Technical Skills" or "Soft Skills" or "Tools" or "Management Skills"
                }
              ],
              "certifications": [
                {
                  "name": "Certificate Name",
                  "issuer": "Issuing Organization",
                  "issueDate": "Date obtained",
                  "credentialUrl": "Credential link or ID if present"
                }
              ],
              "courses": [
                {
                  "courseName": "Course Name",
                  "provider": "Training Institute / Platform",
                  "completionDate": "Date"
                }
              ],
              "languages": [
                {
                  "languageName": "Language e.g. Arabic, English, French",
                  "overallLevel": "Native" or "C2" or "C1" or "B2" or "B1" or "Fluent" or "Intermediate"
                }
              ],
              "projects": [
                {
                  "title": "Project Title",
                  "description": "Project Description and results",
                  "technologies": "Tools / Tech stack used"
                }
              ],
              "activitiesAwards": [
                {
                  "title": "Award / Volunteer / Activity Name",
                  "organization": "Issuer / Host",
                  "year": "Year"
                }
              ],
              "reviewWarnings": [
                "Any field that was ambiguous, low quality, or requires user confirmation e.g. 'Please verify start date for TechCorp'"
              ]
            }
        """.trimIndent()

        val requestJson = JSONObject().apply {
            val contentsArr = JSONArray().apply {
                val partObj = JSONObject().apply { put("text", prompt) }
                val partsArr = JSONArray().put(partObj)
                val contentObj = JSONObject().apply { put("parts", partsArr) }
                put(contentObj)
            }
            put("contents", contentsArr)
        }

        val request = Request.Builder()
            .url(url)
            .post(requestJson.toString().toRequestBody(mediaType))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string() ?: ""
        return extractJsonFromResponse(body)
    }

    private fun callGeminiMultimodalApi(apiKey: String, imageBase64: String, extraText: String): JSONObject {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val prompt = """
            You are an expert Optical Character Recognition (OCR) and Resume Extraction Engine.
            Read and transcribe this resume image accurately, handling all columns, Arabic/English mixed scripts, and layout structures.
            Extract all personal information, summary, experiences, educations, skills, certifications, languages, and projects.
            
            ${if (extraText.isNotBlank()) "Additional raw text found in file:\n$extraText" else ""}
            
            Respond ONLY with a valid JSON object matching the resume schema (detectedLanguage, fullName, fullNameEn, headline, email, phone, country, city, addressLocation, linkedinUrl, githubUrl, portfolioUrl, summary, experiences, educations, skills, certifications, courses, languages, projects, activitiesAwards, reviewWarnings).
        """.trimIndent()

        val requestJson = JSONObject().apply {
            val contentsArr = JSONArray().apply {
                val partsArr = JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                    put(JSONObject().apply {
                        val inlineData = JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", imageBase64)
                        }
                        put("inline_data", inlineData)
                    })
                }
                put(JSONObject().apply { put("parts", partsArr) })
            }
            put("contents", contentsArr)
        }

        val request = Request.Builder()
            .url(url)
            .post(requestJson.toString().toRequestBody(mediaType))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string() ?: ""
        return extractJsonFromResponse(body)
    }

    private fun extractJsonFromResponse(responseBody: String): JSONObject {
        val jsonResp = JSONObject(responseBody)
        val candidates = jsonResp.optJSONArray("candidates") ?: return JSONObject()
        if (candidates.length() == 0) return JSONObject()
        val candidate = candidates.getJSONObject(0)
        val content = candidate.optJSONObject("content") ?: return JSONObject()
        val parts = content.optJSONArray("parts") ?: return JSONObject()
        if (parts.length() == 0) return JSONObject()
        val text = parts.getJSONObject(0).optString("text", "")

        val cleaned = text
            .replace(Regex("```json", RegexOption.IGNORE_CASE), "")
            .replace("```", "")
            .trim()

        val firstBrace = cleaned.indexOf('{')
        val lastBrace = cleaned.lastIndexOf('}')
        if (firstBrace != -1 && lastBrace > firstBrace) {
            val jsonSub = cleaned.substring(firstBrace, lastBrace + 1)
            return JSONObject(jsonSub)
        }
        return JSONObject(cleaned)
    }

    private fun parseJsonToReviewModel(
        json: JSONObject,
        rawText: String,
        fileName: String,
        fileSizeFormatted: String
    ): ParsedCvReviewModel {
        val model = ParsedCvReviewModel(
            rawExtractedText = rawText,
            fileName = fileName,
            fileSizeFormatted = fileSizeFormatted,
            detectedLanguage = json.optString("detectedLanguage", "ar"),
            fullName = json.optString("fullName", ""),
            fullNameEn = json.optString("fullNameEn", ""),
            headline = json.optString("headline", ""),
            email = json.optString("email", ""),
            phone = json.optString("phone", ""),
            country = json.optString("country", ""),
            city = json.optString("city", ""),
            addressLocation = json.optString("addressLocation", ""),
            linkedinUrl = json.optString("linkedinUrl", ""),
            githubUrl = json.optString("githubUrl", ""),
            portfolioUrl = json.optString("portfolioUrl", ""),
            summary = json.optString("summary", "")
        )

        // Experiences
        val expArr = json.optJSONArray("experiences")
        if (expArr != null) {
            for (i in 0 until expArr.length()) {
                val item = expArr.getJSONObject(i)
                model.experiences.add(
                    ExperienceEntity(
                        profileId = 1L,
                        company = item.optString("company", ""),
                        jobTitle = item.optString("jobTitle", ""),
                        location = item.optString("location", ""),
                        startDate = item.optString("startDate", ""),
                        endDate = item.optString("endDate", ""),
                        isCurrent = item.optBoolean("isCurrent", false),
                        responsibilities = item.optString("responsibilities", ""),
                        achievements = item.optString("achievements", ""),
                        orderIndex = i
                    )
                )
            }
        }

        // Educations
        val eduArr = json.optJSONArray("educations")
        if (eduArr != null) {
            for (i in 0 until eduArr.length()) {
                val item = eduArr.getJSONObject(i)
                model.educations.add(
                    EducationEntity(
                        profileId = 1L,
                        degree = item.optString("degree", ""),
                        institution = item.optString("institution", ""),
                        faculty = item.optString("faculty", ""),
                        fieldOfStudy = item.optString("fieldOfStudy", ""),
                        graduationYear = item.optString("graduationYear", ""),
                        grade = item.optString("grade", ""),
                        orderIndex = i
                    )
                )
            }
        }

        // Skills
        val skillArr = json.optJSONArray("skills")
        if (skillArr != null) {
            for (i in 0 until skillArr.length()) {
                val item = skillArr.optJSONObject(i)
                if (item != null) {
                    val sName = item.optString("name", "")
                    if (sName.isNotBlank()) {
                        model.skills.add(
                            SkillEntity(
                                profileId = 1L,
                                name = sName,
                                category = item.optString("category", "Technical Skills"),
                                proficiency = "Advanced"
                            )
                        )
                    }
                } else {
                    val sName = skillArr.optString(i, "")
                    if (sName.isNotBlank()) {
                        model.skills.add(SkillEntity(profileId = 1L, name = sName))
                    }
                }
            }
        }

        // Certifications
        val certArr = json.optJSONArray("certifications")
        if (certArr != null) {
            for (i in 0 until certArr.length()) {
                val item = certArr.getJSONObject(i)
                model.certifications.add(
                    CertificationEntity(
                        profileId = 1L,
                        name = item.optString("name", ""),
                        issuer = item.optString("issuer", ""),
                        issueDate = item.optString("issueDate", ""),
                        credentialUrl = item.optString("credentialUrl", "")
                    )
                )
            }
        }

        // Courses
        val crsArr = json.optJSONArray("courses")
        if (crsArr != null) {
            for (i in 0 until crsArr.length()) {
                val item = crsArr.getJSONObject(i)
                model.courses.add(
                    CourseEntity(
                        profileId = 1L,
                        courseName = item.optString("courseName", ""),
                        provider = item.optString("provider", ""),
                        completionDate = item.optString("completionDate", "")
                    )
                )
            }
        }

        // Languages
        val langArr = json.optJSONArray("languages")
        if (langArr != null) {
            for (i in 0 until langArr.length()) {
                val item = langArr.getJSONObject(i)
                model.languages.add(
                    LanguageProficiencyEntity(
                        profileId = 1L,
                        languageName = item.optString("languageName", ""),
                        overallLevel = item.optString("overallLevel", "C1")
                    )
                )
            }
        }

        // Projects
        val prjArr = json.optJSONArray("projects")
        if (prjArr != null) {
            for (i in 0 until prjArr.length()) {
                val item = prjArr.getJSONObject(i)
                model.projects.add(
                    ProjectEntity(
                        profileId = 1L,
                        title = item.optString("title", ""),
                        description = item.optString("description", ""),
                        technologies = item.optString("technologies", "")
                    )
                )
            }
        }

        // Activities & Awards
        val awdArr = json.optJSONArray("activitiesAwards")
        if (awdArr != null) {
            for (i in 0 until awdArr.length()) {
                val item = awdArr.getJSONObject(i)
                model.activitiesAwards.add(
                    ActivityAwardEntity(
                        profileId = 1L,
                        title = item.optString("title", ""),
                        organization = item.optString("organization", ""),
                        date = item.optString("year", "")
                    )
                )
            }
        }

        // Warnings / Review recommendations
        val warnings = mutableListOf<String>()
        val warnArr = json.optJSONArray("reviewWarnings")
        if (warnArr != null) {
            for (i in 0 until warnArr.length()) {
                warnings.add(warnArr.getString(i))
            }
        }
        
        // Auto-generate quality warnings if key items missing
        if (model.phone.isBlank()) warnings.add("⚠️ لم يتم العثور على رقم هاتف واضح في المستند")
        if (model.email.isBlank()) warnings.add("⚠️ لم يتم العثور على بريد إلكتروني")
        if (model.experiences.isEmpty()) warnings.add("⚠️ لم يتم رصد خبرات عمل واضحة، يمكنك إضافتها يدوياً")

        return model.copy(
            extractedFactsCount = model.calculateTotalFacts(),
            reviewWarnings = warnings
        )
    }

    /**
     * Local Heuristics / Regex-based Fallback Parser for offline or fallback operation.
     */
    private fun parseWithLocalHeuristics(
        rawText: String,
        fileName: String,
        fileSizeFormatted: String
    ): ParsedCvReviewModel {
        val model = ParsedCvReviewModel(
            rawExtractedText = rawText,
            fileName = fileName,
            fileSizeFormatted = fileSizeFormatted
        )

        // Email extraction
        val emailMatch = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}").find(rawText)
        model.email = emailMatch?.value ?: ""

        // Phone extraction
        val phoneMatch = Regex("(?:\\+?\\d{1,3}[- ]?)?\\(?\\d{2,4}\\)?[- ]?\\d{3,4}[- ]?\\d{3,4}").find(rawText)
        model.phone = phoneMatch?.value ?: ""

        // LinkedIn extraction
        val linkedinMatch = Regex("(?:https?:\\/\\/)?(?:www\\.)?linkedin\\.com\\/in\\/[a-zA-Z0-9_-]+").find(rawText)
        model.linkedinUrl = linkedinMatch?.value ?: ""

        // GitHub extraction
        val githubMatch = Regex("(?:https?:\\/\\/)?(?:www\\.)?github\\.com\\/[a-zA-Z0-9_-]+").find(rawText)
        model.githubUrl = githubMatch?.value ?: ""

        // Lines analysis for Name & Headline
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isNotEmpty()) {
            model.fullName = lines[0].take(50)
            if (lines.size > 1 && !lines[1].contains("@") && lines[1].length < 60) {
                model.headline = lines[1]
            }
        }

        // Detect common skill keywords
        val commonSkills = listOf(
            "Kotlin", "Java", "Android", "Jetpack Compose", "Coroutines", "Room", "Git", "Clean Architecture",
            "MVVM", "CI/CD", "Swift", "Flutter", "Python", "JavaScript", "React", "Node.js", "SQL",
            "Project Management", "Leadership", "Communication", "Problem Solving", "Agile", "Scrum",
            "إدارة المشاريع", "التواصل الفعال", "حل المشكلات", "القيادة", "التخطيط الاستراتيجي"
        )
        for (s in commonSkills) {
            if (rawText.contains(s, ignoreCase = true)) {
                val cat = if (s in listOf("Communication", "Problem Solving", "Leadership", "التواصل الفعال", "القيادة", "حل المشكلات")) "Soft Skills" else "Technical Skills"
                model.skills.add(SkillEntity(profileId = 1L, name = s, category = cat))
            }
        }

        // Summary extract attempt
        val summaryIndex = lines.indexOfFirst { it.contains("Summary", true) || it.contains("ملخص", true) || it.contains("About", true) }
        if (summaryIndex != -1 && summaryIndex + 1 < lines.size) {
            model.summary = lines.subList(summaryIndex + 1, (summaryIndex + 4).coerceAtMost(lines.size)).joinToString(" ")
        }

        val warnings = mutableListOf<String>()
        warnings.add("تم استخراج البيانات محلياً. يرجى مراجعة وتأكيد الحقول قبل الحفظ.")
        if (model.email.isBlank()) warnings.add("⚠️ لم يتم العثور على بريد إلكتروني")
        if (model.phone.isBlank()) warnings.add("⚠️ لم يتم العثور على رقم هاتف")

        return model.copy(
            extractedFactsCount = model.calculateTotalFacts(),
            reviewWarnings = warnings
        )
    }
}
