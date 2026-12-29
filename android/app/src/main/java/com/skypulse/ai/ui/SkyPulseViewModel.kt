package com.skypulse.ai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skypulse.ai.SkyPulseApp
import com.skypulse.ai.core.BadgeItem
import com.skypulse.ai.core.CachedSkill
import com.skypulse.ai.core.ExecutionStep
import com.skypulse.ai.core.GamificationState
import com.skypulse.ai.core.Persona
import com.skypulse.ai.core.PlannedExecution
import com.skypulse.ai.core.ProviderId
import com.skypulse.ai.core.RouteKind
import com.skypulse.ai.core.SkyPulseData
import com.skypulse.ai.core.StepTone
import com.skypulse.ai.services.OtpRadarService
import com.skypulse.ai.services.SkyPulseAccessibilityService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SkyPulseUiState(
    val selectedTab: Int = 0,
    val persona: Persona = SkyPulseData.PERSONAS.first(),
    val commandInput: String = "",
    val activeRouteLabel: String = "في انتظار أمر",
    val activeNode: String? = null,
    val bannerTitle: String = "جاهز ومستني أمرك ⚡",
    val bannerSub: String = "تقدر تقاطعه أو تهزّ الموبايل لإيقاف الطوارئ في أي لحظة.",
    val steps: List<ExecutionStep> = listOf(
        ExecutionStep(
            title = "المحرك الهجين جاهز",
            detail = "اضغط على أي أمر جاهز أو اكتب أمرك وشوف المسار المختار (محلي 0 توكن / Skill Cache / جسر الويندوز / درع الأمان).",
            tone = StepTone.INFO
        )
    ),
    val pendingApproval: PlannedExecution? = null,
    val stats: GamificationState = GamificationState(),
    val cachedSkills: List<CachedSkill> = emptyList(),
    val blockedPackages: Set<String> = emptySet(),
    val selectedProvider: ProviderId = ProviderId.GEMINI,
    val apiKeyInput: String = "",
    val ollamaUrl: String = "http://127.0.0.1:11434",
    val bridgeUrl: String = "http://127.0.0.1:8765",
    val bridgeToken: String = "",
    val bridgeStatus: String = "غير متصل",
    val scenarioSearch: String = "",
    val scenarioCategory: String = "الكل",
    val dailyCommands: Int = 80,
    val ideaIndex: Int = 0
)

class SkyPulseViewModel : ViewModel() {

    private val app get() = SkyPulseApp.instance

    private val _uiState = MutableStateFlow(
        SkyPulseUiState(
            stats = app.skillCache.loadStats(),
            cachedSkills = app.skillCache.loadSkills(),
            blockedPackages = app.safetyGate.getBlockedPackages(),
            selectedProvider = app.aiRouter.getSelectedProvider(),
            apiKeyInput = app.aiRouter.getApiKey(app.aiRouter.getSelectedProvider()),
            ollamaUrl = app.aiRouter.getOllamaUrl(),
            bridgeUrl = app.pcBridge.getBaseUrl(),
            bridgeToken = app.pcBridge.getToken()
        )
    )
    val uiState: StateFlow<SkyPulseUiState> = _uiState

    fun selectTab(index: Int) = _uiState.update { it.copy(selectedTab = index) }

    fun updateCommandInput(text: String) = _uiState.update { it.copy(commandInput = text) }

    fun selectPersona(persona: Persona) {
        _uiState.update {
            it.copy(
                persona = persona,
                bannerTitle = "${persona.emoji} تحولت إلى «${persona.title}»",
                bannerSub = persona.tag
            )
        }
    }

    fun executeCommand(rawCommand: String) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return
        val persona = _uiState.value.persona
        val plan = app.hybridEngine.plan(cmd, persona, OtpRadarService.latestOtp.value)

