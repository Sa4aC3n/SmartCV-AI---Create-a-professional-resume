package com.example.data.importer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

object CvTextExtractor {

    /**
     * Extracts plain text or base64 image data from the provided URI according to its file format.
     */
    suspend fun extractContent(
        context: Context,
        uri: Uri,
        fileName: String
    ): ExtractionResult = withContext(Dispatchers.IO) {
        val format = SupportedImportFormat.fromFileName(fileName)
            ?: detectFormatFromStream(context, uri)

        when (format) {
            SupportedImportFormat.TXT -> {
                val text = readPlainText(context, uri)
                ExtractionResult(text = text, isImage = false, format = format)
            }
            SupportedImportFormat.DOCX -> {
                val text = extractTextFromDocx(context, uri)
                ExtractionResult(text = text, isImage = false, format = format)
            }
            SupportedImportFormat.DOC -> {
                val text = extractTextFromLegacyDoc(context, uri)
                ExtractionResult(text = text, isImage = false, format = format)
            }
            SupportedImportFormat.PDF -> {
                val pdfResult = extractTextFromPdf(context, uri)
                if (pdfResult.text.trim().length > 40) {
                    ExtractionResult(text = pdfResult.text, isImage = false, format = format)
                } else if (pdfResult.renderedImageBase64 != null) {
                    // Scanned PDF fallback to OCR image
                    ExtractionResult(
                        text = pdfResult.text,
                        imageBase64 = pdfResult.renderedImageBase64,
                        isImage = true,
                        format = format
                    )
                } else {
                    ExtractionResult(text = pdfResult.text, isImage = false, format = format)
                }
            }
            SupportedImportFormat.JPG, SupportedImportFormat.PNG -> {
                val imageBase64 = readImageAsBase64(context, uri)
                ExtractionResult(
                    text = "",
                    imageBase64 = imageBase64,
                    isImage = true,
                    format = format
                )
            }
            null -> {
                // Fallback attempt text read
                val fallbackText = readPlainText(context, uri)
                ExtractionResult(text = fallbackText, isImage = false, format = SupportedImportFormat.TXT)
            }
        }
    }

    private fun detectFormatFromStream(context: Context, uri: Uri): SupportedImportFormat? {
        val mime = context.contentResolver.getType(uri)?.lowercase() ?: ""
        return when {
            mime.contains("pdf") -> SupportedImportFormat.PDF
            mime.contains("wordprocessingml") || mime.contains("docx") -> SupportedImportFormat.DOCX
            mime.contains("msword") || mime.contains("doc") -> SupportedImportFormat.DOC
            mime.contains("jpeg") || mime.contains("jpg") -> SupportedImportFormat.JPG
            mime.contains("png") -> SupportedImportFormat.PNG
            mime.contains("text") -> SupportedImportFormat.TXT
            else -> null
        }
    }

