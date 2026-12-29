# نبض • SkyPulse AI

مشروع متكامل (خالي تماماً من أي بيانات شخصية) يضم ثلاثة أجزاء تعمل معاً:

> **تحميل ملف الـ APK مباشرة:** [SkyPulseAI-v1.0.0-debug.apk](https://github.com/yousefelrayes1/skypulse-ai/raw/main/releases/SkyPulseAI-v1.0.0-debug.apk) (16 MB)

1. **تطبيق أندرويد حقيقي (`android/`)** — Kotlin + Jetpack Compose (RTL عربي)
   - المحرك الهجين (`HybridEngine`): أوامر محلية بـ 0 توكن (كشاف، منبه، يوتيوب، رادار OTP)، إعادة تشغيل المهارات المحفوظة (`SkillCacheStore`)، بوابة الأمان (`SafetyGateManager`)، وجسر الكمبيوتر (`PcBridgeClient`).
   - خدمة إمكانية الوصول (`SkyPulseAccessibilityService`): قراءة هيكل الشاشة (XML) مع احترام قائمة حظر تطبيقات البنوك وكلمات المرور.
   - رادار التحقق (`OtpRadarService`): `NotificationListenerService` يلتقط أكواد OTP محلياً بـ 0 توكن وينسخها للحافظة.
   - كرة نبض العائمة (`FloatingOrbService`): Overlay قابل للتفعيل بصلاحية `SYSTEM_ALERT_WINDOW`.
   - هزّة الطوارئ (`ShakeKillSwitch`): إيقاف فوري عبر حساس التسارع (`Accelerometer`).
   - راوتر 6 مزودي ذكاء (`AiRouter`): Gemini, Ollama (محلي), OpenRouter, Groq, OpenAI, Claude — بمفاتيح اختيارية تُخزَّن محلياً على جهازك فقط.

2. **جسر الويندوز والكمبيوتر (`pc-bridge/`)** — Python FastAPI
   - مصادقة بـ Bearer Token (يتولد تلقائياً في أول تشغيل داخل `.bridge_token`).
   - مزامنة الحافظة (`GET/POST /clipboard`).
   - استعراض وقراءة ملفات المجلد المشترك فقط (`GET /files`, `POST /files/read`) مع حماية ضد Path Traversal.
   - تشغيل تطبيقات من قائمة آمنة فقط وبشرط التأكيد (`POST /apps/launch`).
   - فحص حالة Ollama المحلي (`GET /ollama/status`).

3. **استوديو الويب التفاعلي (`web/index.html` ونسخة الـ Artifact)**
   - محاكي أندرويد حي بمؤشر Skydive + إدخال صوتي عربي + بوابة أمان + إيقاف طوارئ.
   - 18 سيناريو قابل للبحث والتصفية + 5 شخصيات + أوسمة إنجاز وماكينة أفكار.
   - مسجّل المهارات (Skill Cache) مع تصدير/استيراد JSON.
   - حاسبة التوفير وربط اختياري لـ AI داخل ذاكرة الجلسة فقط (لا يُخزَّن أي مفتاح).
   - ربط مباشر مع `pc-bridge/server.py` وإدارة درع الخصوصية.

## التشغيل السريع

### جسر الكمبيوتر (PC Bridge)
```bash
# Linux / macOS
cd pc-bridge && ./start_bridge.sh

# Windows
cd pc-bridge && start_bridge.bat
```

### تطبيق الأندرويد (Android)
افتح مجلد `android/` في Android Studio أو شغّل:
```bash
cd android && gradle :app:assembleDebug
```

## الخصوصية والأمان
- لا يحتوي المشروع على أي بيانات شخصية أو مفاتيح API مضمّنة.
- مفاتيح الذكاء الاصطناعي تُضاف اختيارياً من المستخدم نفسه وتبقى على جهازه فقط.
- أي عملية مالية أو حذف أو إرسال خارجي تمر إلزامياً عبر **بوابة اللمسة الأخيرة**.
