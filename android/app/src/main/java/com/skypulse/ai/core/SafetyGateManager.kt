package com.skypulse.ai.core

import android.content.Context

class SafetyGateManager(context: Context) {

    private val prefs = context.getSharedPreferences("skypulse_safety", Context.MODE_PRIVATE)

    private val sensitivePatterns = listOf(
        Regex("حول|حوّل|تحويل|ادفع|دفع|شراء|اشتر|بطاقة|فيزا|transfer|pay|purchase", RegexOption.IGNORE_CASE) to
            "عملية مالية حساسة — تم إيقاف التنفيذ لحين موافقتك.",
        Regex("حذف|امسح|فرمت|إلغاء حساب|delete|remove|wipe|uninstall", RegexOption.IGNORE_CASE) to
            "عملية حذف لا يمكن التراجع عنها — يرجى التأكيد.",
        Regex("ابعت|أرسل|ارسل|رسالة|واتس|ايميل|إيميل|send|email|whatsapp", RegexOption.IGNORE_CASE) to
            "إرسال رسالة خارجية — يتطلب لمستك الأخيرة."
    )

    fun evaluate(command: String): SafetyDecision {
        for ((regex, reason) in sensitivePatterns) {
            if (regex.containsMatchIn(command)) {
                val risk = if (reason.contains("مالية") || reason.contains("حذف")) "HIGH" else "MEDIUM"
                return SafetyDecision(requiresConfirmation = true, reason = reason, riskLevel = risk)
            }
        }
        return SafetyDecision(requiresConfirmation = false, reason = "آمن للتنفيذ التلقائي", riskLevel = "LOW")
    }

    fun getBlockedPackages(): Set<String> {
        return prefs.getStringSet("blocked_packages", SkyPulseData.DEFAULT_PRIVACY_BLOCKLIST)
            ?.toSet()
            ?: SkyPulseData.DEFAULT_PRIVACY_BLOCKLIST
    }

    fun addBlockedPackage(pkg: String) {
        val clean = pkg.trim()
        if (clean.isEmpty()) return
        val updated = getBlockedPackages().toMutableSet()
        updated.add(clean)
        prefs.edit().putStringSet("blocked_packages", updated).apply()
    }

    fun removeBlockedPackage(pkg: String) {
        val updated = getBlockedPackages().toMutableSet()
        updated.remove(pkg)
        prefs.edit().putStringSet("blocked_packages", updated).apply()
    }

    fun isPackageBlocked(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        return getBlockedPackages().contains(packageName)
    }
}
