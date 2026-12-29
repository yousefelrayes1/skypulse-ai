package com.skypulse.ai

import android.app.Application
import com.skypulse.ai.core.AiRouter
import com.skypulse.ai.core.HybridEngine
import com.skypulse.ai.core.PcBridgeClient
import com.skypulse.ai.core.SafetyGateManager
import com.skypulse.ai.core.SkillCacheStore

class SkyPulseApp : Application() {

    lateinit var safetyGate: SafetyGateManager
        private set
    lateinit var skillCache: SkillCacheStore
        private set
    lateinit var aiRouter: AiRouter
        private set
    lateinit var pcBridge: PcBridgeClient
        private set
    lateinit var hybridEngine: HybridEngine
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        safetyGate = SafetyGateManager(this)
        skillCache = SkillCacheStore(this)
        aiRouter = AiRouter(this)
        pcBridge = PcBridgeClient(this)
        hybridEngine = HybridEngine(this, safetyGate, skillCache)
    }

    fun recordOtpIntercepted() {
        val current = skillCache.loadStats()
        skillCache.saveStats(
            current.copy(
                xp = current.xp + 20,
                tokensSaved = current.tokensSaved + 1200,
                minutesSaved = current.minutesSaved + 1
            )
        )
    }

    companion object {
        lateinit var instance: SkyPulseApp
            private set
    }
}