    private fun readPlainText(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).readText()
            } ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Extracts text from OpenXML .docx without external heavy libraries using built-in XML parsing.
     */
    private fun extractTextFromDocx(context: Context, uri: Uri): String {
        val sb = StringBuilder()
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                ZipInputStream(BufferedInputStream(inputStream)).use { zipStream ->
                    var entry = zipStream.nextEntry
                    while (entry != null) {
                        if (entry.name == "word/document.xml") {
                            val xmlContent = zipStream.bufferedReader(StandardCharsets.UTF_8).readText()
                            // Extract text inside <w:t> tags and preserve line breaks with <w:p>
                            val paragraphs = xmlContent.split("<w:p", "</w:p>")
                            for (p in paragraphs) {
                                val textMatches = Regex("<w:t[^>]*>(.*?)</w:t>").findAll(p)
                                val line = textMatches.map { it.groupValues[1] }
                                    .joinToString("")
                                    .replace("&lt;", "<")
                                    .replace("&gt;", ">")
                                    .replace("&amp;", "&")
                                    .replace("&quot;", "\"")
                                    .replace("&apos;", "'")
                                if (line.isNotBlank()) {
                                    sb.append(line.trim()).append("\n")
                                }
                            }
                        }
                        zipStream.closeEntry()
                        entry = zipStream.nextEntry
                    }
                }
            }
        } catch (e: Exception) {
            // Fallback raw text scan
            return readPlainText(context, uri)
        }
        return sb.toString().ifBlank { readPlainText(context, uri) }
    }

    /**
     * Extracts printable text from legacy binary Word (.doc).
     */
    private fun extractTextFromLegacyDoc(context: Context, uri: Uri): String {
        val sb = StringBuilder()
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                var inWord = false
                val wordBuffer = StringBuilder()

                for (b in bytes) {
                    val c = b.toInt().toChar()
                    if (c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9' || c in '\u0600'..'\u06FF' || c in " .,;:!?-@/()[]{}_\n\t") {
                        wordBuffer.append(c)
                        inWord = true
                    } else {
                        if (inWord && wordBuffer.length >= 2) {
                            val text = wordBuffer.toString().trim()
                            if (text.isNotBlank()) {
                                sb.append(text).append(" ")
                            }
                        }
                        wordBuffer.setLength(0)
                        inWord = false
                    }
                }
            }
        } catch (e: Exception) {
            return ""
        }
        return sb.toString()
    }

    private data class PdfExtractInternal(val text: String, val renderedImageBase64: String?)

    /**
     * Robust PDF extraction using Android PdfRenderer and stream parsing for maximum compatibility.
     */
    private fun extractTextFromPdf(context: Context, uri: Uri): PdfExtractInternal {
        val textBuilder = StringBuilder()
        var renderedBase64: String? = null

        // 1. Attempt raw text extraction from PDF stream
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val content = stream.bufferedReader(StandardCharsets.ISO_8859_1).readText()
                
                // Extract stream blocks and text in parentheses (Text) Tj / TJ
                val tjMatches = Regex("\\(([^)]+)\\)\\s*(?:Tj|'|\")").findAll(content)
                for (match in tjMatches) {
                    val raw = match.groupValues[1]
                    val clean = raw.replace("\\(", "(").replace("\\)", ")").replace("\\\\", "\\")
                    if (clean.isNotBlank()) {
                        textBuilder.append(clean).append(" ")
                    }
                }

                val tjArrayMatches = Regex("\\[(.*?)\\]\\s*TJ").findAll(content)
                for (match in tjArrayMatches) {
                    val inner = match.groupValues[1]
                    val parts = Regex("\\(([^)]+)\\)").findAll(inner)
                    for (p in parts) {
                        textBuilder.append(p.groupValues[1]).append(" ")
                    }
                    textBuilder.append("\n")
                }
            }
        } catch (e: Exception) {
            // ignore
        }

        // 2. Render first page to Bitmap for Multimodal OCR if text is minimal (e.g. Scanned/Canva PDF)
        try {
            val pfd: ParcelFileDescriptor? = context.contentResolver.openFileDescriptor(uri, "r")
            if (pfd != null) {
                val renderer = PdfRenderer(pfd)
                if (renderer.pageCount > 0) {
                    val page = renderer.openPage(0)
                    val width = (page.width * 1.5f).toInt().coerceAtMost(1600)
                    val height = (page.height * 1.5f).toInt().coerceAtMost(2200)
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(android.graphics.Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()

                    val baos = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
                    renderedBase64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                    bitmap.recycle()
                }
                renderer.close()
                pfd.close()
            }
        } catch (e: Exception) {
            // ignore
        }

        return PdfExtractInternal(text = textBuilder.toString().trim(), renderedImageBase64 = renderedBase64)
    }

    private fun readImageAsBase64(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}

data class ExtractionResult(
    val text: String = "",
    val imageBase64: String? = null,
    val isImage: Boolean = false,
    val format: SupportedImportFormat = SupportedImportFormat.PDF
)
