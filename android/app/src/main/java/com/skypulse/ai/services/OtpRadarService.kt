package com.skypulse.ai.services

import android.app.Notification
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.skypulse.ai.SkyPulseApp
import com.skypulse.ai.core.OtpEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class OtpRadarService : NotificationListenerService() {

    private val otpHintRegex = Regex("(otp|code|verification|كود|رمز|تحقق|سري)", RegexOption.IGNORE_CASE)
    private val digitsRegex = Regex("\\b(\\d{4,8})\\b")

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val combined = "$title $text"

        if (!otpHintRegex.containsMatchIn(combined)) return
        val code = digitsRegex.find(combined)?.groupValues?.getOrNull(1) ?: return

        val event = OtpEvent(
            code = code,
            sourcePackage = sbn.packageName.orEmpty(),
            timestampMs = System.currentTimeMillis()
        )
        _latestOtp.value = event

        // Copy directly to clipboard locally (0 tokens, stays on device)
        runCatching {
            val cb = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("SkyPulse OTP", code))
        }
        runCatching { SkyPulseApp.instance.recordOtpIntercepted() }
    }

    companion object {
        private val _latestOtp = MutableStateFlow<OtpEvent?>(null)
        val latestOtp: StateFlow<OtpEvent?> = _latestOtp
    }
}
