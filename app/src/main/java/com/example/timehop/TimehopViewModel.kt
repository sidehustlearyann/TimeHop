package com.example.timehop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TimehopScreen {
  data object Loading : TimehopScreen
  data object Menu : TimehopScreen
  data object Worlds : TimehopScreen
  data object Characters : TimehopScreen
  data class TimeTravel(val targetWorld: TimeWorld, val fromWorldName: String?) : TimehopScreen
  data object Gameplay : TimehopScreen
  data object Rewards : TimehopScreen
  data object Settings : TimehopScreen
  data object About : TimehopScreen
}

data class MissionProgress(val text: String, val done: Boolean)

data class HudState(
  val world: TimeWorld,
  val hearts: Int = 3,
  val coins: Int = 0,
  val crystals: Int = 0,
  val specialCount: Int = 0,
  val partCollected: Boolean = false,
  val totalPartsBuilt: Int = 0,
  val puzzleSolved: Boolean = false,
  val missions: List<MissionProgress> = emptyList(),
  val missionsDone: Int = 0,
  val interactLabel: String? = null,
)

data class CompletionSummary(
  val world: TimeWorld,
  val nextWorld: TimeWorld?,
  val stars: Int,
  val coinsEarned: Int,
  val crystalsEarned: Int,
  val timePartCollected: Boolean,
  val totalPartsBuilt: Int,
  val missions: List<MissionProgress>,
  val newlyUnlockedWorldName: String?,
)

class RuntimeGameSession(
  val world: TimeWorld,
  val charDef: HeroCharacter,
  initiallyOwnedPart: Boolean,
) {
  var time by mutableFloatStateOf(0f)
  var camX by mutableFloatStateOf(0f)

  var playerX by mutableFloatStateOf(70f)
  var playerY by mutableFloatStateOf(310f)
  val playerW = 34f
  val playerH = 48f
  var playerVx by mutableFloatStateOf(0f)
  var playerVy by mutableFloatStateOf(0f)
  var playerFacing by mutableFloatStateOf(1f)
  var playerOnGround by mutableStateOf(false)
  var coyoteTimer = 0f
  var playerInvuln by mutableFloatStateOf(0f)

  var hearts = 3
  var collectedCoins = 0
  var collectedCrystals = 0
  var specialCount = 0
  var timePartCollected by mutableStateOf(initiallyOwnedPart)
  var puzzleSolved by mutableStateOf(false)
  var reachedPortal = false
  var jumpsMade = 0
  val npcsMet = mutableSetOf<String>()

  var respawnX = 70f
  var respawnY = 310f

  val coinsCollected = MutableList(world.coins.size) { false }
  val specialsCollected = MutableList(world.specials.size) { false }
  val crystalsCollected = MutableList(world.crystals.size) { false }
  val checkpointsActive = MutableList(world.checkpoints.size) { false }
  val enemyX = MutableList(world.enemies.size) { world.enemies[it].x }
  val enemyDir = MutableList(world.enemies.size) { 1f }
  val enemyAlive = MutableList(world.enemies.size) { true }
  val particles = mutableListOf<Particle>()

  var frameTick by mutableIntStateOf(0)
}

