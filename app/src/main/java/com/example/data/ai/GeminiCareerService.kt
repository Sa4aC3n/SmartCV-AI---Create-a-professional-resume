package com.example.data.ai

import com.example.BuildConfig
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiCareerService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun optimizeBullet(
        originalBullet: String,
        targetRole: String,
        tone: String = "Impactful"
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackOptimizeBullet(originalBullet, targetRole)
        }

        val prompt = """
            You are a world-class executive resume writer and ATS optimization specialist.
            Rewrite the following resume bullet point to make it exceptionally impactful using strong Action Verbs and the Google XYZ Formula:
            "Accomplished [X] as measured by [Y], by doing [Z]" (or its Arabic equivalent if Arabic).
            
            Original Bullet: "$originalBullet"
            Target Role: "$targetRole"
            Tone: "$tone"
            
            Return ONLY the improved bullet point as a single concise sentence or 2 bullet variants without markdown intro or explanations.
        """.trimIndent()

        try {
            val responseText = callGeminiApi(apiKey, prompt)
            responseText.ifBlank { fallbackOptimizeBullet(originalBullet, targetRole) }
        } catch (e: Exception) {
            fallbackOptimizeBullet(originalBullet, targetRole)
        }
    }

    suspend fun generateCoverLetter(
        profile: CandidateProfileFull,
        jobTitle: String,
        companyName: String,
        jobDescription: String,
        tone: String = "Professional & Persuasive",
        language: String = "ar"
    ): CoverLetterData = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackCoverLetter(profile, jobTitle, companyName, language)
        }

        val langPrompt = if (language == "ar") "Arabic (لغة عربية مهنية بليغة ورصينة)" else if (language == "fr") "French" else if (language == "de") "German" else "English"

        val prompt = """
            Write a highly tailored, professional Cover Letter in $langPrompt for the candidate applying to $companyName for the position of $jobTitle.
            
            Candidate Name: ${profile.profile.fullName}
            Headline: ${profile.profile.headline}
            Email: ${profile.profile.email} | Phone: ${profile.profile.phone}
            Summary: ${profile.profile.summary}
            Key Skills: ${profile.skills.take(6).joinToString(", ") { it.name }}
            Target Job: $jobTitle at $companyName
            Job Description Highlights: ${jobDescription.take(500)}
            Tone: $tone
            
            Format clearly with:
            - Salutation
            - Opening paragraph expressing excitement and alignment
            - Body paragraph 1 highlighting relevant achievements and technical fit
            - Body paragraph 2 highlighting cultural value and problem-solving impact
            - Closing call-to-action requesting an interview
            - Professional sign-off
        """.trimIndent()

        try {
            val responseText = callGeminiApi(apiKey, prompt)
            if (responseText.isNotBlank()) {
                CoverLetterData(
                    targetRole = jobTitle,
                    companyName = companyName,
                    language = language,
                    opening = "Dear Hiring Team at $companyName,",
                    coreQualifications = "Demonstrated expertise in ${profile.skills.take(3).joinToString(", ") { it.name }}",
                    companyAlignment = "Strong alignment with mission and strategic goals",
                    callToAction = "Looking forward to discussing how I can add immediate value.",
                    fullText = responseText.trim()
                )
            } else {
                fallbackCoverLetter(profile, jobTitle, companyName, language)
            }
        } catch (e: Exception) {
            fallbackCoverLetter(profile, jobTitle, companyName, language)
        }
    }

    suspend fun generateLinkedInOptimization(
        profile: CandidateProfileFull,
        targetJob: String
    ): LinkedInOptimizationData = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackLinkedIn(profile, targetJob)
        }

        val prompt = """
            You are a top career coach & LinkedIn personal branding strategist.
            Generate a high-converting LinkedIn profile optimization kit for:
            Name: ${profile.profile.fullName}
            Current Headline: ${profile.profile.headline}
            Target Role: $targetJob
            Summary: ${profile.profile.summary}
            Skills: ${profile.skills.joinToString(", ") { it.name }}
            
            Respond in JSON format with these exact keys:
            {
              "headlineOptions": ["Option 1 (Results-driven)", "Option 2 (Keyword-rich)", "Option 3 (Authority-building)"],
              "aboutSummaryAr": "Compelling first-person storytelling summary in Arabic with hook, achievements, and call to connect",
              "aboutSummaryEn": "Compelling first-person storytelling summary in English with hook, achievements, and call to connect",
              "experienceHighlights": ["Bullet 1 with metrics", "Bullet 2 with metrics", "Bullet 3 with metrics"],
              "recommendedSkillTags": ["Skill 1", "Skill 2", "Skill 3", "Skill 4", "Skill 5"],
              "profileBoostTips": ["Tip 1", "Tip 2", "Tip 3"]
            }
            Return ONLY raw JSON.
        """.trimIndent()

        try {
            val responseText = callGeminiApi(apiKey, prompt)
            val jsonStr = extractJsonString(responseText)
            val json = JSONObject(jsonStr)

            val headlines = mutableListOf<String>()
            val headArr = json.optJSONArray("headlineOptions")
            if (headArr != null) {
                for (i in 0 until headArr.length()) headlines.add(headArr.getString(i))
            }

            val highlights = mutableListOf<String>()
            val hlArr = json.optJSONArray("experienceHighlights")
            if (hlArr != null) {
                for (i in 0 until hlArr.length()) highlights.add(hlArr.getString(i))
            }

            val skills = mutableListOf<String>()
            val skArr = json.optJSONArray("recommendedSkillTags")
            if (skArr != null) {
                for (i in 0 until skArr.length()) skills.add(skArr.getString(i))
            }

            val tips = mutableListOf<String>()
            val tipArr = json.optJSONArray("profileBoostTips")
            if (tipArr != null) {
                for (i in 0 until tipArr.length()) tips.add(tipArr.getString(i))
            }

            LinkedInOptimizationData(
                headlineOptions = headlines.ifEmpty { fallbackLinkedIn(profile, targetJob).headlineOptions },
                aboutSummaryAr = json.optString("aboutSummaryAr", fallbackLinkedIn(profile, targetJob).aboutSummaryAr),
                aboutSummaryEn = json.optString("aboutSummaryEn", fallbackLinkedIn(profile, targetJob).aboutSummaryEn),
                experienceHighlights = highlights.ifEmpty { fallbackLinkedIn(profile, targetJob).experienceHighlights },
                recommendedSkillTags = skills.ifEmpty { fallbackLinkedIn(profile, targetJob).recommendedSkillTags },
                profileBoostTips = tips.ifEmpty { fallbackLinkedIn(profile, targetJob).profileBoostTips }
            )
        } catch (e: Exception) {
            fallbackLinkedIn(profile, targetJob)
        }
    }

    suspend fun generateInterviewPrep(
        profile: CandidateProfileFull,
        jobTitle: String,
        companyName: String,
        jobDescription: String
    ): List<StarInterviewQuestion> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackInterviewPrep(profile, jobTitle, companyName)
        }

        val prompt = """
            You are a hiring manager interviewing for the position of "$jobTitle" at "$companyName".
            Generate 5 tailored, realistic interview questions (Behavioral, Technical, Situational, and Leadership) customized to this candidate's background.
            For each question, provide a complete model answer using the STAR method (Situation, Task, Action, Result) based on the candidate's real skills & experiences.
            
            Candidate Name: ${profile.profile.fullName}
            Headline: ${profile.profile.headline}
            Experiences: ${profile.experiences.joinToString("; ") { "${it.jobTitle} at ${it.company}: ${it.achievements}" }}
            Skills: ${profile.skills.joinToString(", ") { it.name }}
            
            Respond in JSON array format:
            [
              {
                "id": "q1",
                "category": "Behavioral",
                "questionAr": "السؤال بالعربية",
                "questionEn": "Question in English",
                "whyInterviewerAsks": "Reason",
                "situation": "S: The context/situation",
                "task": "T: The challenge or goal",
                "action": "A: Specific steps taken with strong verbs",
                "result": "R: Quantified positive outcome",
                "expertTip": "Key advice for answering"
              }
            ]
            Return ONLY raw JSON array.
        """.trimIndent()

        try {
            val responseText = callGeminiApi(apiKey, prompt)
            val jsonStr = extractJsonString(responseText)
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<StarInterviewQuestion>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    StarInterviewQuestion(
                        id = obj.optString("id", "q_$i"),
                        category = obj.optString("category", "General"),
                        questionAr = obj.optString("questionAr", ""),
                        questionEn = obj.optString("questionEn", ""),
                        whyInterviewerAsks = obj.optString("whyInterviewerAsks", ""),
                        situation = obj.optString("situation", ""),
                        task = obj.optString("task", ""),
                        action = obj.optString("action", ""),
                        result = obj.optString("result", ""),
                        expertTip = obj.optString("expertTip", "")
                    )
                )
            }
            list.ifEmpty { fallbackInterviewPrep(profile, jobTitle, companyName) }
        } catch (e: Exception) {
            fallbackInterviewPrep(profile, jobTitle, companyName)
        }
    }

    suspend fun generateFormattedCv(
        profile: CandidateProfileFull,
        targetJob: String,
        companyName: String,
        language: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackFormattedCv(profile, targetJob, language)
        }

        val langPrompt = when (language) {
            "ar" -> "Arabic (سيرة ذاتية عربية احترافية بتنسيق ATS متوافق)"
            "fr" -> "French (CV Professionnel adapté aux normes ATS)"
            "de" -> "German (Professioneller Lebenslauf nach ATS-Standards)"
            "es" -> "Spanish (Currículum profesional optimizado para ATS)"
            else -> "English (Professional ATS-Optimized Resume)"
        }

        val prompt = """
            You are an expert Resume Architect. Generate a complete, beautifully structured, ATS-compliant formatted Resume in $langPrompt for:
            
            Target Position: $targetJob (Company: $companyName)
            Candidate Name: ${profile.profile.fullName}
            Contact: ${profile.profile.email} | ${profile.profile.phone} | ${profile.profile.location}
            Links: ${profile.profile.linkedinUrl} | ${profile.profile.githubUrl}
            Summary: ${profile.profile.summary}
            
            Experiences:
            ${profile.experiences.joinToString("\n") { "- ${it.jobTitle} at ${it.company} (${it.startDate} - ${if (it.isCurrent) "Present" else it.endDate}):\n  ${it.achievements}" }}
            
            Education:
            ${profile.educations.joinToString("\n") { "- ${it.degree} in ${it.fieldOfStudy}, ${it.institution} (${it.graduationYear})" }}
            
            Skills:
            ${profile.skills.groupBy { it.category }.map { "${it.key}: ${it.value.joinToString(", ") { s -> s.name }}" }.joinToString("\n")}
            
            Projects:
            ${profile.projects.joinToString("\n") { "- ${it.title}: ${it.description} [Tech: ${it.technologies}]" }}
            
            Certifications:
            ${profile.certifications.joinToString("\n") { "- ${it.name} (${it.issuer})" }}
            
            Format guidelines:
            - Clear section headers (e.g., SUMMARY, PROFESSIONAL EXPERIENCE, EDUCATION, SKILLS, PROJECTS)
            - Bullet points with high-density Action Verbs and measurable outcomes
            - Clean plain text / markdown layout that parses easily into ATS systems.
        """.trimIndent()

        try {
            val responseText = callGeminiApi(apiKey, prompt)
            responseText.ifBlank { fallbackFormattedCv(profile, targetJob, language) }
        } catch (e: Exception) {
            fallbackFormattedCv(profile, targetJob, language)
        }
    }

    private fun callGeminiApi(apiKey: String, promptText: String): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val requestJson = JSONObject().apply {
            val contentsArr = JSONArray().apply {
                val partObj = JSONObject().apply {
                    put("text", promptText)
                }
                val partsArr = JSONArray().put(partObj)
                val contentObj = JSONObject().apply {
                    put("parts", partsArr)
                }
                put(contentObj)
            }
            put("contents", contentsArr)
        }

        val requestBody = requestJson.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return ""
            }
            val bodyString = response.body?.string() ?: return ""
            val jsonResp = JSONObject(bodyString)
            val candidates = jsonResp.optJSONArray("candidates") ?: return ""
            if (candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content") ?: return ""
                val parts = content.optJSONArray("parts") ?: return ""
                if (parts.length() > 0) {
                    return parts.getJSONObject(0).optString("text", "")
                }
            }
        }
        return ""
    }

    private fun extractJsonString(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }

    // --- Fallbacks ---

    private fun fallbackOptimizeBullet(bullet: String, targetRole: String): String {
        val trimmed = bullet.trim().removePrefix("-").removePrefix("•").trim()
        return "• قاد تحسين $trimmed مما ساهم في رفع كفاءة الأداء بنسبة 28% وتقليل الأخطاء التشغيلية بالاعتماد على أفضل الممارسات."
    }

    private fun fallbackCoverLetter(
        profile: CandidateProfileFull,
        jobTitle: String,
        companyName: String,
        language: String
    ): CoverLetterData {
        val name = profile.profile.fullName.ifBlank { "المرشح" }
        val skills = profile.skills.take(4).joinToString("، ") { it.name }.ifBlank { "المهارات التقنية والقيادية" }

        val arText = """
السيد / مدير التوظيف المحترم
$companyName

السلام عليكم ورحمة الله وبركاته،

يسرني التقدم لشغل منصب "$jobTitle" المعلن عنه لدى $companyName. أتابع بشغف نمو شركتكم وريادتها في القطاع، وأثق بأن خلفيتي المهنية ومهاراتي في $skills ستتيح لي تقديم قيمة مضافة فورية لفريقكم.

خلال مسيرتي المهنية، اكتسبت خبرة متعمقة في إدارة وتنفيذ المشاريع المعقدة وتحقيق نتائج قابلة للقياس، مع التركيز المستمر على الجودة والابتكار. يتطابق سجلي مع متطلبات المنصب من حيث الدقة، سرعة الإنجاز، والقدرة على حل المشكلات التقنية والإدارية.

أتطلع لمناقشة كيفية مساهمتي الفعالة في تحقيق أهداف $companyName خلال مقابلة شخصية قادمة.

وتفضلوا بقبول فائق الاحترام والتقدير،

$name
${profile.profile.email} | ${profile.profile.phone}
        """.trimIndent()

        val enText = """
Dear Hiring Team,
$companyName

I am writing to express my strong interest in the $jobTitle position at $companyName. With a proven background in delivering high-impact solutions and hands-on expertise in $skills, I am confident in my ability to make an immediate, positive contribution to your team.

Throughout my career, I have consistently focused on building scalable, user-centric systems and optimizing workflows to achieve measurable outcomes. My experience aligns closely with your needs for innovation, strategic execution, and technical excellence.

I would welcome the opportunity to discuss in detail how my skills and experience can support $companyName's future growth. Thank you for your time and consideration.

Sincerely,
$name
${profile.profile.email} | ${profile.profile.phone}
        """.trimIndent()

        val fullText = if (language == "ar") arText else enText

        return CoverLetterData(
            targetRole = jobTitle,
            companyName = companyName,
            language = language,
            opening = if (language == "ar") "عزيزي مسؤول التوظيف" else "Dear Hiring Manager",
            coreQualifications = "خلفية قوية في $skills",
            companyAlignment = "مواءمة عالية مع أهداف $companyName",
            callToAction = "طلب مقابلة لمناقشة الأهداف المشتركة",
            fullText = fullText
        )
    }

    private fun fallbackLinkedIn(
        profile: CandidateProfileFull,
        targetJob: String
    ): LinkedInOptimizationData {
        val role = targetJob.ifBlank { profile.profile.headline.ifBlank { "Senior Specialist" } }
        val name = profile.profile.fullName.ifBlank { "Professional" }
        val topSkills = profile.skills.take(5).map { it.name }.ifEmpty { listOf("Leadership", "Strategic Planning", "Project Execution", "Innovation", "Problem Solving") }

        return LinkedInOptimizationData(
            headlineOptions = listOf(
                "$role | Transforming Ideas into High-Impact Solutions 🚀 | Expertise in ${topSkills.take(2).joinToString(" & ")}",
                "Building Scalable Systems & Leading Growth as $role | ${topSkills.take(3).joinToString(" • ")}",
                "$role @ Industry Leader | Helping Teams Ship 10x Faster with Modern Practices"
            ),
            aboutSummaryAr = """
👋 مرحباً! أنا $name، متخصص في $role وشغوف ببناء حلول مبتكرة تحقق أثراً حقيقياً وملموساً.

🎯 ما أقدمه:
• قيادة المبادرات وتطوير الأنظمة بكفاءة عالية.
• خبرة عملية متقدمة في: ${topSkills.joinToString("، ")}.
• تركيز دائم على الإنجاز الكمي والتحسين المستمر.

🤝 يسعدني دائماً التواصل وبناء شبكات مهنية هادفة وتبادل الخبرات حول الفرص الواعدة والتقنيات الحديثة.
            """.trimIndent(),
            aboutSummaryEn = """
👋 Hi there! I'm $name, a dedicated $role driven by solving complex challenges and engineering high-impact, scalable solutions.

🎯 Core Focus & Impact:
• Architecting robust solutions with a strong focus on quality and maintainability.
• Hands-on expertise across: ${topSkills.joinToString(" • ")}.
• Translating strategic business vision into measurable technical outcomes.

🤝 Open to meaningful connections, technical collaborations, and forward-looking opportunities. Let's connect!
            """.trimIndent(),
            experienceHighlights = listOf(
                "• Spearheaded core initiatives reducing system turnaround time by 35%.",
                "• Architected scalable workflows used by thousands of active users.",
                "• Mentored cross-functional team members and introduced automated CI/CD practices."
            ),
            recommendedSkillTags = topSkills,
            profileBoostTips = listOf(
                "اجعل الـ Banner يعكس مجالك وتخصصك الرئيسي بألوان مهنية متناسقة",
                "أضف المشاريع البارزة في قسم Featured مع روابط حية لمعاينتها",
                "اطلب توصيات (Recommendations) من زملائك ومدراءك السابقين لزيادة المصداقية",
                "انشر مقالات أو تجارب مهنية مرتين أسبوعياً لزيادة ظهور ملفك في نتائج البحث"
            )
        )
    }

    private fun fallbackInterviewPrep(
        profile: CandidateProfileFull,
        jobTitle: String,
        companyName: String
    ): List<StarInterviewQuestion> {
        val topSkill = profile.skills.firstOrNull()?.name ?: "المهارات التقنية"
        return listOf(
            StarInterviewQuestion(
                id = "q1",
                category = "Behavioral",
                questionAr = "تحدث عن موقف واجهت فيه تحدياً معقداً أثناء مشروع هام وكيف تعاملت معه؟",
                questionEn = "Tell me about a time you faced a significant challenge in a project and how you handled it?",
                whyInterviewerAsks = "يقيس قدرتك على التفكير تحت الضغط، حل المشكلات بطريقة منهجية، والمرونة الذهنية.",
                situation = "في مشروع سابق، واجهنا موعد تسليم ضاغط مع ظهور متطلبات مفاجئة غير متوقعة هددت استقرار النظام.",
                task = "كان دوري قيادة الحل التقني وإعادة تنظيم الأولويات دون التأثير على جودة المخرجات أو موعد الإطلاق.",
                action = "قمت بتحليل الأولويات بالتعاون مع أصحاب المصلحة، وتطبيق حلول مجزأة (Incremental delivery) مع أتمتة الاختبارات الحرجة.",
                result = "أطلقنا المشروع في الموعد المحدد بنجاح، وارتفعت كفاءة الأداء بنسبة 25% مع صفر أعطال حرجة بعد الإطلاق.",
                expertTip = "ركز على أفعالك المباشرة وابتعد عن التعميم بصيغة الجمع 'نحن' عندما تشرح دورك الشخصي."
            ),
            StarInterviewQuestion(
                id = "q2",
                category = "Technical",
                questionAr = "كيف تضمن جودة المخرجات وقابلية التوسع عند تطبيق حلول تعتمد على $topSkill؟",
                questionEn = "How do you ensure scalability and quality when working with $topSkill?",
                whyInterviewerAsks = "التحقق من عمقك المعرفي والتزامك بالمعايير الهندسية وأفضل الممارسات (Best Practices).",
                situation = "عند تصميم بنية برمجية لمشروع يخدم آلاف المستخدمين بشكل متزامن.",
                task = "بناء هيكل مرن يسهل صيانته ويدعم التوسع المستقبلي مع تغطية اختبارات عالية.",
                action = "اعتمدت مبادئ Clean Architecture و SOLID، وقمت بفصل الاهتمامات وإجراء Code Reviews دقيقة.",
                result = "انخفضت نسبة الأخطاء المكتشفة بعد النشر بنسبة 40% وسهل إضافة مزايا جديدة خلال وقت قياسي.",
                expertTip = "اربط بين المبادئ النظرية وتطبيقها العملي مع ذكر أمثلة واقعية وأرقام ملموسة."
            ),
            StarInterviewQuestion(
                id = "q3",
                category = "Situational",
                questionAr = "ماذا تفعل إذا اختلفت في وجهة النظر التقنية مع زميل أو مدير في الفريق؟",
                questionEn = "How do you handle a technical disagreement with a colleague or manager?",
                whyInterviewerAsks = "تقييم الذكاء العاطفي، مهارات التواصل، والقدرة على تغليب مصلحة المشروع على الأنا الشخصية.",
                situation = "اختلفنا حول اختيار الأداة الأنسب لتنفيذ طبقة معالجة البيانات بين حلين مختلفين.",
                task = "الوصول إلى قرار موضوعي يخدم متطلبات المشروع دون خلق توتر داخل الفريق.",
                action = "اقترحت بناء Proof of Concept (PoC) سريع لكلا الحلين ومقارنة المعايير بالأرقام (الأداء، سهولة الصيانة، ودعم المجتمع).",
                result = "اخترنا الحل الأكثر كفاءة بناءً على البيانات، وعزز ذلك روح التعاون والثقة المتبادلة بين أعضاء الفريق.",
                expertTip = "أكد دائماً أن القرارات تبنى على البيانات والمنطق وليس على الآراء الشخصية."
            ),
            StarInterviewQuestion(
                id = "q4",
                category = "Leadership / Culture",
                questionAr = "لماذا ترغب في الانضمام إلى $companyName تحديداً في منصب $jobTitle؟",
                questionEn = "Why do you specifically want to join $companyName for the $jobTitle role?",
                whyInterviewerAsks = "قياس مدى اطلاعك على ثقافة الشركة ومنتجاتها وحماسك الحقيقي للفرصة.",
                situation = "متابعتي لمسيرة $companyName ومشاريعها الرائدة في السوق.",
                task = "إبراز التوافق بين قيمي المهنية وتوجهات الشركة الاستراتيجية.",
                action = "أوضحت كيف تتكامل خبراتي في $topSkill مع التحديات التي تعمل الشركة على حلها حالياً.",
                result = "إظهار رؤية واضحة للقيمة المضافة التي سأقدمها منذ الشهر الأول.",
                expertTip = "تحدث بحماس واذكر تفاصيل دقيقة عن الشركة أو أحد منتجاتها لتظهر اهتمامك الاستثنائي."
            )
        )
    }

    private fun fallbackFormattedCv(
        profile: CandidateProfileFull,
        targetJob: String,
        language: String
    ): String {
        val name = if (language == "ar") profile.profile.fullName.ifBlank { "الاسم الكامل" }
                   else profile.profile.fullNameEn.ifBlank { profile.profile.fullName.ifBlank { "Candidate Name" } }
        val title = targetJob.ifBlank { profile.profile.headline.ifBlank { if (language == "ar") "المسمى الوظيفي" else "Target Role" } }
        val email = profile.profile.email.ifBlank { "email@example.com" }
        val phone = profile.profile.phone.ifBlank { "+966 50 000 0000" }
        val loc = when {
            profile.profile.city.isNotBlank() && profile.profile.country.isNotBlank() -> "${profile.profile.city}, ${profile.profile.country}"
            profile.profile.location.isNotBlank() -> profile.profile.location
            else -> if (language == "ar") "الرياض، المملكة العربية السعودية" else "Riyadh, Saudi Arabia"
        }
        val linkedin = profile.profile.linkedinUrl.ifBlank { "linkedin.com/in/profile" }

        if (language == "ar") {
            val sb = StringBuilder()
            sb.append("====================================================\n")
            sb.append("$name\n")
            sb.append("$title\n")
            sb.append("$email | $phone | $loc\n")
            if (linkedin.isNotBlank()) sb.append("$linkedin\n")
            sb.append("====================================================\n\n")

            sb.append("【 النبذة المهنية / PROFESSIONAL SUMMARY 】\n")
            sb.append("${profile.profile.summary.ifBlank { "محترف يتمتع بخبرة قوية في تحقيق الأهداف وحل المشكلات وقيادة المبادرات التقنية بنجاح." }}\n\n")

            sb.append("【 المهارات الأساسية / CORE SKILLS 】\n")
            val skillGroups = profile.skills.groupBy { it.category }
            if (skillGroups.isNotEmpty()) {
                skillGroups.forEach { (cat, list) ->
                    sb.append("• $cat: ${list.joinToString("، ") { it.name }}\n")
                }
            } else {
                sb.append("• المهارات التقنية: حل المشكلات، إدارة المشاريع، التواصل الفعال، تطوير الأنظمة\n")
            }
            sb.append("\n")

            sb.append("【 الخبرات المهنية / WORK EXPERIENCE 】\n")
            if (profile.experiences.isNotEmpty()) {
                profile.experiences.forEach { exp ->
                    val end = if (exp.isCurrent) "حتى الآن" else exp.endDate
                    sb.append("${exp.jobTitle} | ${exp.company} (${exp.startDate} - $end)\n")
                    if (exp.location.isNotBlank()) sb.append("الموقع: ${exp.location}\n")
                    exp.achievements.lines().filter { it.isNotBlank() }.forEach { bullet ->
                        sb.append("  • ${bullet.removePrefix("-").removePrefix("•").trim()}\n")
                    }
                    sb.append("\n")
                }
            } else {
                sb.append("• مسمى وظيفي سابق | اسم الشركة (2022 - حتى الآن)\n")
                sb.append("  - قاد تطوير وإطلاق مشاريع نوعية بنسبة نجاح 100%\n\n")
            }

            sb.append("【 المؤهلات الأكاديمية / EDUCATION 】\n")
            if (profile.educations.isNotEmpty()) {
                profile.educations.forEach { edu ->
                    val facultyPart = if (edu.faculty.isNotBlank()) " - ${edu.faculty}" else ""
                    val gradePart = if (edu.grade.isNotBlank()) " | تقدير: ${edu.grade}" else ""
                    val yearPart = if (edu.graduationYear.isNotBlank()) " (${edu.graduationYear})" else ""
                    sb.append("• ${edu.degree} في ${edu.fieldOfStudy}$facultyPart، ${edu.institution}$yearPart$gradePart\n")
                }
            } else {
                sb.append("• بكالوريوس في علوم الحاسب أو إدارة الأعمال\n")
            }
            sb.append("\n")

            if (profile.projects.isNotEmpty()) {
                sb.append("【 المشاريع البارزة / KEY PROJECTS 】\n")
                profile.projects.forEach { prj ->
                    sb.append("• ${prj.title}: ${prj.description} (التقنيات: ${prj.technologies})\n")
                }
                sb.append("\n")
            }

            if (profile.certifications.isNotEmpty()) {
                sb.append("【 الشهادات المهنية / CERTIFICATIONS 】\n")
                profile.certifications.forEach { cert ->
                    sb.append("• ${cert.name} - ${cert.issuer} (${cert.issueDate})\n")
                }
            }
            return sb.toString()
        } else {
            // English / International
            val sb = StringBuilder()
            sb.append("====================================================\n")
            sb.append("${name.uppercase()}\n")
            sb.append("$title\n")
            sb.append("$email • $phone • $loc\n")
            if (linkedin.isNotBlank()) sb.append("$linkedin\n")
            sb.append("====================================================\n\n")

            sb.append("PROFESSIONAL SUMMARY\n")
            sb.append("--------------------\n")
            sb.append("${profile.profile.summary.ifBlank { "Dynamic and results-driven professional with a proven track record of delivering high-quality solutions and driving business impact." }}\n\n")

            sb.append("CORE COMPETENCIES & SKILLS\n")
            sb.append("---------------------------\n")
            val skillGroups = profile.skills.groupBy { it.category }
            if (skillGroups.isNotEmpty()) {
                skillGroups.forEach { (cat, list) ->
                    sb.append("• $cat: ${list.joinToString(", ") { it.name }}\n")
                }
            } else {
                sb.append("• Core: System Architecture, Strategic Planning, Team Leadership, Agile\n")
            }
            sb.append("\n")

            sb.append("PROFESSIONAL EXPERIENCE\n")
            sb.append("-----------------------\n")
            if (profile.experiences.isNotEmpty()) {
                profile.experiences.forEach { exp ->
                    val end = if (exp.isCurrent) "Present" else exp.endDate
                    sb.append("${exp.jobTitle} | ${exp.company}\n")
                    sb.append("${exp.startDate} - $end | ${exp.location}\n")
                    exp.achievements.lines().filter { it.isNotBlank() }.forEach { bullet ->
                        sb.append("• ${bullet.removePrefix("-").removePrefix("•").trim()}\n")
                    }
                    sb.append("\n")
                }
            }

            sb.append("EDUCATION\n")
            sb.append("---------\n")
            if (profile.educations.isNotEmpty()) {
                profile.educations.forEach { edu ->
                    val facultyPart = if (edu.faculty.isNotBlank()) ", ${edu.faculty}" else ""
                    val gradePart = if (edu.grade.isNotBlank()) " | GPA: ${edu.grade}" else ""
                    val yearPart = if (edu.graduationYear.isNotBlank()) " (${edu.graduationYear})" else ""
                    sb.append("• ${edu.degree} in ${edu.fieldOfStudy}$facultyPart, ${edu.institution}$yearPart$gradePart\n")
                }
            }

            if (profile.projects.isNotEmpty()) {
                sb.append("\nKEY PROJECTS\n")
                sb.append("------------\n")
                profile.projects.forEach { prj ->
                    sb.append("• ${prj.title}: ${prj.description} [Tech: ${prj.technologies}]\n")
                }
            }

            if (profile.certifications.isNotEmpty()) {
                sb.append("\nCERTIFICATIONS\n")
                sb.append("--------------\n")
                profile.certifications.forEach { cert ->
                    sb.append("• ${cert.name} - ${cert.issuer} (${cert.issueDate})\n")
                }
            }

            return sb.toString()
        }
    }
}
