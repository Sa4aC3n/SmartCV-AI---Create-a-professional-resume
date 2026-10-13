package com.example.data.document

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExportedFileResult(
    val file: File,
    val uri: Uri,
    val fileName: String,
    val format: ExportFormat,
    val mimeType: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val exportTimestamp: Long = System.currentTimeMillis()
) {
    val formattedSize: String
        get() {
            return when {
                fileSizeBytes < 1024 -> "$fileSizeBytes B"
                fileSizeBytes < 1024 * 1024 -> "${fileSizeBytes / 1024} KB"
                else -> String.format(Locale.US, "%.1f MB", fileSizeBytes / (1024.0 * 1024.0))
            }
        }
}

object ResumeExportManager {

    /**
     * Sanitizes file names to be safe and clean across all operating systems and file managers.
     * e.g. "CV_Mohamed_Keshka.pdf"
     */
    fun buildSanitizedFileName(
        candidateName: String,
        targetJob: String,
        format: ExportFormat
    ): String {
        val cleanName = candidateName.trim()
            .replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
            .trim('_')
            .ifBlank { "Candidate" }

        val cleanJob = targetJob.trim()
            .replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
            .trim('_')

        val base = if (cleanJob.isNotBlank() && cleanJob.length <= 25) {
            "CV_${cleanName}_$cleanJob"
        } else {
            "CV_$cleanName"
        }

        return "$base.${format.extension}"
    }