class TimehopViewModel(
  private val storage: TimehopStorage,
  val audio: TimehopAudio,
) : ViewModel() {

  private val _saveData = MutableStateFlow(storage.load())
  val saveData: StateFlow<TimehopSaveData> = _saveData.asStateFlow()

  private val _screen = MutableStateFlow<TimehopScreen>(TimehopScreen.Loading)
  val screen: StateFlow<TimehopScreen> = _screen.asStateFlow()

  private val _hudState = MutableStateFlow<HudState?>(null)
  val hudState: StateFlow<HudState?> = _hudState.asStateFlow()

  private val _isPaused = MutableStateFlow(false)
  val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

  private val _activeDialogue = MutableStateFlow<NpcDef?>(null)
  val activeDialogue: StateFlow<NpcDef?> = _activeDialogue.asStateFlow()

  private val _activePuzzle = MutableStateFlow<PuzzleConfig?>(null)
  val activePuzzle: StateFlow<PuzzleConfig?> = _activePuzzle.asStateFlow()

  private val _completion = MutableStateFlow<CompletionSummary?>(null)
  val completion: StateFlow<CompletionSummary?> = _completion.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  var session by mutableStateOf<RuntimeGameSession?>(null)
    private set

  private var lastPlayedEraId: String? = null

  var moveLeft = false
  var moveRight = false
  private var jumpBuffer = 0f

  init {
    val cfg = _saveData.value
    audio.sfxEnabled = cfg.sfxEnabled
    audio.musicEnabled = cfg.musicEnabled

    viewModelScope.launch {
      delay(950)
      if (_screen.value == TimehopScreen.Loading) {
        _screen.value = TimehopScreen.Menu
      }
    }
  }

  fun navigateTo(target: TimehopScreen) {
    if (target != TimehopScreen.Gameplay) {
      audio.stopMusic()
    }
    _screen.value = target
  }

  fun playNextUnlockedWorld() {
    val data = _saveData.value
    val nextUnfinished =
      TimehopWorlds.worlds.firstOrNull {
        (it.id in data.unlockedWorlds || data.unlockAllWorlds) && !(data.worldProgress[it.id]?.completed ?: false)
      }
    val target =
      nextUnfinished
        ?: TimehopWorlds.worlds.lastOrNull { it.id in data.unlockedWorlds || data.unlockAllWorlds }
        ?: TimehopWorlds.worlds.first()
    startWorld(target.id)
  }

  fun startWorld(worldId: String, forceTimeTravelAnim: Boolean = false) {
    val world = TimehopWorlds.worlds.firstOrNull { it.id == worldId } ?: TimehopWorlds.worlds.first()
    val shouldAnimate = forceTimeTravelAnim || lastPlayedEraId != world.worldGroupId
    if (shouldAnimate) {
      val prevName = lastPlayedEraId?.let { TimehopWorlds.eraFor(it).name } ?: "Home Lab"
      audio.stopMusic()
      audio.playWin()
      _screen.value = TimehopScreen.TimeTravel(targetWorld = world, fromWorldName = prevName)
    } else {
      beginGameplayNow(world)
    }
  }

  fun beginGameplayNow(world: TimeWorld) {
    val charDef =
      TimehopCatalog.characters.firstOrNull { it.id == _saveData.value.selectedCharacter }
        ?: TimehopCatalog.characters.first()

    lastPlayedEraId = world.worldGroupId
    moveLeft = false
    moveRight = false
    jumpBuffer = 0f
    _isPaused.value = false
    _activeDialogue.value = null
    _activePuzzle.value = null
    _completion.value = null

    val ownsPart = world.timePart.id in _saveData.value.collectedParts
    val newSession = RuntimeGameSession(world, charDef, ownsPart)
    session = newSession
    syncHud(newSession)
    _screen.value = TimehopScreen.Gameplay
    audio.startEraMusic(world.worldGroupId)
  }

  fun triggerJump() {
    jumpBuffer = 0.14f
  }

  fun setPaused(paused: Boolean) {
    _isPaused.value = paused
  }

  fun closeDialogue() {
    _activeDialogue.value = null
    _isPaused.value = false
  }

  fun closePuzzle() {
    _activePuzzle.value = null
    _isPaused.value = false
  }

  fun onPuzzleSolved() {
    val s = session ?: return
    s.puzzleSolved = true
    spawnParticles(s, s.world.puzzleConsole.x, s.world.puzzleConsole.y + 20f, Color(0xFF6BCB3D), 14)
    _activePuzzle.value = null
    _isPaused.value = false
    audio.playPuzzleWin()
    showToast("Puzzle Solved! Path Opened!")
    syncHud(s)
  }

  fun interact() {
    val s = session ?: return
    val cx = s.playerX + s.playerW / 2f
    val cy = s.playerY + s.playerH / 2f

    val nearbyNpc = s.world.npcs.firstOrNull { hypot(cx - it.x, cy - (it.y - 24f)) < 68f }
    if (nearbyNpc != null) {
      s.npcsMet.add(nearbyNpc.id)
      _isPaused.value = true
      audio.playClick()
      _activeDialogue.value = nearbyNpc
      return
    }

    val pc = s.world.puzzleConsole
    if (!s.puzzleSolved && hypot(cx - pc.x, cy - (pc.y + 24f)) < 68f) {
      _isPaused.value = true
      audio.playClick()
      _activePuzzle.value = pc
      return
    }

    val pt = s.world.portal
    if (hypot(cx - pt.x, cy - (pt.y - 44f)) < 70f) {
      completeCurrentWorld(s)
    }
  }

  fun stepPhysics(dtRaw: Float, viewportW: Float, viewportH: Float) {
    val s = session ?: return
    if (_isPaused.value || _completion.value != null) return

    val dt = dtRaw.coerceIn(0.001f, 0.035f)
    s.time += dt
    if (s.playerInvuln > 0f) s.playerInvuln -= dt
    if (jumpBuffer > 0f) jumpBuffer -= dt

    val moveSpeed = 290f
    if (moveLeft && !moveRight) {
      s.playerVx = -moveSpeed
      s.playerFacing = -1f
    } else if (moveRight && !moveLeft) {
      s.playerVx = moveSpeed
      s.playerFacing = 1f
    } else {
      s.playerVx *= 0.72f
      if (kotlin.math.abs(s.playerVx) < 8f) s.playerVx = 0f
    }

    if (s.playerOnGround) {
      s.coyoteTimer = 0.12f
    } else if (s.coyoteTimer > 0f) {
      s.coyoteTimer -= dt
    }

    if (jumpBuffer > 0f && s.coyoteTimer > 0f) {
      s.playerVy = -590f
      s.playerOnGround = false
      s.coyoteTimer = 0f
      jumpBuffer = 0f
      s.jumpsMade += 1
      spawnParticles(s, s.playerX + s.playerW / 2f, s.playerY + s.playerH, Color.White, 5)
      audio.playJump()
    }

    s.playerVy = min(820f, s.playerVy + s.world.gravity * dt)

    val solids = buildSolidRects(s)

    // Move X
    s.playerX = (s.playerX + s.playerVx * dt).coerceIn(0f, s.world.width - s.playerW)
    for (r in solids) {
      if (overlap(s.playerX, s.playerY, s.playerW, s.playerH, r.x, r.y, r.w, r.h)) {
        if (s.playerVx > 0f) s.playerX = r.x - s.playerW
        else if (s.playerVx < 0f) s.playerX = r.x + r.w
        s.playerVx = 0f
      }
    }

    // Move Y
    val prevBottom = s.playerY + s.playerH
    s.playerY += s.playerVy * dt
    s.playerOnGround = false
    for (r in solids) {
      if (overlap(s.playerX, s.playerY, s.playerW, s.playerH, r.x, r.y, r.w, r.h)) {
        if (s.playerVy >= 0f && prevBottom <= r.y + 18f) {
          s.playerY = r.y - s.playerH
          s.playerVy = 0f
          s.playerOnGround = true
        } else if (s.playerVy < 0f && s.playerY >= r.y + r.h - 16f) {
          s.playerY = r.y + r.h
          s.playerVy = 0f
        }
      }
    }

    if (s.playerY > 495f) {
      damagePlayer(s, fellInPit = true)
    }

    var hudDirty = false
    val cx = s.playerX + s.playerW / 2f
    val cy = s.playerY + s.playerH / 2f

    // Checkpoints
    s.world.checkpoints.forEachIndexed { idx, cp ->
      if (!s.checkpointsActive[idx] && kotlin.math.abs(cx - cp.x) < 34f && kotlin.math.abs(s.playerY + s.playerH - cp.y) < 60f) {
        s.checkpointsActive[idx] = true
        s.respawnX = cp.x - 16f
        s.respawnY = cp.y - 54f
        spawnParticles(s, cp.x, cp.y - 40f, Color(0xFF6BCB3D), 10)
        audio.playCheckpoint()
        showToast("Checkpoint Reached!")
      }
    }

    // Coins
    s.world.coins.forEachIndexed { idx, c ->
      if (!s.coinsCollected[idx] && hypot(cx - c.x, cy - c.y) < 30f) {
        s.coinsCollected[idx] = true
        s.collectedCoins += 1
        spawnParticles(s, c.x, c.y, Color(0xFFFFCA3A), 7)
        audio.playCoin()
        hudDirty = true
      }
    }

    // Specials
    s.world.specials.forEachIndexed { idx, sp ->
      if (!s.specialsCollected[idx] && hypot(cx - sp.x, cy - sp.y) < 32f) {
        s.specialsCollected[idx] = true
        s.specialCount += 1
        spawnParticles(s, sp.x, sp.y, Color(0xFFFF595E), 10)
        audio.playCoin()
        showToast("Collected ${s.world.specialIcon} (${s.specialCount}/${s.world.specials.size})!")
        hudDirty = true
      }
    }

    // Crystals
    s.world.crystals.forEachIndexed { idx, cr ->
      if (!s.crystalsCollected[idx] && hypot(cx - cr.x, cy - cr.y) < 32f) {
        s.crystalsCollected[idx] = true
        s.collectedCrystals += 1
        spawnParticles(s, cr.x, cr.y, Color(0xFF4CC9F0), 12)
        audio.playCrystal()
        showToast("Time Crystal Found!")
        hudDirty = true
      }
    }

    // Time Machine Part
    val tp = s.world.timePart
    if (!s.timePartCollected && hypot(cx - tp.x, cy - tp.y) < 38f) {
      s.timePartCollected = true
      spawnParticles(s, tp.x, tp.y, Color(0xFFFFCA3A), 16)
      spawnParticles(s, tp.x, tp.y, Color(0xFF00F5D4), 10)
      audio.playPuzzleWin()
      val updated = _saveData.value.copy(collectedParts = _saveData.value.collectedParts + tp.id)
      _saveData.value = updated
      storage.save(updated)
      showToast("🔧 Time Machine Part: ${tp.name}!")
      hudDirty = true
    }

    // Hazards
    if (s.playerInvuln <= 0f) {
      for (hz in s.world.hazards) {
        if (overlap(s.playerX, s.playerY, s.playerW, s.playerH, hz.x, hz.y, hz.w, hz.h)) {
          damagePlayer(s, fellInPit = false)
          hudDirty = true
          break
        }
      }
    }

    // Enemies
    s.world.enemies.forEachIndexed { idx, en ->
      if (s.enemyAlive[idx]) {
        var nx = s.enemyX[idx] + s.enemyDir[idx] * en.speed * dt
        if (nx < en.minX) {
          nx = en.minX
          s.enemyDir[idx] = 1f
        } else if (nx > en.maxX) {
          nx = en.maxX
          s.enemyDir[idx] = -1f
        }
        s.enemyX[idx] = nx

        val ex = nx - 15f
        val ey = en.y - 26f
        if (overlap(s.playerX, s.playerY, s.playerW, s.playerH, ex, ey, 30f, 26f)) {
          if (s.playerVy > 0f && s.playerY + s.playerH - s.playerVy * dt <= ey + 14f) {
            s.enemyAlive[idx] = false
            s.playerVy = -420f
            spawnParticles(s, nx, en.y - 14f, Color(0xFFFFCA3A), 12)
            audio.playJump()
          } else if (s.playerInvuln <= 0f) {
            damagePlayer(s, fellInPit = false)
            hudDirty = true
          }
        }
      }
    }

    // Particles
    val it = s.particles.iterator()
    while (it.hasNext()) {
      val pt = it.next()
      pt.x += pt.vx * dt
      pt.y += pt.vy * dt
      pt.vy += 320f * dt
      pt.life -= dt
      if (pt.life <= 0f) it.remove()
    }

    // Portal
    if (!s.reachedPortal && hypot(cx - s.world.portal.x, cy - (s.world.portal.y - 44f)) < 42f) {
      completeCurrentWorld(s)
      return
    }

    // Camera
    if (viewportW > 0f && viewportH > 0f) {
      val vp = computeTimehopViewport(viewportW, viewportH)
      val targetCam = (cx - vp.logicalW * 0.36f).coerceIn(0f, max(0f, s.world.width - vp.logicalW))
      s.camX += (targetCam - s.camX) * min(1f, dt * 8f)
    }

    // Check interactable label changes
    val label = computeInteractLabel(s)
    if (hudDirty || _hudState.value?.interactLabel != label) {
      syncHud(s, label)
    }

    s.frameTick++
  }

  private fun computeInteractLabel(s: RuntimeGameSession): String? {
    val cx = s.playerX + s.playerW / 2f
    val cy = s.playerY + s.playerH / 2f
    s.world.npcs.firstOrNull { hypot(cx - it.x, cy - (it.y - 24f)) < 68f }?.let {
      return "Talk to ${it.name}"
    }
    val pc = s.world.puzzleConsole
    if (!s.puzzleSolved && hypot(cx - pc.x, cy - (pc.y + 24f)) < 68f) {
      return "Open ${pc.title}"
    }
    val pt = s.world.portal
    if (hypot(cx - pt.x, cy - (pt.y - 44f)) < 70f) {
      return "Enter Time Portal!"
    }
    return null
  }

  private fun completeCurrentWorld(s: RuntimeGameSession) {
    s.reachedPortal = true
    _isPaused.value = true
    audio.playWin()

    val missions = buildMissions(s)
    val missionsDone = missions.count { it.done }
    val stars = if (missionsDone >= 3) 3 else if (missionsDone == 2) 2 else 1
    val coinsEarned = s.collectedCoins + stars * 10
    val nextWorld = TimehopWorlds.worlds.getOrNull(s.world.index + 1)

    val current = _saveData.value
    val prev = current.worldProgress[s.world.id] ?: WorldProgressData()
    val crystalGain = max(0, s.collectedCrystals - prev.crystals)
    val updatedProgress = current.worldProgress.toMutableMap()
    updatedProgress[s.world.id] =
      WorldProgressData(
        stars = max(prev.stars, stars),
        crystals = max(prev.crystals, s.collectedCrystals),
        missionsDone = max(prev.missionsDone, missionsDone),
        completed = true,
      )

    val updatedUnlockedWorlds = current.unlockedWorlds.toMutableSet()
    var newlyUnlockedName: String? = null
    if (nextWorld != null && nextWorld.id !in updatedUnlockedWorlds) {
      updatedUnlockedWorlds.add(nextWorld.id)
      newlyUnlockedName = "${nextWorld.name} • Lv.${nextWorld.levelNumber} (${nextWorld.levelTitle})"
    }

    val updatedParts =
      if (s.timePartCollected) current.collectedParts + s.world.timePart.id else current.collectedParts

    val updated =
      current.copy(
        coins = current.coins + coinsEarned,
        crystals = current.crystals + crystalGain,
        unlockedWorlds = updatedUnlockedWorlds,
        worldProgress = updatedProgress,
        collectedParts = updatedParts,
        totalJumps = current.totalJumps + s.jumpsMade,
        coinsCollected = current.coinsCollected + coinsEarned,
        crystalsCollected = current.crystalsCollected + crystalGain,
        puzzlesSolved = current.puzzlesSolved + (if (s.puzzleSolved) 1 else 0),
        worldsCompleted = updatedProgress.values.count { it.completed },
        npcsMet = current.npcsMet + s.npcsMet.size,
        dailyJumps = current.dailyJumps + s.jumpsMade,
        dailyCoins = current.dailyCoins + coinsEarned,
        dailyWorlds = current.dailyWorlds + 1,
      )
    _saveData.value = updated
    storage.save(updated)

    _completion.value =
      CompletionSummary(
        world = s.world,
        nextWorld = nextWorld,
        stars = stars,
        coinsEarned = coinsEarned,
        crystalsEarned = s.collectedCrystals,
        timePartCollected = s.timePartCollected,
        totalPartsBuilt = updatedParts.size,
        missions = missions,
        newlyUnlockedWorldName = newlyUnlockedName,
      )
  }

  private fun damagePlayer(s: RuntimeGameSession, fellInPit: Boolean) {
    audio.playHurt()
    s.hearts -= 1
    spawnParticles(s, s.playerX + s.playerW / 2f, s.playerY + s.playerH / 2f, Color(0xFFFF595E), 10)
    if (fellInPit || s.hearts <= 0) {
      if (s.hearts <= 0) {
        s.hearts = 3
        showToast("Back to Checkpoint!")
      }
      s.playerX = s.respawnX
      s.playerY = s.respawnY
      s.playerVx = 0f
      s.playerVy = 0f
    } else {
      s.playerVy = -340f
    }
    s.playerInvuln = 1.3f
    syncHud(s)
  }

  private fun buildMissions(s: RuntimeGameSession): List<MissionProgress> =
    listOf(
      MissionProgress(s.world.missions[0].text, s.specialCount >= s.world.specials.size),
      MissionProgress(s.world.missions[1].text, s.puzzleSolved),
      MissionProgress(s.world.missions[2].text, s.reachedPortal),
    )

  private fun syncHud(s: RuntimeGameSession, interactLabel: String? = computeInteractLabel(s)) {
    val missions = buildMissions(s)
    _hudState.value =
      HudState(
        world = s.world,
        hearts = s.hearts,
        coins = s.collectedCoins,
        crystals = s.collectedCrystals,
        specialCount = s.specialCount,
        partCollected = s.timePartCollected,
        totalPartsBuilt = _saveData.value.collectedParts.size,
        puzzleSolved = s.puzzleSolved,
        missions = missions,
        missionsDone = missions.count { it.done },
        interactLabel = interactLabel,
      )
  }

  private fun buildSolidRects(s: RuntimeGameSession): List<PlatformRect> {
    val list = mutableListOf<PlatformRect>()
    s.world.groundSegments.forEach { list.add(PlatformRect(it.x, 370f, it.w, 140f)) }
    list.addAll(s.world.platforms)
    s.world.puzzleBridge?.let { if (s.puzzleSolved) list.add(PlatformRect(it.x, it.y, it.w, it.h)) }
    s.world.puzzleDoor?.let { if (!s.puzzleSolved) list.add(PlatformRect(it.x, it.y, it.w, it.h)) }
    return list
  }

  private fun overlap(ax: Float, ay: Float, aw: Float, ah: Float, bx: Float, by: Float, bw: Float, bh: Float): Boolean =
    ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by

  private fun spawnParticles(s: RuntimeGameSession, x: Float, y: Float, color: Color, count: Int) {
    for (i in 0 until count) {
      val ang = (2.0 * PI * i) / count + 0.2
      val spd = 70f + (i % 4) * 30f
      s.particles.add(
        Particle(
          x = x,
          y = y,
          vx = (cos(ang) * spd).toFloat(),
          vy = (sin(ang) * spd).toFloat() - 40f,
          size = 4f,
          color = color,
          life = 0.45f,
          maxLife = 0.45f,
        )
      )
    }
  }

  private fun showToast(msg: String) {
    _toastMessage.value = msg
    viewModelScope.launch {
      delay(2200)
      if (_toastMessage.value == msg) _toastMessage.value = null
    }
  }

  // Progression & Settings Actions
  fun selectOrUnlockHero(hero: HeroCharacter) {
    val cur = _saveData.value
    if (hero.id in cur.unlockedCharacters) {
      val next = cur.copy(selectedCharacter = hero.id)
      _saveData.value = next
      storage.save(next)
      audio.playClick()
    } else if (cur.coins >= hero.costCoins) {
      val next =
        cur.copy(
          coins = cur.coins - hero.costCoins,
          unlockedCharacters = cur.unlockedCharacters + hero.id,
          selectedCharacter = hero.id,
        )
      _saveData.value = next
      storage.save(next)
      audio.playPuzzleWin()
    } else {
      audio.playHurt()
    }
  }

  fun unlockEraWithCoins(era: EraGroup) {
    val cur = _saveData.value
    val firstLevelId = "${era.id}_1"
    if (cur.coins >= era.unlockCostCoins) {
      val next =
        cur.copy(
          coins = cur.coins - era.unlockCostCoins,
          unlockedWorlds = cur.unlockedWorlds + firstLevelId,
        )
      _saveData.value = next
      storage.save(next)
      audio.playPuzzleWin()
    } else {
      audio.playHurt()
    }
  }

  fun dailyChallenges(): List<DailyChallengeItem> {
    val d = _saveData.value
    return listOf(
      DailyChallengeItem("d_jump", "Springy Feet", "Jump 15 times today", 15, d.dailyJumps, 20, "d_jump" in d.claimedDailies),
      DailyChallengeItem("d_coins", "Coin Dash", "Collect 12 coins today", 12, d.dailyCoins, 25, "d_coins" in d.claimedDailies),
      DailyChallengeItem("d_world", "Era Hopper", "Finish 1 level today", 1, d.dailyWorlds, 35, "d_world" in d.claimedDailies),
    )
  }

  fun statFor(key: String): Int {
    val d = _saveData.value
    return when (key) {
      "totalJumps" -> d.totalJumps
      "coinsCollected" -> d.coinsCollected
      "worldsCompleted" -> d.worldsCompleted
      "puzzlesSolved" -> d.puzzlesSolved
      "crystalsCollected" -> d.crystalsCollected
      "partsCollected" -> d.collectedParts.size
      else -> 0
    }
  }

  fun claimDaily(item: DailyChallengeItem) {
    val cur = _saveData.value
    if (item.claimed || item.current < item.target) return
    val next = cur.copy(coins = cur.coins + item.rewardCoins, claimedDailies = cur.claimedDailies + item.id)
    _saveData.value = next
    storage.save(next)
    audio.playCoin()
  }

  fun claimAchievement(ach: AchievementDef) {
    val cur = _saveData.value
    if (ach.id in cur.claimedAchievements || statFor(ach.statKey) < ach.target) return
    val next =
      cur.copy(
        coins = cur.coins + ach.rewardCoins,
        claimedAchievements = cur.claimedAchievements + ach.id,
      )
    _saveData.value = next
    storage.save(next)
    audio.playWin()
  }

  fun updateSettings(
    sfx: Boolean = _saveData.value.sfxEnabled,
    music: Boolean = _saveData.value.musicEnabled,
    touchMode: TouchMode = _saveData.value.touchMode,
    unlockAll: Boolean = _saveData.value.unlockAllWorlds,
  ) {
    audio.sfxEnabled = sfx
    audio.musicEnabled = music
    if (!music) audio.stopMusic()
    val next =
      _saveData.value.copy(
        sfxEnabled = sfx,
        musicEnabled = music,
        touchMode = touchMode,
        unlockAllWorlds = unlockAll,
      )
    _saveData.value = next
    storage.save(next)
  }

  fun resetAllProgress() {
    val fresh = storage.reset()
    _saveData.value = fresh
    audio.sfxEnabled = fresh.sfxEnabled
    audio.musicEnabled = fresh.musicEnabled
    audio.playClick()
  }

  override fun onCleared() {
    super.onCleared()
    audio.release()
  }
}

class TimehopViewModelFactory(
  private val storage: TimehopStorage,
  private val audio: TimehopAudio,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T = TimehopViewModel(storage, audio) as T
}
