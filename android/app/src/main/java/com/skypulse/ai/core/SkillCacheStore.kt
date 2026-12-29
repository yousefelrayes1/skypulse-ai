package com.skypulse.ai.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SkillCacheStore(context: Context) {

    private val prefs = context.getSharedPreferences("skypulse_cache", Context.MODE_PRIVATE)

    fun loadStats(): GamificationState {
        return GamificationState(
            xp = prefs.getInt("xp", 140),
            tokensSaved = prefs.getInt("tokens_saved", 5400),
            minutesSaved = prefs.getInt("minutes_saved", 12),
            commandsExecuted = prefs.getInt("commands_executed", 4)
        )
    }

    fun saveStats(stats: GamificationState) {
        prefs.edit()
            .putInt("xp", stats.xp)
            .putInt("tokens_saved", stats.tokensSaved)
            .putInt("minutes_saved", stats.minutesSaved)
            .putInt("commands_executed", stats.commandsExecuted)
            .apply()
    }

    fun loadSkills(): List<CachedSkill> {
        val raw = prefs.getString("skills_json", null) ?: return defaultSkills()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        CachedSkill(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            triggerPhrase = obj.optString("triggerPhrase"),
                            actionSummary = obj.optString("actionSummary"),
                            targetNode = obj.optString("targetNode", "focus"),
                            useCount = obj.optInt("useCount", 1),
                            savedTokensPerRun = obj.optInt("savedTokensPerRun", 1600)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            defaultSkills()
        }
    }

    fun saveSkill(triggerPhrase: String, actionSummary: String, targetNode: String = "focus"): CachedSkill {
        val clean = triggerPhrase.trim()
        val list = loadSkills().toMutableList()
        val existingIdx = list.indexOfFirst { it.triggerPhrase.equals(clean, ignoreCase = true) }
        val skill = if (existingIdx >= 0) {
            val old = list[existingIdx]
            val updated = old.copy(actionSummary = actionSummary, targetNode = targetNode, useCount = old.useCount + 1)
            list[existingIdx] = updated
            updated
        } else {
            val created = CachedSkill(
                id = UUID.randomUUID().toString().take(8),
                triggerPhrase = clean,
                actionSummary = actionSummary,
                targetNode = targetNode
            )
            list.add(0, created)
            created
        }
        persistSkills(list)
        return skill
    }

    fun findMatch(command: String): CachedSkill? {
        val normalized = command.trim().lowercase()
        return loadSkills().firstOrNull {
            normalized.contains(it.triggerPhrase.lowercase()) ||
                it.triggerPhrase.lowercase().contains(normalized)
        }
    }

    fun incrementUse(id: String) {
        val list = loadSkills().map {
            if (it.id == id) it.copy(useCount = it.useCount + 1) else it
        }
        persistSkills(list)
    }

    fun deleteSkill(id: String) {
        persistSkills(loadSkills().filterNot { it.id == id })
    }

    private fun persistSkills(skills: List<CachedSkill>) {
        val arr = JSONArray()
        skills.forEach { s ->
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("triggerPhrase", s.triggerPhrase)
                    .put("actionSummary", s.actionSummary)
                    .put("targetNode", s.targetNode)
                    .put("useCount", s.useCount)
                    .put("savedTokensPerRun", s.savedTokensPerRun)
            )
        }
        prefs.edit().putString("skills_json", arr.toString()).apply()
    }

    private fun defaultSkills(): List<CachedSkill> = listOf(
        CachedSkill("sk1", "جلسة تركيز", "تفعيل وضع عدم الإزعاج ومؤقت بومودورو 25 دقيقة", "focus", 3, 1900),
        CachedSkill("sk2", "ملخص الصبح", "قراءة إشعارات اليوم وتجميعها محلياً في 3 نقاط", "otp", 2, 1600)
    )
}
