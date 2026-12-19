package com.example.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.ads.AdManager
import com.example.audio.SoundManager
import com.example.data.CatalogData
import com.example.data.SaveManager
import com.example.game.LevelGenerator
import com.example.game.PhysicsEngine
import com.example.game.PhysicsEvent
import com.example.model.AchievementDef
import com.example.model.BallSkin
import com.example.model.GameMode
import com.example.model.GameResult
import com.example.model.GameScreen
import com.example.model.GameplayPhase
import com.example.model.GraphicsQuality
import com.example.model.LevelConfig
import com.example.model.LiveWorldState
import com.example.model.MazeTheme
import com.example.model.PlayerSaveState
import com.example.model.TrailStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.TimeUnit

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveManager = SaveManager(application)
    val soundManager = SoundManager(application)
    val adManager = AdManager(application)

    private val _screen = MutableStateFlow(GameScreen.SPLASH)
    val screen: StateFlow<GameScreen> = _screen.asStateFlow()

    private val _save = MutableStateFlow(saveManager.load())
    val save: StateFlow<PlayerSaveState> = _save.asStateFlow()

    private val _activeMode = MutableStateFlow(GameMode.CLASSIC)
    val activeMode: StateFlow<GameMode> = _activeMode.asStateFlow()

    private val _currentLevel = MutableStateFlow(LevelGenerator.getClassicLevel(1))
    val currentLevel: StateFlow<LevelConfig> = _currentLevel.asStateFlow()

    private val _world = MutableStateFlow(LiveWorldState())
    val world: StateFlow<LiveWorldState> = _world.asStateFlow()

    private val _phase = MutableStateFlow(GameplayPhase.PLAYING)
    val phase: StateFlow<GameplayPhase> = _phase.asStateFlow()

    private val _result = MutableStateFlow<GameResult?>(null)
    val result: StateFlow<GameResult?> = _result.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var previousScreen: GameScreen = GameScreen.MAIN_MENU
    private var endlessTotalScore = 0
    private var endlessWave = 1

    init {
        val loaded = _save.value
        soundManager.musicEnabled = loaded.musicEnabled
        soundManager.sfxEnabled = loaded.sfxEnabled
        soundManager.vibrationEnabled = loaded.vibrationEnabled
        adManager.initialize()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun finishSplash(activity: Activity?) {
        _screen.value = GameScreen.MAIN_MENU
        if (soundManager.musicEnabled) soundManager.startAmbientMusic()
        activity?.let { adManager.showAppOpenIfReady(it, forceIgnoreCooldown = true) }
    }

    fun onAppForegrounded(activity: Activity) {
        if (_screen.value != GameScreen.SPLASH && _phase.value != GameplayPhase.PLAYING) {
            adManager.showAppOpenIfReady(activity)
        }
    }

    fun navigateTo(target: GameScreen) {
        soundManager.playClick()
        if (_screen.value != target && _screen.value != GameScreen.SPLASH) {
            previousScreen = _screen.value
        }
        _screen.value = target
    }

    fun navigateBack() {
        soundManager.playClick()
        when (_screen.value) {
            GameScreen.GAMEPLAY -> {
                if (_phase.value == GameplayPhase.PLAYING) {
                    _phase.value = GameplayPhase.PAUSED
                } else {
                    _screen.value = GameScreen.MAIN_MENU
                }
            }
            GameScreen.SETTINGS -> {
                _screen.value = if (previousScreen == GameScreen.GAMEPLAY) GameScreen.GAMEPLAY else GameScreen.MAIN_MENU
            }
            GameScreen.MAIN_MENU, GameScreen.SPLASH -> Unit
            else -> _screen.value = GameScreen.MAIN_MENU
        }
    }

    fun startClassic(levelNumber: Int = _save.value.unlockedLevel) {
        soundManager.playClick()
        val lvlNum = levelNumber.coerceIn(1, 50)
        _activeMode.value = GameMode.CLASSIC
        val config = LevelGenerator.getClassicLevel(lvlNum, GameMode.CLASSIC)
        launchLevel(config)
    }

    fun startTimeAttack(levelNumber: Int = 1) {
        soundManager.playClick()
        _activeMode.value = GameMode.TIME_ATTACK
        val config = LevelGenerator.getClassicLevel(levelNumber.coerceIn(1, 50), GameMode.TIME_ATTACK)
        launchLevel(config)
    }

    fun startEndless() {
        soundManager.playClick()
        _activeMode.value = GameMode.ENDLESS
        endlessWave = 1
        endlessTotalScore = 0
        val config = LevelGenerator.generateEndlessWave(endlessWave)
        launchLevel(config, resetScore = 0, wave = 1)
    }

    private fun launchLevel(
        config: LevelConfig,
        resetScore: Int = 0,
        wave: Int = config.levelNumber
    ) {
        _currentLevel.value = config
        _world.value = LiveWorldState(
            ballPos = config.startPos,
            mazeAngleDeg = config.initialRotationDeg,
            remainingTimeSec = config.timeLimitSec,
            score = resetScore,
            waveNumber = wave
        )
        _result.value = null
        _phase.value = GameplayPhase.PLAYING
        _screen.value = GameScreen.GAMEPLAY
    }

    fun pauseGame() {
        if (_phase.value == GameplayPhase.PLAYING) {
            soundManager.playClick()
            _phase.value = GameplayPhase.PAUSED
        }
    }

    fun resumeGame() {
        soundManager.playClick()
        _phase.value = GameplayPhase.PLAYING
    }

    fun restartLevel(activity: Activity? = null) {
        soundManager.playClick()
        val afterRun = _phase.value == GameplayPhase.GAME_OVER || _phase.value == GameplayPhase.VICTORY
        val launch = {
            when (_activeMode.value) {
                GameMode.CLASSIC -> startClassic(_currentLevel.value.levelNumber)
                GameMode.TIME_ATTACK -> startTimeAttack(_currentLevel.value.levelNumber)
                GameMode.ENDLESS -> startEndless()
            }
        }
        if (afterRun && activity != null) {
            adManager.onSessionFinishedShowInterstitial(activity) { launch() }
        } else {
            launch()
        }
    }

    fun openSettingsFromPause() {
        soundManager.playClick()
        previousScreen = GameScreen.GAMEPLAY
        _screen.value = GameScreen.SETTINGS
    }

    fun goHomeFromGame(activity: Activity? = null) {
        soundManager.playClick()
        adManager.onSessionFinishedShowInterstitial(activity) {
            _screen.value = GameScreen.MAIN_MENU
        }
    }

    fun nextLevel(activity: Activity? = null) {
        soundManager.playClick()
        val curr = _currentLevel.value.levelNumber
        adManager.onSessionFinishedShowInterstitial(activity) {
            when (_activeMode.value) {
                GameMode.CLASSIC -> startClassic((curr + 1).coerceAtMost(50))
                GameMode.TIME_ATTACK -> startTimeAttack((curr + 1).coerceAtMost(50))
                GameMode.ENDLESS -> startEndless()
            }
        }
    }

    fun stepPhysics(dt: Float, rotateDir: Float, swipeDeltaDeg: Float) {
        if (_screen.value != GameScreen.GAMEPLAY || _phase.value != GameplayPhase.PLAYING) return

        val saveState = _save.value
        val trail = CatalogData.trailById(saveState.equippedTrail)
        val level = _currentLevel.value
        val isTimed = _activeMode.value == GameMode.TIME_ATTACK

        val step = PhysicsEngine.step(
            level = level,
            current = _world.value,
            dtRaw = dt,
            targetRotateDir = rotateDir,
            swipeDeltaDeg = swipeDeltaDeg,
            sensitivity = saveState.rotationSensitivity,
            isTimedMode = isTimed,
            trailColor = trail.primaryColor,
            particleScale = saveState.graphicsQuality.particleScale
        )

        _world.value = step.state

        for (event in step.events) {
            when (event) {
                is PhysicsEvent.WallBounce -> soundManager.playBounce(event.intensity)
                is PhysicsEvent.CoinCollected -> soundManager.playCoin()
                is PhysicsEvent.TimeBonus -> {
                    soundManager.playTimeBonus()
                    showToast("+${event.seconds.toInt()}s Bonus!")
                }
                is PhysicsEvent.Teleported -> soundManager.playTeleport()
                is PhysicsEvent.HazardHit -> {
                    _world.update { it.copy(tookDamage = true) }
                    soundManager.playGameOver()
                    finishGameOver()
                    return
                }
                PhysicsEvent.TimeExpired -> {
                    soundManager.playGameOver()
                    finishGameOver()
                    return
                }
                PhysicsEvent.ExitReached -> {
                    if (_activeMode.value == GameMode.ENDLESS) {
                        advanceEndlessWave()
                    } else {
                        soundManager.playVictory()
                        finishVictory()
                    }
                    return
                }
            }
        }
    }

    private fun advanceEndlessWave() {
        soundManager.playVictory()
        endlessWave += 1
        val waveBonus = 150 + _world.value.coinsCollectedCount * 10
        endlessTotalScore = _world.value.score + waveBonus
        val bonusCoins = 25 + _world.value.coinsCollectedCount * 5
        updateSave { s ->
            s.copy(
                coins = s.coins + bonusCoins,
                totalCoinsEarned = s.totalCoinsEarned + bonusCoins,
                bestEndlessScore = maxOf(s.bestEndlessScore, endlessTotalScore)
            )
        }
        val nextCfg = LevelGenerator.generateEndlessWave(endlessWave)
        showToast("Wave $endlessWave! +$bonusCoins coins")
        launchLevel(nextCfg, resetScore = endlessTotalScore, wave = endlessWave)
    }

    private fun finishVictory() {
        val level = _currentLevel.value
        val w = _world.value
        val mode = _activeMode.value

        val noDamageBonus = if (!w.tookDamage) 50 else 0
        val speedBonus = if (w.elapsedPlaySec <= level.targetTimeSec) 50 else 0
        val noReviveBonus = if (!w.hasRevived) 25 else 0
        val timeRemainingBonus = if (mode == GameMode.TIME_ATTACK) (w.remainingTimeSec * 8).toInt() else 0
        val finalScore = w.score + 100 + noDamageBonus + speedBonus + noReviveBonus + timeRemainingBonus

        val stars = when {
            w.elapsedPlaySec <= level.targetTimeSec && w.coinsCollectedCount >= 2 && !w.tookDamage -> 3
            w.coinsCollectedCount >= 1 || w.elapsedPlaySec <= level.targetTimeSec * 1.4f -> 2
            else -> 1
        }
        val coinsEarned = 35 + w.coinsCollectedCount * 15 + stars * 10

        var bestScore = finalScore
        updateSave { s ->
            val prevBest = if (mode == GameMode.TIME_ATTACK) s.bestTimeAttackScore else s.bestClassicScore
            bestScore = maxOf(prevBest, finalScore)
            val prevStars = s.levelStars[level.levelNumber] ?: 0
            val newStarsMap = s.levelStars.toMutableMap().apply {
                put(level.levelNumber, maxOf(prevStars, stars))
            }
            val newUnlocked = if (mode == GameMode.CLASSIC && level.levelNumber >= s.unlockedLevel) {
                (level.levelNumber + 1).coerceAtMost(50)
            } else s.unlockedLevel
            s.copy(
                coins = s.coins + coinsEarned,
                totalCoinsEarned = s.totalCoinsEarned + coinsEarned,
                bestClassicScore = if (mode == GameMode.CLASSIC) bestScore else s.bestClassicScore,
                bestTimeAttackScore = if (mode == GameMode.TIME_ATTACK) bestScore else s.bestTimeAttackScore,
                unlockedLevel = newUnlocked,
                levelStars = newStarsMap,
                totalLevelsCompleted = if (prevStars == 0) s.totalLevelsCompleted + 1 else s.totalLevelsCompleted,
                fastestClearSec = minOf(s.fastestClearSec, w.elapsedPlaySec),
                noDamageClears = if (!w.tookDamage) s.noDamageClears + 1 else s.noDamageClears
            )
        }

        _result.value = GameResult(
            isVictory = true,
            mode = mode,
            levelNumber = level.levelNumber,
            score = finalScore,
            bestScore = bestScore,
            coinsEarned = coinsEarned,
            elapsedSec = w.elapsedPlaySec,
            stars = stars,
            usedRevive = w.hasRevived,
            tookDamage = w.tookDamage
        )
        _phase.value = GameplayPhase.VICTORY
    }

    private fun finishGameOver() {
        val level = _currentLevel.value
        val w = _world.value
        val mode = _activeMode.value
        val finalScore = w.score
        val coinsEarned = w.coinsCollectedCount * 5
        var bestScore = finalScore

        updateSave { s ->
            bestScore = when (mode) {
                GameMode.CLASSIC -> maxOf(s.bestClassicScore, finalScore)
                GameMode.TIME_ATTACK -> maxOf(s.bestTimeAttackScore, finalScore)
                GameMode.ENDLESS -> maxOf(s.bestEndlessScore, finalScore)
            }
            s.copy(
                coins = s.coins + coinsEarned,
                totalCoinsEarned = s.totalCoinsEarned + coinsEarned,
                bestClassicScore = if (mode == GameMode.CLASSIC) bestScore else s.bestClassicScore,
                bestTimeAttackScore = if (mode == GameMode.TIME_ATTACK) bestScore else s.bestTimeAttackScore,
                bestEndlessScore = if (mode == GameMode.ENDLESS) bestScore else s.bestEndlessScore
            )
        }

        _result.value = GameResult(
            isVictory = false,
            mode = mode,
            levelNumber = level.levelNumber,
            score = finalScore,
            bestScore = bestScore,
            coinsEarned = coinsEarned,
            elapsedSec = w.elapsedPlaySec,
            stars = 0,
            usedRevive = w.hasRevived,
            tookDamage = true,
            waveReached = endlessWave
        )
        _phase.value = GameplayPhase.GAME_OVER
    }

    fun watchAdToRevive(activity: Activity?) {
        soundManager.playClick()
        adManager.showRewarded(
            activity = activity,
            onRewardEarned = {
                val cfg = _currentLevel.value
                _world.update {
                    it.copy(
                        ballPos = cfg.startPos,
                        ballVel = com.example.model.Vec2(0f, 0f),
                        remainingTimeSec = if (_activeMode.value == GameMode.TIME_ATTACK) maxOf(it.remainingTimeSec, 15f) else it.remainingTimeSec,
                        hasRevived = true,
                        hitFlashAlpha = 0f
                    )
                }
                _result.value = null
                _phase.value = GameplayPhase.PLAYING
                showToast("Revived! Keep escaping!")
            },
            onUnavailable = {
                showToast("Ad not ready yet. Please try again.")
            }
        )
    }

    fun watchAdForDoubleCoins(activity: Activity?) {
        val currentResult = _result.value ?: return
        if (currentResult.doubleCoinsClaimed) return
        soundManager.playClick()
        adManager.showRewarded(
            activity = activity,
            onRewardEarned = {
                val bonus = currentResult.coinsEarned
                updateSave { s ->
                    s.copy(
                        coins = s.coins + bonus,
                        totalCoinsEarned = s.totalCoinsEarned + bonus
                    )
                }
                _result.value = currentResult.copy(
                    coinsEarned = currentResult.coinsEarned * 2,
                    doubleCoinsClaimed = true
                )
                soundManager.playUnlock()
                showToast("+$bonus Bonus Coins!")
            },
            onUnavailable = {
                showToast("Ad not available right now.")
            }
        )
    }

    fun watchAdForFreeCoins(activity: Activity?) {
        soundManager.playClick()
        adManager.showRewarded(
            activity = activity,
            onRewardEarned = {
                updateSave { s ->
                    s.copy(coins = s.coins + 150, totalCoinsEarned = s.totalCoinsEarned + 150)
                }
                soundManager.playUnlock()
                showToast("+150 Free Coins Added!")
            },
            onUnavailable = {
                showToast("Rewarded ad loading — try again in a moment.")
            }
        )
    }

    // ---- Shop ----

    fun buyOrEquipBall(skin: BallSkin) {
        val s = _save.value
        if (skin.id in s.ownedBalls) {
            soundManager.playClick()
            updateSave { it.copy(equippedBall = skin.id) }
            showToast("${skin.name} equipped!")
        } else if (s.coins >= skin.price) {
            soundManager.playUnlock()
            updateSave {
                it.copy(
                    coins = it.coins - skin.price,
                    ownedBalls = it.ownedBalls + skin.id,
                    equippedBall = skin.id
                )
            }
            showToast("Unlocked ${skin.name}!")
        } else {
            showToast("Need ${skin.price - s.coins} more coins")
        }
    }

    fun buyOrEquipTrail(trail: TrailStyle) {
        val s = _save.value
        if (trail.id in s.ownedTrails) {
            soundManager.playClick()
            updateSave { it.copy(equippedTrail = trail.id) }
            showToast("${trail.name} equipped!")
        } else if (s.coins >= trail.price) {
            soundManager.playUnlock()
            updateSave {
                it.copy(
                    coins = it.coins - trail.price,
                    ownedTrails = it.ownedTrails + trail.id,
                    equippedTrail = trail.id
                )
            }
            showToast("Unlocked ${trail.name}!")
        } else {
            showToast("Need ${trail.price - s.coins} more coins")
        }
    }

    fun buyOrEquipTheme(theme: MazeTheme) {
        val s = _save.value
        if (theme.id in s.ownedThemes) {
            soundManager.playClick()
            updateSave { it.copy(equippedTheme = theme.id) }
            showToast("${theme.name} equipped!")
        } else if (s.coins >= theme.price) {
            soundManager.playUnlock()
            updateSave {
                it.copy(
                    coins = it.coins - theme.price,
                    ownedThemes = it.ownedThemes + theme.id,
                    equippedTheme = theme.id
                )
            }
            showToast("Unlocked ${theme.name}!")
        } else {
            showToast("Need ${theme.price - s.coins} more coins")
        }
    }

    // ---- Daily Rewards ----

    fun canClaimDailyReward(): Boolean {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        return _save.value.lastDailyClaimEpochDay != today
    }

    fun nextDailyDayIndex(): Int {
        val s = _save.value
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val diff = today - s.lastDailyClaimEpochDay
        return when {
            s.lastDailyClaimEpochDay < 0L -> 1
            diff == 0L -> s.dailyStreak.coerceIn(1, 7)
            diff == 1L -> if (s.dailyStreak >= 7) 1 else s.dailyStreak + 1
            else -> 1
        }
    }

    fun claimDailyReward() {
        if (!canClaimDailyReward()) {
            showToast("Come back tomorrow for your next reward!")
            return
        }
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val day = nextDailyDayIndex()
        val reward = CatalogData.dailyRewards.find { it.day == day } ?: CatalogData.dailyRewards.first()
        soundManager.playUnlock()
        updateSave { s ->
            s.copy(
                coins = s.coins + reward.coins,
                totalCoinsEarned = s.totalCoinsEarned + reward.coins,
                gems = if (day == 6 || day == 7) s.gems + 1 else s.gems,
                dailyStreak = day,
                lastDailyClaimEpochDay = today
            )
        }
        showToast("Day $day Reward Claimed! +${reward.coins} Coins")
    }

    // ---- Achievements ----

    fun achievementProgress(def: AchievementDef): Int {
        val s = _save.value
        return when (def.id) {
            "first_escape" -> if (s.totalLevelsCompleted >= 1) 1 else 0
            "perfect_explorer" -> s.levelStars.values.count { it == 3 }
            "ten_levels" -> s.totalLevelsCompleted
            "fifty_levels" -> s.totalLevelsCompleted
            "coin_collector" -> s.totalCoinsEarned
            "endless_survivor" -> s.bestEndlessScore
            "speed_master" -> if (s.fastestClearSec <= 8.0f) 1 else 0
            else -> 0
        }.coerceAtMost(def.target)
    }

    fun claimAchievement(def: AchievementDef) {
        val s = _save.value
        if (def.id in s.claimedAchievements) return
        if (achievementProgress(def) < def.target) {
            showToast("Keep playing to unlock this badge!")
            return
        }
        soundManager.playUnlock()
        updateSave {
            it.copy(
                coins = it.coins + def.rewardCoins,
                totalCoinsEarned = it.totalCoinsEarned + def.rewardCoins,
                claimedAchievements = it.claimedAchievements + def.id
            )
        }
        showToast("${def.title} Claimed! +${def.rewardCoins} Coins")
    }

    // ---- Settings ----

    fun toggleMusic(enabled: Boolean) {
        soundManager.musicEnabled = enabled
        updateSave { it.copy(musicEnabled = enabled) }
    }

    fun toggleSfx(enabled: Boolean) {
        soundManager.sfxEnabled = enabled
        if (enabled) soundManager.playClick()
        updateSave { it.copy(sfxEnabled = enabled) }
    }

    fun toggleVibration(enabled: Boolean) {
        soundManager.vibrationEnabled = enabled
        updateSave { it.copy(vibrationEnabled = enabled) }
    }

    fun setSensitivity(value: Float) {
        updateSave { it.copy(rotationSensitivity = value.coerceIn(0.3f, 1.0f)) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        soundManager.playClick()
        updateSave { it.copy(graphicsQuality = quality) }
    }

    fun setLanguage(lang: String) {
        soundManager.playClick()
        updateSave { it.copy(language = lang) }
    }

    private fun updateSave(transform: (PlayerSaveState) -> PlayerSaveState) {
        val updated = transform(_save.value)
        _save.value = updated
        saveManager.save(updated)
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
        adManager.release()
    }
}