        _uiState.update {
            it.copy(
                selectedTab = 0,
                commandInput = cmd,
                activeRouteLabel = plan.route.label,
                activeNode = plan.targetNode,
                bannerTitle = "جاري التحليل...",
                bannerSub = plan.route.label,
                pendingApproval = null,
                steps = listOf(
                    ExecutionStep(
                        title = "${persona.emoji} استلام الأمر",
                        detail = "«$cmd»",
                        tone = StepTone.INFO
                    ),
                    ExecutionStep(
                        title = "توجيه ذكي (Smart Route)",
                        detail = "المسار المختار: ${plan.route.label}",
                        tone = StepTone.INFO
                    )
                )
            )
        }

        viewModelScope.launch {
            delay(250)
            if (plan.needsApproval) {
                _uiState.update {
                    it.copy(
                        pendingApproval = plan,
                        bannerTitle = "مستني تأكيدك 🛡️",
                        bannerSub = plan.approvalReason,
                        steps = it.steps + ExecutionStep(
                            title = "🛡️ درع الأمان اشتغل",
                            detail = "${persona.waitPrefix} — ${plan.approvalReason}",
                            tone = StepTone.WARN
                        )
                    )
                }
                return@launch
            }

            if (plan.route == RouteKind.PC_BRIDGE) {
                val filesResult = app.pcBridge.listFiles()
                val detail = filesResult.fold(
                    onSuccess = { files ->
                        if (files.isEmpty()) "تم الاتصال بجسر الويندوز — المجلد المشترك فارغ حالياً."
                        else "ملفات الجسر المتاحة: ${files.take(6).joinToString(" • ")}"
                    },
                    onFailure = { "جسر الويندوز غير متصل حالياً (${app.pcBridge.getBaseUrl()}). شغّل pc-bridge/server.py واضغط فحص." }
                )
                completePlan(plan, detail)
                return@launch
            }

            if (plan.route == RouteKind.AI_ROUTER) {
                val xmlSummary = SkyPulseAccessibilityService.instance?.dumpSafeScreenSummary().orEmpty()
                val aiReply = app.aiRouter.planCommand(cmd, persona, xmlSummary)
                val detail = aiReply.fold(
                    onSuccess = { it },
                    onFailure = { it.message ?: "يعمل بالوضع المحلي بدون مفتاح API." }
                )
                completePlan(plan, detail)
                return@launch
            }

            plan.localAction?.invoke()
            completePlan(plan, plan.successMessage)
        }
    }

    fun resolveApproval(approved: Boolean) {
        val plan = _uiState.value.pendingApproval ?: return
        val persona = _uiState.value.persona
        if (approved) {
            plan.localAction?.invoke()
            _uiState.update { it.copy(pendingApproval = null) }
            completePlan(plan, plan.successMessage)
        } else {
            val nextStats = _uiState.value.stats.copy(xp = _uiState.value.stats.xp + 10)
            app.skillCache.saveStats(nextStats)
            _uiState.update {
                it.copy(
                    pendingApproval = null,
                    stats = nextStats,
                    bannerTitle = "تم الإلغاء بأمان ✋",
                    bannerSub = "خصوصيتك وفلوسك في أمان.",
                    steps = it.steps + ExecutionStep(
                        title = "✋ تم الإلغاء بأمان",
                        detail = "مفيش أي إجراء اتنفذ (+10 XP للوعي الأمني).",
                        tone = StepTone.ERROR
                    )
                )
            }
        }
    }

    fun triggerKillSwitch(source: String = "زر الإيقاف") {
        _uiState.update {
            it.copy(
                pendingApproval = null,
                activeNode = null,
                bannerTitle = "تم الإيقاف الفوري ⛔",
                bannerSub = "أنت دايماً المتحكم ($source).",
                steps = it.steps + ExecutionStep(
                    title = "⛔ Kill Switch",
                    detail = "تم إيقاف المهمة فوراً عبر $source!",
                    tone = StepTone.ERROR
                )
            )
        }
    }

    private fun completePlan(plan: PlannedExecution, detail: String) {
        val old = _uiState.value.stats
        val next = old.copy(
            xp = old.xp + plan.xpGain,
            tokensSaved = old.tokensSaved + plan.tokensSaved,
            minutesSaved = old.minutesSaved + plan.minutesSaved,
            commandsExecuted = old.commandsExecuted + 1
        )
        app.skillCache.saveStats(next)
        _uiState.update {
            it.copy(
                stats = next,
                bannerTitle = it.persona.donePrefix,
                bannerSub = detail,
                steps = it.steps + ExecutionStep(
                    title = "✅ تم التنفيذ بنجاح",
                    detail = "$detail (+${plan.xpGain} XP • وفّرت ${plan.tokensSaved} توكن)",
                    tone = StepTone.OK
                )
            )
        }
    }

    fun saveCustomSkill(trigger: String, summary: String) {
        if (trigger.isBlank() || summary.isBlank()) return
        app.skillCache.saveSkill(trigger, summary)
        _uiState.update { it.copy(cachedSkills = app.skillCache.loadSkills()) }
    }

    fun deleteSkill(id: String) {
        app.skillCache.deleteSkill(id)
        _uiState.update { it.copy(cachedSkills = app.skillCache.loadSkills()) }
    }

    fun selectProvider(id: ProviderId) {
        app.aiRouter.setSelectedProvider(id)
        _uiState.update {
            it.copy(selectedProvider = id, apiKeyInput = app.aiRouter.getApiKey(id))
        }
    }

    fun saveProviderConfig(apiKey: String, ollamaUrl: String) {
        val id = _uiState.value.selectedProvider
        app.aiRouter.setApiKey(id, apiKey)
        app.aiRouter.setOllamaUrl(ollamaUrl)
        _uiState.update { it.copy(apiKeyInput = apiKey, ollamaUrl = ollamaUrl) }
    }

    fun saveAndTestBridge(url: String, token: String) {
        app.pcBridge.setBaseUrl(url)
        app.pcBridge.setToken(token)
        _uiState.update { it.copy(bridgeUrl = url, bridgeToken = token, bridgeStatus = "جاري الفحص...") }
        viewModelScope.launch {
            val res = app.pcBridge.checkHealth()
            _uiState.update {
                it.copy(
                    bridgeStatus = res.getOrElse { err -> "تعذر الاتصال: ${err.message}" }
                )
            }
        }
    }

    fun addBlockedPackage(pkg: String) {
        app.safetyGate.addBlockedPackage(pkg)
        _uiState.update { it.copy(blockedPackages = app.safetyGate.getBlockedPackages()) }
    }

    fun removeBlockedPackage(pkg: String) {
        app.safetyGate.removeBlockedPackage(pkg)
        _uiState.update { it.copy(blockedPackages = app.safetyGate.getBlockedPackages()) }
    }

    fun updateScenarioSearch(q: String) = _uiState.update { it.copy(scenarioSearch = q) }
    fun updateScenarioCategory(cat: String) = _uiState.update { it.copy(scenarioCategory = cat) }
    fun updateDailyCommands(count: Int) = _uiState.update { it.copy(dailyCommands = count) }
    fun spinIdea() = _uiState.update { it.copy(ideaIndex = (it.ideaIndex + 1) % SkyPulseData.IDEAS.size) }

    fun getBadges(): List<BadgeItem> {
        val s = _uiState.value.stats
        return listOf(
            BadgeItem("⚡", "أول نبضة", "نفّذت أول أمر ذكي", s.commandsExecuted >= 1),
            BadgeItem("🪙", "نينجا التوفير", "وفّرت أكثر من 5,000 توكن", s.tokensSaved >= 5000),
            BadgeItem("🛡️", "حارس الأمان", "درع اللمسة الأخيرة مفعّل", true),
            BadgeItem("🚀", "البرق", "نفّذت 8 أوامر فأكثر", s.commandsExecuted >= 8),
            BadgeItem("🧠", "عقول متعددة", "راوتر 6 مزودي ذكاء", true),
            BadgeItem("👑", "ملك الأتمتة", "اوصل للمستوى 3 (500 XP)", s.xp >= 500)
        )
    }
}
