package com.example.data

import android.content.Context
import com.example.model.GraphicsQuality
import com.example.model.PlayerSaveState
import org.json.JSONArray
import org.json.JSONObject

class SaveManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PlayerSaveState {
        val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return PlayerSaveState()
        return runCatching {
            val json = JSONObject(raw)
            val starsObj = json.optJSONObject("levelStars") ?: JSONObject()
            val starsMap = mutableMapOf<Int, Int>()
            starsObj.keys().forEach { key ->
                key.toIntOrNull()?.let { lvl ->
                    starsMap[lvl] = starsObj.optInt(key, 0).coerceIn(0, 3)
                }
            }

            PlayerSaveState(
                coins = json.optInt("coins", 1200).coerceAtLeast(0),
                gems = json.optInt("gems", 1).coerceAtLeast(0),
                bestClassicScore = json.optInt("bestClassicScore", 0).coerceAtLeast(0),
                bestTimeAttackScore = json.optInt("bestTimeAttackScore", 0).coerceAtLeast(0),
                bestEndlessScore = json.optInt("bestEndlessScore", 0).coerceAtLeast(0),
                unlockedLevel = json.optInt("unlockedLevel", 1).coerceIn(1, 50),
                levelStars = starsMap,
                totalLevelsCompleted = json.optInt("totalLevelsCompleted", 0).coerceAtLeast(0),
                totalCoinsEarned = json.optInt("totalCoinsEarned", 0).coerceAtLeast(0),
                ownedBalls = json.optJSONArray("ownedBalls").toStringSet(setOf("classic_white", "neon_blue")),
                equippedBall = json.optString("equippedBall", "neon_blue"),
                ownedTrails = json.optJSONArray("ownedTrails").toStringSet(setOf("cyan_glow")),
                equippedTrail = json.optString("equippedTrail", "cyan_glow"),
                ownedThemes = json.optJSONArray("ownedThemes").toStringSet(setOf("cyber_navy")),
                equippedTheme = json.optString("equippedTheme", "cyber_navy"),
                claimedAchievements = json.optJSONArray("claimedAchievements").toStringSet(emptySet()),
                dailyStreak = json.optInt("dailyStreak", 0).coerceIn(0, 7),
                lastDailyClaimEpochDay = json.optLong("lastDailyClaimEpochDay", -1L),
                musicEnabled = json.optBoolean("musicEnabled", true),
                sfxEnabled = json.optBoolean("sfxEnabled", true),
                vibrationEnabled = json.optBoolean("vibrationEnabled", true),
                rotationSensitivity = json.optDouble("rotationSensitivity", 0.72).toFloat().coerceIn(0.3f, 1.0f),
                graphicsQuality = runCatching {
                    GraphicsQuality.valueOf(json.optString("graphicsQuality", GraphicsQuality.HIGH.name))
                }.getOrDefault(GraphicsQuality.HIGH),
                language = json.optString("language", "English"),
                fastestClearSec = json.optDouble("fastestClearSec", 999.0).toFloat(),
                noDamageClears = json.optInt("noDamageClears", 0).coerceAtLeast(0)
            )
        }.getOrDefault(PlayerSaveState())
    }

    fun save(state: PlayerSaveState) {
        val json = JSONObject().apply {
            put("coins", state.coins)
            put("gems", state.gems)
            put("bestClassicScore", state.bestClassicScore)
            put("bestTimeAttackScore", state.bestTimeAttackScore)
            put("bestEndlessScore", state.bestEndlessScore)
            put("unlockedLevel", state.unlockedLevel)
            put("levelStars", JSONObject().apply {
                state.levelStars.forEach { (lvl, stars) -> put(lvl.toString(), stars) }
            })
            put("totalLevelsCompleted", state.totalLevelsCompleted)
            put("totalCoinsEarned", state.totalCoinsEarned)
            put("ownedBalls", JSONArray(state.ownedBalls.toList()))
            put("equippedBall", state.equippedBall)
            put("ownedTrails", JSONArray(state.ownedTrails.toList()))
            put("equippedTrail", state.equippedTrail)
            put("ownedThemes", JSONArray(state.ownedThemes.toList()))
            put("equippedTheme", state.equippedTheme)
            put("claimedAchievements", JSONArray(state.claimedAchievements.toList()))
            put("dailyStreak", state.dailyStreak)
            put("lastDailyClaimEpochDay", state.lastDailyClaimEpochDay)
            put("musicEnabled", state.musicEnabled)
            put("sfxEnabled", state.sfxEnabled)
            put("vibrationEnabled", state.vibrationEnabled)
            put("rotationSensitivity", state.rotationSensitivity.toDouble())
            put("graphicsQuality", state.graphicsQuality.name)
            put("language", state.language)
            put("fastestClearSec", state.fastestClearSec.toDouble())
            put("noDamageClears", state.noDamageClears)
        }
        prefs.edit().putString(KEY_SAVE_JSON, json.toString()).apply()
    }

    private fun JSONArray?.toStringSet(fallback: Set<String>): Set<String> {
        if (this == null) return fallback
        val result = mutableSetOf<String>()
        for (i in 0 until length()) {
            val v = optString(i)
            if (v.isNotBlank()) result.add(v)
        }
        return if (result.isEmpty()) fallback else result
    }

    companion object {
        private const val PREFS_NAME = "hexa_ball_escape_save"
        private const val KEY_SAVE_JSON = "save_state_v1"
    }
}
