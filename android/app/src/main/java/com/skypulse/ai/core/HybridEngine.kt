package com.skypulse.ai.core

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock

class HybridEngine(
    private val context: Context,
    private val safetyGate: SafetyGateManager,
    private val skillCache: SkillCacheStore
) {
    private var torchOn = false

    fun plan(command: String, persona: Persona, latestOtp: OtpEvent?): PlannedExecution {
        val cmd = command.trim()
        val safety = safetyGate.evaluate(cmd)

        // 1. Local flashlight toggle (0 tokens)
        if (Regex("كشاف|فلاش|flashlight|torch", RegexOption.IGNORE_CASE).containsMatchIn(cmd)) {
            return PlannedExecution(
                command = cmd,
                route = RouteKind.LOCAL_INTENT,
                targetNode = "torch",
                needsApproval = false,
                approvalReason = "",
                xpGain = 30,
                tokensSaved = 1400,
                minutesSaved = 2,
                successMessage = "${persona.donePrefix} تم تبديل حالة الكشاف في أقل من 200ms 🔦",
                localAction = { toggleTorch() }
            )
        }

        // 2. OTP Radar lookup (0 tokens)
        if (Regex("otp|كود|تحقق", RegexOption.IGNORE_CASE).containsMatchIn(cmd)) {
            val codeText = latestOtp?.code ?: "لا يوجد كود OTP حديث — فعّل رادار الإشعارات."
            return PlannedExecution(
                command = cmd,
                route = RouteKind.OTP_RADAR,
                targetNode = "otp",
                needsApproval = false,
                approvalReason = "",
                xpGain = 30,
                tokensSaved = 1200,
                minutesSaved = 2,
                successMessage = if (latestOtp != null) {
                    "${persona.donePrefix} آخر كود OTP: $codeText (منسوخ للحافظة)"
                } else {
                    codeText
                }
            )
        }

        // 3. Alarm Intent (0 tokens)
        if (Regex("منبه|صحيني|alarm", RegexOption.IGNORE_CASE).containsMatchIn(cmd)) {
            val hour = Regex("(\\d{1,2})").find(cmd)?.value?.toIntOrNull()?.coerceIn(0, 23) ?: 7
            return PlannedExecution(
                command = cmd,
                route = RouteKind.LOCAL_INTENT,
                targetNode = "focus",
                needsApproval = false,
                approvalReason = "",
                xpGain = 30,
                tokensSaved = 1500,
                minutesSaved = 2,
                successMessage = "${persona.donePrefix} فتح ضبط المنبه على الساعة $hour:00",
                localAction = { openAlarm(hour, 0, "منبه نبض") }
            )
        }

        // 4. YouTube search Deep Link (0 tokens)
        if (Regex("يوتيوب|youtube", RegexOption.IGNORE_CASE).containsMatchIn(cmd)) {
            val query = cmd.replace(Regex("افتح|يوتيوب|ودور على|على|youtube", RegexOption.IGNORE_CASE), "").trim()
                .ifBlank { "Kotlin Compose" }
            return PlannedExecution(
                command = cmd,
                route = RouteKind.LOCAL_INTENT,
                targetNode = "focus",
                needsApproval = false,
                approvalReason = "",
                xpGain = 25,
                tokensSaved = 1300,
                minutesSaved = 2,
                successMessage = "${persona.donePrefix} فتح بحث يوتيوب عن «$query»",
                localAction = { openYouTubeSearch(query) }
            )
        }

        // 5. Safety Gate (mandatory confirmation for financial / delete / send)
        if (safety.requiresConfirmation) {
            val target = if (Regex("واتس|رسالة|whatsapp", RegexOption.IGNORE_CASE).containsMatchIn(cmd)) "whatsapp" else "shield"
            return PlannedExecution(
                command = cmd,
                route = RouteKind.SAFETY_GATE,
                targetNode = target,
                needsApproval = true,
                approvalReason = safety.reason,
                xpGain = 40,
                tokensSaved = 1500,
                minutesSaved = 3,
                successMessage = "${persona.donePrefix} تم تنفيذ «$cmd» بعد تأكيدك الأمني."
            )
        }

        // 6. PC Bridge command
        if (Regex("لابتوب|كمبيوتر|ويندوز|ملف|حافظة|pc|bridge", RegexOption.IGNORE_CASE).containsMatchIn(cmd)) {
            return PlannedExecution(
                command = cmd,
                route = RouteKind.PC_BRIDGE,
                targetNode = "pc",
                needsApproval = false,
                approvalReason = "",
                xpGain = 35,
                tokensSaved = 2800,
                minutesSaved = 5,
                successMessage = "${persona.donePrefix} جاري التواصل مع جسر الويندوز 💻"
            )
        }

        // 7. Skill Cache Replay (0 tokens!)
        val cached = skillCache.findMatch(cmd)
        if (cached != null) {
            return PlannedExecution(
                command = cmd,
                route = RouteKind.SKILL_CACHE,
                targetNode = cached.targetNode,
                needsApproval = false,
                approvalReason = "",
                xpGain = 35,
                tokensSaved = cached.savedTokensPerRun,
                minutesSaved = 3,
                successMessage = "${persona.donePrefix} أُعيد تشغيل المهارة المحفوظة «${cached.triggerPhrase}» بـ 0 توكن!"
            )
        }

        // 8. Hybrid AI Router fallback
        return PlannedExecution(
            command = cmd,
            route = RouteKind.AI_ROUTER,
            targetNode = "focus",
            needsApproval = false,
            approvalReason = "",
            xpGain = 30,
            tokensSaved = 1100,
            minutesSaved = 2,
            successMessage = "${persona.donePrefix} تم تحليل الأمر عبر راوتر الذكاء الهجين."
        )
    }

    private fun toggleTorch() {
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            torchOn = !torchOn
            cm.setTorchMode(cameraId, torchOn)
        }
    }

    private fun openAlarm(hour: Int, minute: Int, label: String) {
        runCatching {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun openYouTubeSearch(query: String) {
        runCatching {
            val uri = Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
