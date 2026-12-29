package com.skypulse.ai.core

data class Persona(
    val id: String,
    val emoji: String,
    val title: String,
    val tag: String,
    val donePrefix: String,
    val waitPrefix: String,
    val systemPromptHint: String
)

data class Scenario(
    val id: String,
    val category: String,
    val title: String,
    val command: String,
    val description: String,
    val routeLabel: String
)

enum class ProviderId {
    GEMINI, OLLAMA, OPENROUTER, GROQ, OPENAI, CLAUDE
}

data class AiProviderConfig(
    val id: ProviderId,
    val name: String,
    val badge: String,
    val defaultModel: String,
    val speedLabel: String,
    val privacyLabel: String,
    val note: String,
    val baseUrl: String,
    val requiresApiKey: Boolean = true
)

data class CachedSkill(
    val id: String,
    val triggerPhrase: String,
    val actionSummary: String,
    val targetNode: String,
    val useCount: Int = 1,
    val savedTokensPerRun: Int = 1600
)

enum class StepTone { INFO, OK, WARN, ERROR }

data class ExecutionStep(
    val id: Long = System.nanoTime(),
    val title: String,
    val detail: String,
    val tone: StepTone = StepTone.INFO
)

enum class RouteKind(val label: String) {
    LOCAL_INTENT("أمر محلي فوري • 0 توكن"),
    OTP_RADAR("رادار الإشعارات • 0 توكن"),
    SKILL_CACHE("Skill Replay • 0 توكن"),
    PC_BRIDGE("جسر الويندوز (LAN/Tailscale)"),
    SAFETY_GATE("درع الأمان • Keep-the-Final-Tap"),
    AI_ROUTER("راوتر الذكاء الهجين (XML + AI)")
}

data class PlannedExecution(
    val command: String,
    val route: RouteKind,
    val targetNode: String,
    val needsApproval: Boolean,
    val approvalReason: String,
    val xpGain: Int,
    val tokensSaved: Int,
    val minutesSaved: Int,
    val successMessage: String,
    val localAction: (() -> Unit)? = null
)

data class SafetyDecision(
    val requiresConfirmation: Boolean,
    val reason: String,
    val riskLevel: String
)

data class OtpEvent(
    val code: String,
    val sourcePackage: String,
    val timestampMs: Long
)

data class GamificationState(
    val xp: Int = 140,
    val tokensSaved: Int = 5400,
    val minutesSaved: Int = 12,
    val commandsExecuted: Int = 4
) {
    val level: Int get() = (xp / 250) + 1
}

data class BadgeItem(
    val emoji: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)