    private fun getExportDir(context: Context): File {
        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }
        return exportDir
    }

    /**
     * Centralized export dispatcher matching the unified data and template model.
     */
    suspend fun exportResume(
        context: Context,
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        template: ResumeTemplate,
        format: ExportFormat,
        language: String
    ): Result<ExportedFileResult> = withContext(Dispatchers.IO) {
        try {
            val fileName = buildSanitizedFileName(
                candidateName = if (language == "ar") profile.profile.fullName.ifBlank { "Candidate" }
                                else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate" } },
                targetJob = targetJob,
                format = format
            )
            val exportDir = getExportDir(context)
            val targetFile = File(exportDir, fileName)
            if (targetFile.exists()) {
                targetFile.delete()
            }

            var pageCount = 1

            when (format) {
                ExportFormat.PDF -> {
                    pageCount = generatePdfFile(targetFile, profile, targetJob, companyName, template, language)
                }
                ExportFormat.DOCX -> {
                    generateDocxFile(targetFile, profile, targetJob, companyName, template, language)
                }
                ExportFormat.JPG -> {
                    generateImageFile(targetFile, profile, targetJob, companyName, template, language, Bitmap.CompressFormat.JPEG)
                }
                ExportFormat.PNG -> {
                    generateImageFile(targetFile, profile, targetJob, companyName, template, language, Bitmap.CompressFormat.PNG)
                }
                ExportFormat.HTML -> {
                    val htmlContent = ResumeDocumentEngine.generateDocument(profile, targetJob, companyName, template, format, language)
                    targetFile.writeText(htmlContent, StandardCharsets.UTF_8)
                }
                ExportFormat.TXT -> {
                    val txtContent = ResumeDocumentEngine.generateDocument(profile, targetJob, companyName, template, format, language)
                    targetFile.writeText(txtContent, StandardCharsets.UTF_8)
                }
                ExportFormat.JSON -> {
                    val jsonContent = ResumeDocumentEngine.generateDocument(profile, targetJob, companyName, template, format, language)
                    targetFile.writeText(jsonContent, StandardCharsets.UTF_8)
                }
            }

            val uri = try {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    targetFile
                )
            } catch (e: Exception) {
                Uri.fromFile(targetFile)
            }

            Result.success(
                ExportedFileResult(
                    file = targetFile,
                    uri = uri,
                    fileName = fileName,
                    format = format,
                    mimeType = format.mimeType,
                    fileSizeBytes = targetFile.length(),
                    pageCount = pageCount
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // =========================================================================
    // 1. PDF GENERATOR (High-Resolution Vector / Text Layout with A4 Standard)
    // =========================================================================
    private fun generatePdfFile(
        file: File,
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        template: ResumeTemplate,
        language: String
    ): Int {
        val isAr = language == "ar"
        val pageWidth = 595 // Standard A4 in points (72 DPI)
        val pageHeight = 842
        val margin = 36f // 0.5 inch margins
        val contentWidth = (pageWidth - (margin * 2)).toInt()

        val pdfDocument = PdfDocument()
        var currentPageNumber = 1

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Palette setup based on template
        val (primaryColor, accentColor, bgHeader) = getTemplateColors(template)

        val primaryPaint = Paint().apply {
            color = primaryColor
            isAntiAlias = true
        }
        val accentPaint = Paint().apply {
            color = accentColor
            isAntiAlias = true
        }

        var currentY = margin

        // --- Header Section ---
        // Header background banner
        val headerRect = RectF(0f, 0f, pageWidth.toFloat(), 110f)
        val headerBgPaint = Paint().apply {
            color = bgHeader
            style = Paint.Style.FILL
        }
        canvas.drawRect(headerRect, headerBgPaint)

        // Accent top bar
        val topBarPaint = Paint().apply {
            color = primaryColor
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 6f, topBarPaint)

        // Candidate Name
        val name = if (isAr) profile.profile.fullName.ifBlank { "الاسم الكامل" }
                   else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
        val namePaint = TextPaint().apply {
            color = primaryColor
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val nameLayout = createStaticLayout(name, namePaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, 20f)
        nameLayout.draw(canvas)
        canvas.restore()

        // Job Title
        val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (isAr) "المسمى المهني" else "Professional Title" } }
        val titlePaint = TextPaint().apply {
            color = accentColor
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val titleLayout = createStaticLayout(title, titlePaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, 46f)
        titleLayout.draw(canvas)
        canvas.restore()

        // Contact info line
        val email = profile.profile.email.ifBlank { "contact@email.com" }
        val phone = profile.profile.phone.ifBlank { "+966 50 000 0000" }
        val location = if (profile.profile.city.isNotBlank()) "${profile.profile.city}, ${profile.profile.country}" else profile.profile.location
        val contactLine = "$email   |   $phone   |   $location"
        val contactPaint = TextPaint().apply {
            color = Color.DKGRAY
            textSize = 9.5f
            isAntiAlias = true
        }
        val contactLayout = createStaticLayout(contactLine, contactPaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, 70f)
        contactLayout.draw(canvas)
        canvas.restore()

        currentY = 124f

        // Helper to check page break
        fun ensurePageSpace(requiredHeight: Float) {
            if (currentY + requiredHeight > pageHeight - margin) {
                pdfDocument.finishPage(page)
                currentPageNumber++
                val nextInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNumber).create()
                page = pdfDocument.startPage(nextInfo)
                canvas = page.canvas
                currentY = margin

                // Draw subtle header line on subsequent pages
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 4f, topBarPaint)
            }
        }

        fun drawSectionHeader(titleText: String) {
            ensurePageSpace(32f)
            val headerPaint = TextPaint().apply {
                color = primaryColor
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val layout = createStaticLayout(titleText.uppercase(), headerPaint, contentWidth, isAr)
            canvas.save()
            canvas.translate(margin, currentY)
            layout.draw(canvas)
            canvas.restore()
            currentY += layout.height + 4f

            // Underline
            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }
            canvas.drawLine(margin, currentY, pageWidth - margin, currentY, linePaint)
            // Small accent indicator
            val indicatorPaint = Paint().apply {
                color = accentColor
                strokeWidth = 2.5f
            }
            if (isAr) {
                canvas.drawLine(pageWidth - margin - 40f, currentY, pageWidth - margin, currentY, indicatorPaint)
            } else {
                canvas.drawLine(margin, currentY, margin + 40f, currentY, indicatorPaint)
            }
            currentY += 10f
        }

        // --- Summary Section ---
        val summary = profile.profile.summary.ifBlank {
            if (isAr) "محترف متمرس في تحقيق نتائج استثنائية وبناء حلول برمجية عالية الأداء."
            else "Results-oriented professional with a strong track record of driving impactful business solutions."
        }
        drawSectionHeader(if (isAr) "النبذة المهنية" else "Professional Summary")
        val summaryPaint = TextPaint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 9.5f
            isAntiAlias = true
        }
        val summaryLayout = createStaticLayout(summary, summaryPaint, contentWidth, isAr)
        ensurePageSpace(summaryLayout.height.toFloat() + 10f)
        canvas.save()
        canvas.translate(margin, currentY)
        summaryLayout.draw(canvas)
        canvas.restore()
        currentY += summaryLayout.height + 14f

        // --- Core Skills Section ---
        if (profile.skills.isNotEmpty()) {
            drawSectionHeader(if (isAr) "المهارات والكفاءات" else "Core Competencies")
            val skillsText = profile.skills.joinToString("   •   ") { it.name }
            val skillsPaint = TextPaint().apply {
                color = Color.rgb(30, 41, 59)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val skillsLayout = createStaticLayout(skillsText, skillsPaint, contentWidth, isAr)
            ensurePageSpace(skillsLayout.height.toFloat() + 10f)
            canvas.save()
            canvas.translate(margin, currentY)
            skillsLayout.draw(canvas)
            canvas.restore()
            currentY += skillsLayout.height + 14f
        }

        // --- Experience Section ---
        if (profile.experiences.isNotEmpty()) {
            drawSectionHeader(if (isAr) "الخبرات المهنية" else "Professional Experience")
            profile.experiences.forEach { exp ->
                val end = if (exp.isCurrent) (if (isAr) "حتى الآن" else "Present") else exp.endDate
                val expHeader = "${exp.jobTitle}  —  ${exp.company} (${exp.startDate} - $end)"

                val expHeaderPaint = TextPaint().apply {
                    color = Color.rgb(15, 23, 42)
                    textSize = 10f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val expHeaderLayout = createStaticLayout(expHeader, expHeaderPaint, contentWidth, isAr)
                ensurePageSpace(expHeaderLayout.height + 20f)
                canvas.save()
                canvas.translate(margin, currentY)
                expHeaderLayout.draw(canvas)
                canvas.restore()
                currentY += expHeaderLayout.height + 4f

                // Bullets
                val bulletPaint = TextPaint().apply {
                    color = Color.rgb(51, 65, 85)
                    textSize = 9f
                    isAntiAlias = true
                }
                exp.achievements.lines().filter { it.isNotBlank() }.forEach { line ->
                    val cleanBullet = "• ${line.removePrefix("-").removePrefix("•").trim()}"
                    val bLayout = createStaticLayout(cleanBullet, bulletPaint, contentWidth - 10, isAr)
                    ensurePageSpace(bLayout.height + 4f)
                    canvas.save()
                    canvas.translate(if (isAr) margin else margin + 10f, currentY)
                    bLayout.draw(canvas)
                    canvas.restore()
                    currentY += bLayout.height + 3f
                }
                currentY += 8f
            }
        }

        // --- Education Section ---
        if (profile.educations.isNotEmpty()) {
            drawSectionHeader(if (isAr) "التعليم والمؤهلات الأكاديمية" else "Education")
            profile.educations.forEach { edu ->
                val gpa = if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""
                val faculty = if (edu.faculty.isNotBlank()) " - ${edu.faculty}" else ""
                val eduTitle = "${edu.degree} in ${edu.fieldOfStudy}$faculty"
                val eduSub = "${edu.institution} (${edu.graduationYear})$gpa"

                val eduTitlePaint = TextPaint().apply {
                    color = Color.rgb(15, 23, 42)
                    textSize = 10f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val eduSubPaint = TextPaint().apply {
                    color = Color.DKGRAY
                    textSize = 9f
                    isAntiAlias = true
                }
                val tLayout = createStaticLayout(eduTitle, eduTitlePaint, contentWidth, isAr)
                val sLayout = createStaticLayout(eduSub, eduSubPaint, contentWidth, isAr)

                ensurePageSpace(tLayout.height + sLayout.height + 8f)
                canvas.save()
                canvas.translate(margin, currentY)
                tLayout.draw(canvas)
                canvas.restore()
                currentY += tLayout.height + 2f

                canvas.save()
                canvas.translate(margin, currentY)
                sLayout.draw(canvas)
                canvas.restore()
                currentY += sLayout.height + 8f
            }
        }

        // --- Certifications ---
        if (profile.certifications.isNotEmpty()) {
            drawSectionHeader(if (isAr) "الشهادات والاعتمادات" else "Certifications")
            val certText = profile.certifications.joinToString("\n") {
                val expStr = if (it.expiryDate.isNotBlank()) " - Exp: ${it.expiryDate}" else ""
                "• ${it.name} — ${it.issuer} (${it.issueDate}$expStr)"
            }
            val certPaint = TextPaint().apply {
                color = Color.rgb(51, 65, 85)
                textSize = 9f
                isAntiAlias = true
            }
            val certLayout = createStaticLayout(certText, certPaint, contentWidth, isAr)
            ensurePageSpace(certLayout.height + 10f)
            canvas.save()
            canvas.translate(margin, currentY)
            certLayout.draw(canvas)
            canvas.restore()
            currentY += certLayout.height + 10f
        }

        pdfDocument.finishPage(page)

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return currentPageNumber
    }

    // =========================================================================
    // 2. WORD .DOCX GENERATOR (OpenXML Compliant with Tables & Full RTL)
    // =========================================================================
    private fun generateDocxFile(
        file: File,
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        template: ResumeTemplate,
        language: String
    ) {
        val isAr = language == "ar"
        val name = if (isAr) profile.profile.fullName.ifBlank { "الاسم الكامل" }
                   else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
        val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (isAr) "المسمى المهني" else "Professional Title" } }
        val email = profile.profile.email.ifBlank { "contact@email.com" }
        val phone = profile.profile.phone.ifBlank { "+966 50 000 0000" }
        val location = if (profile.profile.city.isNotBlank()) "${profile.profile.city}, ${profile.profile.country}" else profile.profile.location

        val hexPrimary = getTemplateHexColor(template)

        val docxXml = buildString {
            append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
            append("<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">\n")
            append("<w:body>\n")

            // Title & Name
            append("<w:p>\n")
            append("<w:pPr><w:jc w:val=\"center\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
            append("<w:r><w:rPr><w:b/><w:sz w:val=\"36\"/><w:color w:val=\"$hexPrimary\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml(name)}</w:t></w:r>\n")
            append("</w:p>\n")

            // Subtitle
            append("<w:p>\n")
            append("<w:pPr><w:jc w:val=\"center\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
            append("<w:r><w:rPr><w:sz w:val=\"24\"/><w:color w:val=\"475569\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml(title)}</w:t></w:r>\n")
            append("</w:p>\n")

            // Contact
            append("<w:p>\n")
            append("<w:pPr><w:jc w:val=\"center\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
            append("<w:r><w:rPr><w:sz w:val=\"18\"/><w:color w:val=\"64748B\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml("$email  |  $phone  |  $location")}</w:t></w:r>\n")
            append("</w:p>\n")

            fun appendSection(secTitle: String) {
                append("<w:p>\n")
                append("<w:pPr><w:spacing w:before=\"240\" w:after=\"100\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
                append("<w:r><w:rPr><w:b/><w:sz w:val=\"24\"/><w:color w:val=\"$hexPrimary\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml(secTitle.uppercase())}</w:t></w:r>\n")
                append("</w:p>\n")
            }

            fun appendParagraph(text: String) {
                append("<w:p>\n")
                append("<w:pPr><w:spacing w:after=\"120\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
                append("<w:r><w:rPr><w:sz w:val=\"20\"/><w:color w:val=\"334155\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml(text)}</w:t></w:r>\n")
                append("</w:p>\n")
            }

            fun appendBullet(text: String) {
                append("<w:p>\n")
                append("<w:pPr><w:ind w:left=\"360\"/><w:spacing w:after=\"60\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
                append("<w:r><w:rPr><w:sz w:val=\"20\"/><w:color w:val=\"334155\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>• ${escapeXml(text)}</w:t></w:r>\n")
                append("</w:p>\n")
            }

            // Summary
            appendSection(if (isAr) "النبذة المهنية" else "Professional Summary")
            appendParagraph(profile.profile.summary.ifBlank {
                if (isAr) "محترف متمرس في تحقيق نتائج استثنائية وبناء حلول برمجية عالية الأداء."
                else "Results-oriented professional with a strong track record of driving impactful business solutions."
            })

            // Skills
            if (profile.skills.isNotEmpty()) {
                appendSection(if (isAr) "المهارات والكفاءات" else "Core Competencies")
                val skillsGrouped = profile.skills.groupBy { it.category }
                skillsGrouped.forEach { (cat, list) ->
                    appendParagraph("$cat: ${list.joinToString(", ") { it.name }}")
                }
            }

            // Experiences
            if (profile.experiences.isNotEmpty()) {
                appendSection(if (isAr) "الخبرات المهنية" else "Professional Experience")
                profile.experiences.forEach { exp ->
                    val end = if (exp.isCurrent) (if (isAr) "حتى الآن" else "Present") else exp.endDate
                    append("<w:p>\n")
                    append("<w:pPr><w:spacing w:before=\"140\" w:after=\"40\"/>${if (isAr) "<w:bidi/>" else ""}</w:pPr>\n")
                    append("<w:r><w:rPr><w:b/><w:sz w:val=\"21\"/><w:color w:val=\"0F172A\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml("${exp.jobTitle} — ${exp.company}")}</w:t></w:r>\n")
                    append("<w:r><w:rPr><w:i/><w:sz w:val=\"18\"/><w:color w:val=\"64748B\"/>${if (isAr) "<w:rtl/>" else ""}</w:rPr><w:t>${escapeXml(" (${exp.startDate} - $end)")}</w:t></w:r>\n")
                    append("</w:p>\n")

                    exp.achievements.lines().filter { it.isNotBlank() }.forEach { bullet ->
                        appendBullet(bullet.removePrefix("-").removePrefix("•").trim())
                    }
                }
            }

            // Education
            if (profile.educations.isNotEmpty()) {
                appendSection(if (isAr) "التعليم والمؤهلات الأكاديمية" else "Education")
                profile.educations.forEach { edu ->
                    val faculty = if (edu.faculty.isNotBlank()) " - ${edu.faculty}" else ""
                    val gpa = if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""
                    appendParagraph("${edu.degree} in ${edu.fieldOfStudy}$faculty — ${edu.institution} (${edu.graduationYear})$gpa")
                }
            }

            // Certifications
            if (profile.certifications.isNotEmpty()) {
                appendSection(if (isAr) "الشهادات والاعتمادات" else "Certifications")
                profile.certifications.forEach { cert ->
                    val expStr = if (cert.expiryDate.isNotBlank()) " - Exp: ${cert.expiryDate}" else ""
                    appendBullet("${cert.name} — ${cert.issuer} (${cert.issueDate}$expStr)")
                }
            }

            append("</w:body>\n")
            append("</w:document>\n")
        }

        // Package into standard .docx ZIP
        FileOutputStream(file).use { fos ->
            ZipOutputStream(fos).use { zos ->
                // 1. [Content_Types].xml
                zos.putNextEntry(ZipEntry("[Content_Types].xml"))
                zos.write("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
    <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
    <Default Extension="xml" ContentType="application/xml"/>
    <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>""".toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()

                // 2. _rels/.rels
                zos.putNextEntry(ZipEntry("_rels/.rels"))
                zos.write("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>""".toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()

                // 3. word/document.xml
                zos.putNextEntry(ZipEntry("word/document.xml"))
                zos.write(docxXml.toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
            }
        }
    }

    // =========================================================================
    // 3. HIGH-RESOLUTION JPG / PNG IMAGE GENERATOR (A4 Print Density)
    // =========================================================================
    private fun generateImageFile(
        file: File,
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        template: ResumeTemplate,
        language: String,
        compressFormat: Bitmap.CompressFormat
    ) {
        val isAr = language == "ar"
        val width = 1240 // High DPI A4
        val height = 1754
        val margin = 60f
        val contentWidth = (width - (margin * 2)).toInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw crisp white background
        canvas.drawColor(Color.WHITE)

        val (primaryColor, accentColor, bgHeader) = getTemplateColors(template)

        // Draw header background
        val headerPaint = Paint().apply {
            color = bgHeader
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 220f, headerPaint)

        // Top accent stripe
        val stripePaint = Paint().apply {
            color = primaryColor
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 12f, stripePaint)

        // Candidate Name
        val name = if (isAr) profile.profile.fullName.ifBlank { "الاسم الكامل" }
                   else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
        val namePaint = TextPaint().apply {
            color = primaryColor
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val nameLayout = createStaticLayout(name, namePaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, 40f)
        nameLayout.draw(canvas)
        canvas.restore()

        // Job Title
        val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (isAr) "المسمى المهني" else "Professional Title" } }
        val titlePaint = TextPaint().apply {
            color = accentColor
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val titleLayout = createStaticLayout(title, titlePaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, 95f)
        titleLayout.draw(canvas)
        canvas.restore()

        // Contact info line
        val email = profile.profile.email.ifBlank { "contact@email.com" }
        val phone = profile.profile.phone.ifBlank { "+966 50 000 0000" }
        val location = if (profile.profile.city.isNotBlank()) "${profile.profile.city}, ${profile.profile.country}" else profile.profile.location
        val contactLine = "$email   |   $phone   |   $location"
        val contactPaint = TextPaint().apply {
            color = Color.DKGRAY
            textSize = 19f
            isAntiAlias = true
        }
        val contactLayout = createStaticLayout(contactLine, contactPaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, 145f)
        contactLayout.draw(canvas)
        canvas.restore()

        var currentY = 250f

        fun drawSectionHeader(titleText: String) {
            val headerPaint = TextPaint().apply {
                color = primaryColor
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val layout = createStaticLayout(titleText.uppercase(), headerPaint, contentWidth, isAr)
            canvas.save()
            canvas.translate(margin, currentY)
            layout.draw(canvas)
            canvas.restore()
            currentY += layout.height + 8f

            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 2f
            }
            canvas.drawLine(margin, currentY, width - margin, currentY, linePaint)

            val indicatorPaint = Paint().apply {
                color = accentColor
                strokeWidth = 5f
            }
            if (isAr) {
                canvas.drawLine(width - margin - 80f, currentY, width - margin, currentY, indicatorPaint)
            } else {
                canvas.drawLine(margin, currentY, margin + 80f, currentY, indicatorPaint)
            }
            currentY += 20f
        }

        // Summary
        drawSectionHeader(if (isAr) "النبذة المهنية" else "Professional Summary")
        val summary = profile.profile.summary.ifBlank {
            if (isAr) "محترف متمرس في تحقيق نتائج استثنائية وبناء حلول برمجية عالية الأداء."
            else "Results-oriented professional with a strong track record of driving impactful business solutions."
        }
        val summaryPaint = TextPaint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 19f
            isAntiAlias = true
        }
        val summaryLayout = createStaticLayout(summary, summaryPaint, contentWidth, isAr)
        canvas.save()
        canvas.translate(margin, currentY)
        summaryLayout.draw(canvas)
        canvas.restore()
        currentY += summaryLayout.height + 28f

        // Skills
        if (profile.skills.isNotEmpty()) {
            drawSectionHeader(if (isAr) "المهارات والكفاءات" else "Core Competencies")
            val skillsText = profile.skills.joinToString("   •   ") { it.name }
            val skillsPaint = TextPaint().apply {
                color = Color.rgb(30, 41, 59)
                textSize = 19f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val skillsLayout = createStaticLayout(skillsText, skillsPaint, contentWidth, isAr)
            canvas.save()
            canvas.translate(margin, currentY)
            skillsLayout.draw(canvas)
            canvas.restore()
            currentY += skillsLayout.height + 28f
        }

        // Experience
        if (profile.experiences.isNotEmpty()) {
            drawSectionHeader(if (isAr) "الخبرات المهنية" else "Professional Experience")
            profile.experiences.take(3).forEach { exp ->
                val end = if (exp.isCurrent) (if (isAr) "حتى الآن" else "Present") else exp.endDate
                val expHeader = "${exp.jobTitle}  —  ${exp.company} (${exp.startDate} - $end)"

                val expHeaderPaint = TextPaint().apply {
                    color = Color.rgb(15, 23, 42)
                    textSize = 21f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val expHeaderLayout = createStaticLayout(expHeader, expHeaderPaint, contentWidth, isAr)
                canvas.save()
                canvas.translate(margin, currentY)
                expHeaderLayout.draw(canvas)
                canvas.restore()
                currentY += expHeaderLayout.height + 8f

                val bulletPaint = TextPaint().apply {
                    color = Color.rgb(51, 65, 85)
                    textSize = 18f
                    isAntiAlias = true
                }
                exp.achievements.lines().filter { it.isNotBlank() }.take(3).forEach { line ->
                    val cleanBullet = "• ${line.removePrefix("-").removePrefix("•").trim()}"
                    val bLayout = createStaticLayout(cleanBullet, bulletPaint, contentWidth - 20, isAr)
                    canvas.save()
                    canvas.translate(if (isAr) margin else margin + 20f, currentY)
                    bLayout.draw(canvas)
                    canvas.restore()
                    currentY += bLayout.height + 6f
                }
                currentY += 16f
            }
        }

        // Education
        if (profile.educations.isNotEmpty()) {
            drawSectionHeader(if (isAr) "التعليم والمؤهلات الأكاديمية" else "Education")
            profile.educations.forEach { edu ->
                val gpa = if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""
                val eduTitle = "${edu.degree} in ${edu.fieldOfStudy} — ${edu.institution} (${edu.graduationYear})$gpa"
                val eduPaint = TextPaint().apply {
                    color = Color.rgb(15, 23, 42)
                    textSize = 19f
                    isAntiAlias = true
                }
                val eduLayout = createStaticLayout(eduTitle, eduPaint, contentWidth, isAr)
                canvas.save()
                canvas.translate(margin, currentY)
                eduLayout.draw(canvas)
                canvas.restore()
                currentY += eduLayout.height + 12f
            }
        }

        FileOutputStream(file).use { out ->
            bitmap.compress(compressFormat, 95, out)
        }
        bitmap.recycle()
    }

    // =========================================================================
    // 4. UTILITY & SHARING INTENTS
    // =========================================================================
    fun shareFile(context: Context, result: ExportedFileResult, shareTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = result.mimeType
            putExtra(Intent.EXTRA_STREAM, result.uri)
            putExtra(Intent.EXTRA_SUBJECT, result.fileName)
            putExtra(Intent.EXTRA_TEXT, "سيرة ذاتية منشأة بواسطة الذكاء الاصطناعي — ${result.fileName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, shareTitle)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun openFile(context: Context, result: ExportedFileResult) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(result.uri, result.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(viewIntent)
        } catch (e: Exception) {
            shareFile(context, result, "فتح أو مشاركة ${result.fileName}")
        }
    }

    private fun getTemplateColors(template: ResumeTemplate): Triple<Int, Int, Int> {
        return when (template) {
            ResumeTemplate.STRICT_ATS -> Triple(Color.rgb(30, 41, 59), Color.rgb(71, 85, 105), Color.rgb(248, 250, 252))
            ResumeTemplate.MODERN_PROFESSIONAL -> Triple(Color.rgb(79, 70, 229), Color.rgb(6, 182, 212), Color.rgb(238, 242, 255))
            ResumeTemplate.EXECUTIVE_LEADERSHIP -> Triple(Color.rgb(15, 23, 42), Color.rgb(180, 83, 9), Color.rgb(248, 250, 252))
            ResumeTemplate.TECHNICAL_DEV -> Triple(Color.rgb(2, 132, 199), Color.rgb(16, 185, 129), Color.rgb(240, 249, 255))
            ResumeTemplate.ACADEMIC_RESEARCH -> Triple(Color.rgb(30, 58, 138), Color.rgb(100, 116, 139), Color.rgb(241, 245, 249))
            ResumeTemplate.FRESH_GRADUATE -> Triple(Color.rgb(13, 148, 136), Color.rgb(99, 102, 241), Color.rgb(240, 253, 250))
            ResumeTemplate.SALES_MARKETING -> Triple(Color.rgb(225, 29, 72), Color.rgb(245, 158, 11), Color.rgb(255, 241, 242))
            ResumeTemplate.FINANCE_BANKING -> Triple(Color.rgb(21, 128, 61), Color.rgb(15, 23, 42), Color.rgb(240, 253, 244))
            ResumeTemplate.HEALTHCARE -> Triple(Color.rgb(2, 132, 199), Color.rgb(5, 150, 105), Color.rgb(240, 249, 255))
            ResumeTemplate.HR_TALENT -> Triple(Color.rgb(124, 58, 237), Color.rgb(219, 39, 119), Color.rgb(245, 243, 255))
        }
    }

    private fun getTemplateHexColor(template: ResumeTemplate): String {
        return when (template) {
            ResumeTemplate.STRICT_ATS -> "1E293B"
            ResumeTemplate.MODERN_PROFESSIONAL -> "4F46E5"
            ResumeTemplate.EXECUTIVE_LEADERSHIP -> "0F172A"
            ResumeTemplate.TECHNICAL_DEV -> "0284C7"
            ResumeTemplate.ACADEMIC_RESEARCH -> "1E3A8A"
            ResumeTemplate.FRESH_GRADUATE -> "0D9488"
            ResumeTemplate.SALES_MARKETING -> "E11D48"
            ResumeTemplate.FINANCE_BANKING -> "15803D"
            ResumeTemplate.HEALTHCARE -> "0284C7"
            ResumeTemplate.HR_TALENT -> "7C3AED"
        }
    }

    private fun createStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        isAr: Boolean
    ): StaticLayout {
        val alignment = if (isAr) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
                .setAlignment(alignment)
                .setLineSpacing(2f, 1.15f)
                .setIncludePad(false)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, width.coerceAtLeast(10), alignment, 1.15f, 2f, false)
        }
    }

    private fun escapeXml(str: String): String {
        return str.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
