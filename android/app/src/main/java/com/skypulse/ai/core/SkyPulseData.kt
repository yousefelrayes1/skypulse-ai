package com.skypulse.ai.core

object SkyPulseData {

    val PERSONAS = listOf(
        Persona(
            id = "egy",
            emoji = "😎",
            title = "ابن بلد",
            tag = "مصري خفيف الدم ومنجز",
            donePrefix = "خلصتها يا باشا!",
            waitPrefix = "استنى ثواني يا بطل",
            systemPromptHint = "Respond concisely in friendly Egyptian Arabic."
        ),
        Persona(
            id = "jarvis",
            emoji = "🤖",
            title = "جارفِس",
            tag = "تنفيذي، هادي، وسريع",
            donePrefix = "تم التنفيذ بدقة.",
            waitPrefix = "بانتظار تأكيدك الأمني.",
            systemPromptHint = "Respond concisely in calm, executive Arabic."
        ),
        Persona(
            id = "coach",
            emoji = "🔥",
            title = "كوتش الإنتاجية",
            tag = "يقطع التسويف ويشجعك",
            donePrefix = "عاش! خطوة جامدة نحو هدفك!",
            waitPrefix = "خطوة حاسمة — راجعها الأول.",
            systemPromptHint = "Respond energetically in Arabic, motivating action."
        ),
        Persona(
            id = "zen",
            emoji = "🧘",
            title = "مود الهدوء",
            tag = "أقل كلام وأعلى تركيز",
            donePrefix = "تم.",
            waitPrefix = "مطلوب تأكيد.",
            systemPromptHint = "Respond in the fewest possible words in Arabic."
        ),
        Persona(
            id = "tech",
            emoji = "💻",
            title = "المبرمج العبقري",
            tag = "بيفهم ADB و MCP والأتمتة",
            donePrefix = "OK • 0 errors.",
            waitPrefix = "Guardrail triggered.",
            systemPromptHint = "Respond concisely with technical clarity (Arabic + tech terms)."
        )
    )

    val QUICK_COMMANDS = listOf(
        "شغّل الكشاف",
        "هات كود ال OTP",
        "ابعت على واتساب إني هتأخر 10 دقايق",
        "حوّل 500 جنيه لصديق",
        "هات ملف الميزانية من اللابتوب",
        "ابدأ جلسة تركيز 25 دقيقة"
    )

    val SCENARIOS = listOf(
        Scenario("s1", "السوشيال والواتساب", "رد واتساب ذكي بلهجتك", "ابعت على واتساب إني هتأخر 10 دقايق", "يفتح Intent واتساب مباشرة ويجهز الرسالة ويستنى لمستك الأخيرة قبل الإرسال.", "أمر محلي • 0 توكن"),
        Scenario("s2", "السوشيال والواتساب", "تلخيص جروبات الشغل والصحاب", "لخصلي الإشعارات المهمة", "يقرأ إشعارات اليوم محلياً ويطلعلك الخلاصة في 3 سطور.", "رادار الإشعارات • 0 توكن"),
        Scenario("s3", "الفلوس والأمان", "صيد كود OTP تلقائي", "هات كود ال OTP", "يلقط كود التحقق من SMS أو الإيميل وينسخه للحافظة فوراً.", "رادار محلي • 0 توكن"),
        Scenario("s4", "الفلوس والأمان", "بوابة اللمسة الأخيرة", "حوّل 500 جنيه لصديق", "يوقف أي تحويل أو دفع أو حذف ويطلب تأكيدك قبل التنفيذ.", "درع أمان إلزامي"),
        Scenario("s5", "الفلوس والأمان", "حظر تطبيقات البنوك", "افتح حماية الخصوصية", "يستبعد تطبيقات البنوك وبرامج الباسوردات تماماً من قراءة الشاشة.", "حماية محلية 100%"),
        Scenario("s6", "الشغل والكمبيوتر", "هات ملف من الويندوز", "هات ملف الميزانية من اللابتوب", "جسر LAN/Tailscale يجيبلك ملفاتك أو ملخصها وأنت بره البيت.", "جسر الويندوز • MCP"),
        Scenario("s7", "الشغل والكمبيوتر", "توحيد الكليبورد (موبايل↔PC)", "زامن الحافظة مع الكمبيوتر", "تنسخ رابط أو كود على اللابتوب تلاقيه فوراً على تليفونك.", "جسر الويندوز"),
        Scenario("s8", "الشغل والكمبيوتر", "تحويل إيميل لمهمة في التقويم", "ضيف ميعاد الاجتماع للتقويم", "عبر موصل Google Calendar MCP في ثانية واحدة.", "MCP Hub"),
        Scenario("s9", "المذاكرة والإنتاجية", "سبرنت تركيز بومودورو", "ابدأ جلسة تركيز 25 دقيقة", "يشغّل مود الهدوء + مؤقت 25 دقيقة + عدم الإزعاج.", "Skill Replay • 0 توكن"),
        Scenario("s10", "المذاكرة والإنتاجية", "بحث يوتيوب مباشر للشرح", "افتح يوتيوب ودور على كورس كوتلن", "يطلق Deep Link مباشر لبحث يوتيوب بدون لف ودوران.", "Deep Link • 0 توكن"),
        Scenario("s11", "المذاكرة والإنتاجية", "وضع المعلّم (Visual Guide)", "علمني أعمل ده في التطبيق", "يرسم دوائر وأسهم مضيئة على الشاشة بدل ما يشرح كتابة.", "Accessibility Overlay"),
        Scenario("s12", "البيت والروتين", "ملخص الصبح الذكي", "لخصلي إشعارات النهاردة", "إشعار تلقائي الصبح بأهم الرسائل والمواعيد.", "AI Tasker"),
        Scenario("s13", "البيت والروتين", "كشاف فوري بالصوت", "شغّل الكشاف", "ينور الفلاش في أقل من 200ms بصفر توكن ومن غير نت.", "أمر محلي • 0 توكن"),
        Scenario("s14", "البيت والروتين", "منبه ذكي بالعامية", "ظبط منبه الساعة 7 الصبح", "يفهم لهجتك ويظبط المنبه مباشرة.", "أمر محلي • 0 توكن"),
        Scenario("s15", "أتمتة ومتعة", "سجّل مرة وشغّل ببلاش", "شغّل مهارة محفوظة", "يحفظ خطوات المهام الناجحة ويعيدها لاحقاً بـ 0 توكن.", "Skill Cache"),
        Scenario("s16", "أتمتة ومتعة", "شاشة تانية في الخلفية", "شغّل المهمة في الخلفية", "يخلص مهمته على Virtual Display وأنت بتستخدم موبايلك عادي.", "Android 16+ Ready"),
        Scenario("s17", "أتمتة ومتعة", "شخصيات متنوعة ومكافآت XP", "بدّل شخصية نبض", "5 شخصيات وأوسمة إنجاز وحساب يومي للوقت والتوكن الموفّر.", "Gamification"),
        Scenario("s18", "أتمتة ومتعة", "هزّة الطوارئ (Kill Switch)", "وقف كل حاجة فوراً", "هزة سريعة للموبايل توقف أي حركة للوكيل في لحظتها.", "Accelerometer Sensor")
    )

