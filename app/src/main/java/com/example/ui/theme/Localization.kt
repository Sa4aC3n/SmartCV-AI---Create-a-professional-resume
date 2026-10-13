package com.example.ui.theme

import com.example.data.model.MultiLanguageConfig

object AppStrings {

    fun getAppName(lang: String): String = when (lang) {
        "en" -> "SmartCV AI"
        "fr" -> "SmartCV IA"
        "de" -> "SmartCV KI"
        "es" -> "SmartCV IA"
        else -> "SmartCV AI"
    }

    fun getAppSubtitle(lang: String): String = when (lang) {
        "en" -> "AI Career Copilot & ATS Optimization"
        "fr" -> "Copilote de Carrière IA & Optimisation ATS"
        "de" -> "KI-Karriere-Copilot & ATS-Optimierung"
        "es" -> "Copiloto de Carrera IA y Optimización ATS"
        else -> "مساعد التوظيف وتحسين الـ ATS الذكي"
    }

    // Navigation items
    fun navProfile(lang: String): String = when (lang) {
        "en" -> "Profile"
        "fr" -> "Profil"
        "de" -> "Profil"
        "es" -> "Perfil"
        else -> "الملف المهني"
    }

    fun navAnalyzer(lang: String): String = when (lang) {
        "en" -> "ATS Match"
        "fr" -> "Analyse ATS"
        "de" -> "ATS-Match"
        "es" -> "Análisis ATS"
        else -> "محلل ATS"
    }

    fun navCvStudio(lang: String): String = when (lang) {
        "en" -> "CV Studio"
        "fr" -> "Studio CV"
        "de" -> "CV-Studio"
        "es" -> "Estudio CV"
        else -> "استوديو CV"
    }

    fun navAiTools(lang: String): String = when (lang) {
        "en" -> "Cover & Social"
        "fr" -> "Lettre & Social"
        "de" -> "Anschreiben"
        "es" -> "Carta y Social"
        else -> "خطابات & LinkedIn"
    }

    fun navInterview(lang: String): String = when (lang) {
        "en" -> "Interview Prep"
        "fr" -> "Entretien"
        "de" -> "Interview-Prep"
        "es" -> "Entrevista"
        else -> "محاكي المقابلات"
    }

    fun navTracker(lang: String): String = when (lang) {
        "en" -> "Applications"
        "fr" -> "Candidatures"
        "de" -> "Bewerbungen"
        "es" -> "Seguimiento"
        else -> "متابعة الطلبات"
    }

    // Language settings sheet
    fun langConfigTitle(lang: String): String = when (lang) {
        "en" -> "Multilingual Configuration"
        "fr" -> "Configuration Multilingue"
        "de" -> "Mehrsprachige Konfiguration"
        "es" -> "Configuración Multilingüe"
        else -> "إعدادات اللغات المستقلة (4 إعدادات)"
    }

    fun langConfigDesc(lang: String): String = when (lang) {
        "en" -> "Independently configure UI, Resume, Job Description, and AI Response languages."
        "fr" -> "Configurez indépendamment l'interface, le CV, la description de poste et l'IA."
        "de" -> "Konfigurieren Sie UI, Lebenslauf, Stellenanzeige und KI-Antworten unabhängig voneinander."
        "es" -> "Configura de forma independiente la interfaz, el CV, la descripción de empleo y la IA."
        else -> "تحكم مستقل في 4 لغات: لغة الواجهة، لغة السيرة الذاتية، لغة الوصف الوظيفي، ولغة تحليلات الذكاء الاصطناعي."
    }

    fun appLangLabel(lang: String): String = when (lang) {
        "en" -> "1. App Interface Language"
        "fr" -> "1. Langue de l'Interface"
        "de" -> "1. Sprache der Benutzeroberfläche"
        "es" -> "1. Idioma de la Aplicación"
        else -> "1. لغة واجهة التطبيق (App Language)"
    }

    fun resumeLangLabel(lang: String): String = when (lang) {
        "en" -> "2. Target Resume / CV Language"
        "fr" -> "2. Langue du CV Cible"
        "de" -> "2. Sprache des Ziel-Lebenslaufs"
        "es" -> "2. Idioma del CV Destino"
        else -> "2. لغة السيرة الذاتية المستهدفة (Resume Language)"
    }

    fun jdLangLabel(lang: String): String = when (lang) {
        "en" -> "3. Job Description Language"
        "fr" -> "3. Langue de la Description de Poste"
        "de" -> "3. Sprache der Stellenbeschreibung"
        "es" -> "3. Idioma de la Oferta de Empleo"
        else -> "3. لغة الوصف الوظيفي (Job Description Language)"
    }

    fun aiResponseLangLabel(lang: String): String = when (lang) {
        "en" -> "4. AI Output & Analysis Language"
        "fr" -> "4. Langue des Réponses de l'IA"
        "de" -> "4. Sprache der KI-Antworten"
        "es" -> "4. Idioma de Respuestas de la IA"
        else -> "4. لغة ردود وتحليلات الذكاء الاصطناعي (AI Response Language)"
    }

    fun saveConfigButton(lang: String): String = when (lang) {
        "en" -> "Save & Apply Settings"
        "fr" -> "Enregistrer & Appliquer"
        "de" -> "Einstellungen Speichern"
        "es" -> "Guardar Configuración"
        else -> "حفظ وتطبيق إعدادات اللغات"
    }

    fun presetArUiEnCv(lang: String): String = when (lang) {
        "en" -> "Preset: Arabic UI + English CV"
        else -> "نموذج شائع: واجهة عربية + CV إنجليزي"
    }

    fun presetFullAr(lang: String): String = when (lang) {
        "en" -> "Full Arabic"
        else -> "عربي بالكامل (Full Arabic)"
    }

    fun presetFullEn(lang: String): String = when (lang) {
        "en" -> "Full English"
        else -> "إنجليزي بالكامل (Full English)"
    }
}
