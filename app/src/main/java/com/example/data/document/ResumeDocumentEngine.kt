package com.example.data.document

import com.example.data.model.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * Resume Document Engine
 * Generates ATS Plain Text, HTML5, Word DOCX XML, and JSON resumes across 10 specialized industry templates.
 */
object ResumeDocumentEngine {

    fun generateDocument(
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        template: ResumeTemplate,
        format: ExportFormat,
        language: String
    ): String {
        return when (format) {
            ExportFormat.TXT -> generatePlainTextAts(profile, targetJob, template, language)
            ExportFormat.HTML -> generateHtmlResume(profile, targetJob, companyName, template, language)
            ExportFormat.DOCX -> generateDocxXml(profile, targetJob, template, language)
            ExportFormat.JSON -> generateStructuredJson(profile, targetJob, companyName, language)
            ExportFormat.PDF, ExportFormat.JPG, ExportFormat.PNG -> generateHtmlResume(profile, targetJob, companyName, template, language) // Printable HTML for preview engine
        }
    }

    private fun generatePlainTextAts(
        profile: CandidateProfileFull,
        targetJob: String,
        template: ResumeTemplate,
        language: String
    ): String {
        val isAr = language == "ar"
        val name = if (isAr) profile.profile.fullName.ifBlank { "الاسم الكامل" }
                   else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
        val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (isAr) "المسمى المهني" else "Professional Title" } }
        val email = profile.profile.email.ifBlank { "contact@email.com" }
        val phone = profile.profile.phone.ifBlank { "+966 50 000 0000" }
        val location = if (profile.profile.city.isNotBlank()) "${profile.profile.city}, ${profile.profile.country}" else profile.profile.location
        val linkedin = profile.profile.linkedinUrl

        val sb = StringBuilder()
        sb.append("================================================================================\n")
        sb.append("${name.uppercase()}\n")
        sb.append("$title | ATS Optimized Profile\n")
        sb.append("$email | $phone | $location\n")
        if (linkedin.isNotBlank()) sb.append("LinkedIn: $linkedin\n")
        sb.append("================================================================================\n\n")

        // SUMMARY
        sb.append(if (isAr) "【 الملخص المهني / PROFESSIONAL SUMMARY 】\n" else "PROFESSIONAL SUMMARY\n--------------------\n")
        sb.append("${profile.profile.summary.ifBlank { if (isAr) "محترف متمرس في تحقيق نتائج استثنائية." else "Results-oriented professional with a strong track record." }}\n\n")

        // SKILLS
        sb.append(if (isAr) "【 المهارات والكفاءات / CORE COMPETENCIES 】\n" else "CORE SKILLS & COMPETENCIES\n--------------------------\n")
        val groupedSkills = profile.skills.groupBy { it.category }
        if (groupedSkills.isNotEmpty()) {
            groupedSkills.forEach { (cat, list) ->
                sb.append("• $cat: ${list.joinToString(", ") { it.name }}\n")
            }
        } else {
            sb.append("• Technical & Soft Skills: Problem Solving, Team Collaboration, Agile\n")
        }
        sb.append("\n")

        // EXPERIENCE
        sb.append(if (isAr) "【 الخبرات المهنية / PROFESSIONAL EXPERIENCE 】\n" else "PROFESSIONAL EXPERIENCE\n-----------------------\n")
        if (profile.experiences.isNotEmpty()) {
            profile.experiences.forEach { exp ->
                val end = if (exp.isCurrent) (if (isAr) "حتى الآن" else "Present") else exp.endDate
                sb.append("${exp.jobTitle.uppercase()} | ${exp.company}\n")
                sb.append("${exp.startDate} - $end | ${exp.location.ifBlank { location }}\n")
                exp.achievements.lines().filter { it.isNotBlank() }.forEach { line ->
                    sb.append("• ${line.removePrefix("-").removePrefix("•").trim()}\n")
                }
                sb.append("\n")
            }
        }

        // EDUCATION
        sb.append(if (isAr) "【 التعليم والمؤهلات الأكاديمية / EDUCATION 】\n" else "EDUCATION\n---------\n")
        if (profile.educations.isNotEmpty()) {
            profile.educations.forEach { edu ->
                val faculty = if (edu.faculty.isNotBlank()) " - ${edu.faculty}" else ""
                val year = if (edu.graduationYear.isNotBlank()) " (${edu.graduationYear})" else ""
                val gpa = if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""
                sb.append("• ${edu.degree} in ${edu.fieldOfStudy}$faculty, ${edu.institution}$year$gpa\n")
            }
            sb.append("\n")
        }

        // CERTIFICATIONS
        if (profile.certifications.isNotEmpty()) {
            sb.append(if (isAr) "【 الشهادات والاعتمادات المهنية / CERTIFICATIONS 】\n" else "CERTIFICATIONS\n--------------\n")
            profile.certifications.forEach { cert ->
                val expStr = if (cert.expiryDate.isNotBlank()) " - Exp: ${cert.expiryDate}" else ""
                sb.append("• ${cert.name} - ${cert.issuer} (${cert.issueDate}$expStr)\n")
            }
            sb.append("\n")
        }

        // PROJECTS
        if (profile.projects.isNotEmpty()) {
            sb.append(if (isAr) "【 المشاريع البارزة / KEY PROJECTS 】\n" else "KEY PROJECTS\n------------\n")
            profile.projects.forEach { prj ->
                sb.append("• ${prj.title}: ${prj.description} [Tech: ${prj.technologies}]\n")
            }
            sb.append("\n")
        }

        // COURSES
        if (profile.courses.isNotEmpty()) {
            sb.append(if (isAr) "【 الدورات التدريبية / TRAINING & COURSES 】\n" else "TRAINING & COURSES\n------------------\n")
            profile.courses.forEach { course ->
                val hoursVal = if (course.hours > 0) course.hours else course.hoursCount
                val prov = course.provider.ifBlank { course.instructor }
                sb.append("• ${course.courseName} - $prov ($hoursVal hrs)\n")
            }
            sb.append("\n")
        }

        // LANGUAGES
        if (profile.languages.isNotEmpty()) {
            sb.append(if (isAr) "【 اللغات / LANGUAGES 】\n" else "LANGUAGES\n---------\n")
            profile.languages.forEach { lang ->
                sb.append("• ${lang.languageName}: ${lang.overallLevel} (${lang.speakingLevel})\n")
            }
        }

        return sb.toString()
    }

    private fun generateHtmlResume(
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        template: ResumeTemplate,
        language: String
    ): String {
        val isAr = language == "ar"
        val dir = if (isAr) "rtl" else "ltr"
        val font = if (isAr) "'Tajawal', 'Cairo', 'Segoe UI', sans-serif" else "'Inter', 'Roboto', 'Helvetica Neue', sans-serif"
        val name = if (isAr) profile.profile.fullName.ifBlank { "الاسم الكامل" }
                   else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
        val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (isAr) "المسمى المهني" else "Professional Title" } }

        // Color palette based on template
        val (primaryColor, accentColor, bgHeader) = when (template) {
            ResumeTemplate.STRICT_ATS -> Triple("#1E293B", "#475569", "#F8FAFC")
            ResumeTemplate.MODERN_PROFESSIONAL -> Triple("#4F46E5", "#06B6D4", "#EEF2FF")
            ResumeTemplate.EXECUTIVE_LEADERSHIP -> Triple("#0F172A", "#B45309", "#F8FAFC")
            ResumeTemplate.TECHNICAL_DEV -> Triple("#0284C7", "#10B981", "#F0F9FF")
            ResumeTemplate.ACADEMIC_RESEARCH -> Triple("#1E3A8A", "#64748B", "#F1F5F9")
            ResumeTemplate.FRESH_GRADUATE -> Triple("#0D9488", "#6366F1", "#F0FDFA")
            ResumeTemplate.SALES_MARKETING -> Triple("#E11D48", "#F59E0B", "#FFF1F2")
            ResumeTemplate.FINANCE_BANKING -> Triple("#15803D", "#0F172A", "#F0FDF4")
            ResumeTemplate.HEALTHCARE -> Triple("#0284C7", "#059669", "#F0F9FF")
            ResumeTemplate.HR_TALENT -> Triple("#7C3AED", "#DB2777", "#F5F3FF")
        }

        return """
<!DOCTYPE html>
<html lang="$language" dir="$dir">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>$name - $title</title>
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700;800&family=Inter:wght@400;500;600;700;800&family=Tajawal:wght@400;500;700;800&display=swap');
        
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
            font-family: $font;
            color: #1E293B;
            background-color: #FFFFFF;
            line-height: 1.6;
            padding: 40px;
            max-width: 850px;
            margin: 0 auto;
        }
        
        .header-card {
            border-bottom: 2px solid $primaryColor;
            padding-bottom: 20px;
            margin-bottom: 24px;
        }
        .candidate-name {
            font-size: 28px;
            font-weight: 800;
            color: $primaryColor;
            letter-spacing: -0.5px;
            margin-bottom: 4px;
        }
        .candidate-title {
            font-size: 18px;
            font-weight: 600;
            color: $accentColor;
            margin-bottom: 12px;
        }
        .contact-bar {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
            font-size: 13px;
            color: #475569;
        }
        .contact-item {
            display: inline-flex;
            align-items: center;
        }
        
        .section-title {
            font-size: 16px;
            font-weight: 700;
            color: $primaryColor;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            border-bottom: 1.5px solid #E2E8F0;
            padding-bottom: 6px;
            margin-top: 22px;
            margin-bottom: 12px;
        }
        
        .summary-text {
            font-size: 14px;
            color: #334155;
            text-align: justify;
        }
        
        .experience-item, .education-item, .project-item {
            margin-bottom: 16px;
        }
        .item-header {
            display: flex;
            justify-content: space-between;
            align-items: baseline;
            margin-bottom: 2px;
        }
        .item-title {
            font-size: 15px;
            font-weight: 700;
            color: #0F172A;
        }
        .item-company {
            font-size: 14px;
            font-weight: 600;
            color: $accentColor;
        }
        .item-date {
            font-size: 13px;
            color: #64748B;
            font-weight: 500;
        }
        .bullet-list {
            list-style-type: none;
            padding: 0;
            margin-top: 6px;
        }
        .bullet-list li {
            font-size: 13.5px;
            color: #334155;
            margin-bottom: 4px;
            position: relative;
            padding-${if (isAr) "right" else "left"}: 16px;
        }
        .bullet-list li::before {
            content: "•";
            position: absolute;
            ${if (isAr) "right: 0;" else "left: 0;"}
            color: $primaryColor;
            font-weight: bold;
        }
        
        .skills-grid {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }
        .skill-tag {
            background-color: $bgHeader;
            color: $primaryColor;
            border: 1px solid #CBD5E1;
            padding: 4px 10px;
            border-radius: 6px;
            font-size: 12.5px;
            font-weight: 600;
        }
        
        @media print {
            body { padding: 0; max-width: 100%; }
            .header-card { margin-bottom: 16px; }
            .section-title { margin-top: 16px; }
        }
    </style>
</head>
<body>
    <div class="header-card">
        <h1 class="candidate-name">$name</h1>
        <div class="candidate-title">$title</div>
        <div class="contact-bar">
            <span class="contact-item">📧 ${profile.profile.email}</span>
            <span class="contact-item">📱 ${profile.profile.phone}</span>
            <span class="contact-item">📍 ${if (profile.profile.city.isNotBlank()) "${profile.profile.city}, ${profile.profile.country}" else profile.profile.location}</span>
            ${if (profile.profile.linkedinUrl.isNotBlank()) "<span class=\"contact-item\">🔗 ${profile.profile.linkedinUrl}</span>" else ""}
        </div>
    </div>
    
    <div class="section-title">${if (isAr) "النبذة المهنية" else "Professional Summary"}</div>
    <p class="summary-text">${profile.profile.summary.ifBlank { if (isAr) "محترف متمرس في تحقيق نتائج استثنائية وحلول برمجية متكاملة." else "Experienced professional committed to delivering impactful, scalable solutions." }}</p>
    
    <div class="section-title">${if (isAr) "المهارات والقدرات التقنية" else "Core Competencies"}</div>
    <div class="skills-grid">
        ${profile.skills.joinToString("") { "<span class=\"skill-tag\">${it.name}</span>" }}
    </div>
    
    <div class="section-title">${if (isAr) "الخبرات المهنية" else "Professional Experience"}</div>
    ${profile.experiences.joinToString("") { exp ->
        val end = if (exp.isCurrent) (if (isAr) "حتى الآن" else "Present") else exp.endDate
        """
        <div class="experience-item">
            <div class="item-header">
                <div>
                    <span class="item-title">${exp.jobTitle}</span> — <span class="item-company">${exp.company}</span>
                </div>
                <span class="item-date">${exp.startDate} – $end</span>
            </div>
            <ul class="bullet-list">
                ${exp.achievements.lines().filter { it.isNotBlank() }.joinToString("") { "<li>${it.removePrefix("-").removePrefix("•").trim()}</li>" }}
            </ul>
        </div>
        """
    }}
    
    <div class="section-title">${if (isAr) "التعليم والشهادات الأكاديمية" else "Education"}</div>
    ${profile.educations.joinToString("") { edu ->
        """
        <div class="education-item">
            <div class="item-header">
                <span class="item-title">${edu.degree} in ${edu.fieldOfStudy}</span>
                <span class="item-date">${edu.graduationYear}</span>
            </div>
            <div class="item-company">${edu.institution} ${if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""}</div>
        </div>
        """
    }}
    
    ${if (profile.certifications.isNotEmpty()) """
    <div class="section-title">${if (isAr) "الشهادات والاعتمادات المهنية" else "Certifications"}</div>
    <div class="skills-grid">
        ${profile.certifications.joinToString("") { "<span class=\"skill-tag\">📜 ${it.name} (${it.issuer})</span>" }}
    </div>
    """ else ""}
</body>
</html>
        """.trimIndent()
    }

    private fun generateDocxXml(
        profile: CandidateProfileFull,
        targetJob: String,
        template: ResumeTemplate,
        language: String
    ): String {
        // Generates an OpenXML WordprocessingML compatible structure
        val isAr = language == "ar"
        val name = if (isAr) profile.profile.fullName else profile.profile.fullNameEn.ifBlank { profile.profile.fullName }
        return """
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
    <w:body>
        <w:p>
            <w:pPr><w:jc w:val="center"/></w:pPr>
            <w:r><w:rPr><w:b/><w:sz w:val="36"/></w:rPr><w:t>$name</w:t></w:r>
        </w:p>
        <w:p>
            <w:pPr><w:jc w:val="center"/></w:pPr>
            <w:r><w:rPr><w:i/><w:sz w:val="24"/></w:rPr><w:t>$targetJob</w:t></w:r>
        </w:p>
        <w:p>
            <w:r><w:rPr><w:b/><w:sz w:val="26"/></w:rPr><w:t>SUMMARY</w:t></w:r>
        </w:p>
        <w:p><w:r><w:t>${profile.profile.summary}</w:t></w:r></w:p>
    </w:body>
</w:document>
        """.trimIndent()
    }

    private fun generateStructuredJson(
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        language: String
    ): String {
        val root = JSONObject().apply {
            put("candidateName", profile.profile.fullName)
            put("candidateNameEn", profile.profile.fullNameEn)
            put("targetJob", targetJob)
            put("companyName", companyName)
            put("headline", profile.profile.headline)
            put("email", profile.profile.email)
            put("phone", profile.profile.phone)
            put("location", profile.profile.location)
            put("summary", profile.profile.summary)

            val expArr = JSONArray()
            profile.experiences.forEach {
                expArr.put(JSONObject().apply {
                    put("jobTitle", it.jobTitle)
                    put("company", it.company)
                    put("startDate", it.startDate)
                    put("endDate", it.endDate)
                    put("achievements", it.achievements)
                })
            }
            put("experiences", expArr)

            val skillArr = JSONArray()
            profile.skills.forEach { skillArr.put(it.name) }
            put("skills", skillArr)

            val eduArr = JSONArray()
            profile.educations.forEach {
                eduArr.put(JSONObject().apply {
                    put("degree", it.degree)
                    put("fieldOfStudy", it.fieldOfStudy)
                    put("institution", it.institution)
                    put("graduationYear", it.graduationYear)
                })
            }
            put("education", eduArr)
        }
        return root.toString(2)
    }
}