    val AI_PROVIDERS = listOf(
        AiProviderConfig(
            id = ProviderId.GEMINI,
            name = "Google Gemini",
            badge = "مجاني وسريع",
            defaultModel = "gemini-2.5-flash",
            speedLabel = "0.8s",
            privacyLabel = "سحابي",
            note = "أفضل بداية مجانية ويدعم الصوت اللحظي (Gemini Live).",
            baseUrl = "https://generativelanguage.googleapis.com"
        ),
        AiProviderConfig(
            id = ProviderId.OLLAMA,
            name = "Ollama (محلي / PC)",
            badge = "بلا حدود • $0",
            defaultModel = "qwen2.5-vl:7b",
            speedLabel = "1.4s",
            privacyLabel = "محلي 100%",
            note = "صفر تكلفة، خصوصية كاملة، مفيش أي حدود استخدام!",
            baseUrl = "http://127.0.0.1:11434",
            requiresApiKey = false
        ),
        AiProviderConfig(
            id = ProviderId.OPENROUTER,
            name = "OpenRouter",
            badge = "200+ موديل",
            defaultModel = "google/gemini-2.0-flash-exp:free",
            speedLabel = "1.1s",
            privacyLabel = "سحابي",
            note = "مفتاح واحد لكل الموديلات المجانية والمدفوعة.",
            baseUrl = "https://openrouter.ai/api/v1"
        ),
        AiProviderConfig(
            id = ProviderId.GROQ,
            name = "Groq Ultra-Fast",
            badge = "سرعة صاروخية",
            defaultModel = "llama-3.3-70b-versatile",
            speedLabel = "0.35s",
            privacyLabel = "سحابي",
            note = "استجابة شبه فورية للأوامر النصية وتخطيط الخطوات.",
            baseUrl = "https://api.groq.com/openai/v1"
        ),
        AiProviderConfig(
            id = ProviderId.OPENAI,
            name = "OpenAI ChatGPT",
            badge = "دقة عالية",
            defaultModel = "gpt-4o-mini",
            speedLabel = "1.0s",
            privacyLabel = "سحابي",
            note = "ممتاز مع التعليمات المعقدة وواجهات التطبيقات الصعبة.",
            baseUrl = "https://api.openai.com/v1"
        ),
        AiProviderConfig(
            id = ProviderId.CLAUDE,
            name = "Anthropic Claude",
            badge = "تخطيط عبقري",
            defaultModel = "claude-sonnet-4-20250514",
            speedLabel = "1.3s",
            privacyLabel = "سحابي",
            note = "ملك التخطيط متعدد الخطوات وفهم السياق العميق.",
            baseUrl = "https://api.anthropic.com/v1"
        )
    )

    val IDEAS = listOf(
        "أول ما تفتح يوتيوب، اطلب من نبض يحطلك مؤقت 20 دقيقة عشان ما تتسحلش!",
        "جرّب: «حوّل 500 جنيه لصديق» وشوف إزاي بوابة الأمان بتوقف التنفيذ وتحميك.",
        "وصّل اللابتوب عبر Tailscale واسحَب ملفاتك وأنت في المواصلات بصوتك!",
        "خلّي نبض بشخصية «كوتش الإنتاجية» وقت المذاكرة، و«ابن بلد» في اليوم العادي.",
        "فعّل Skill Replay لأي مهمة بتكررها يومياً عشان تبقى ببلاش للأبد."
    )

    // Generic privacy blocklist for sensitive banking, wallet & password manager apps
    val DEFAULT_PRIVACY_BLOCKLIST = setOf(
        "com.egypt.instapay",
        "com.cib.mobile",
        "com.nbe.mobile",
        "com.banquemisr.bm",
        "com.fawry.myfawry",
        "com.vodafone.cash",
        "com.paypal.android.p2pmobile",
        "com.x8bit.bitwarden",
        "com.agilebits.onepassword",
        "com.google.android.apps.walletnfcrel"
    )
}
