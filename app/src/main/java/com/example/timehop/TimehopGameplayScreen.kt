package com.example.timehop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CartoonOutline
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyTurquoise

@Composable
fun TimehopGameplayScreen(viewModel: TimehopViewModel) {
  val session = viewModel.session ?: return
  val hud by viewModel.hudState.collectAsStateWithLifecycle()
  val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
  val dialogue by viewModel.activeDialogue.collectAsStateWithLifecycle()
  val puzzle by viewModel.activePuzzle.collectAsStateWithLifecycle()
  val completion by viewModel.completion.collectAsStateWithLifecycle()
  val toast by viewModel.toastMessage.collectAsStateWithLifecycle()
  val saveData by viewModel.saveData.collectAsStateWithLifecycle()

  var canvasW by remember { mutableFloatStateOf(0f) }
  var canvasH by remember { mutableFloatStateOf(0f) }
  var showMissionsDrawer by remember { mutableStateOf(false) }

  BackHandler {
    when {
      dialogue != null -> viewModel.closeDialogue()
      puzzle != null -> viewModel.closePuzzle()
      completion != null -> viewModel.navigateTo(TimehopScreen.Worlds)
      isPaused -> viewModel.setPaused(false)
      else -> viewModel.setPaused(true)
    }
  }

  // 60fps Game Loop synced with Display Frame
  LaunchedEffect(session, isPaused, completion) {
    var lastNanos = 0L
    while (true) {
      withFrameNanos { frameNanos ->
        if (lastNanos != 0L && !isPaused && completion == null) {
          val dt = (frameNanos - lastNanos) / 1_000_000_000f
          viewModel.stepPhysics(dt, canvasW, canvasH)
        }
        lastNanos = frameNanos
      }
    }
  }

  val config = LocalConfiguration.current
  val showTouchControls =
    when (saveData.touchMode) {
      TouchMode.ALWAYS_ON -> true
      TouchMode.HIDE -> false
      TouchMode.AUTO -> config.screenWidthDp <= 900 || true
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF14122B))
        .onPreviewKeyEvent { event ->
          val isDown = event.type == KeyEventType.KeyDown
          val isUp = event.type == KeyEventType.KeyUp
          when (event.key) {
            Key.DirectionLeft, Key.A -> {
              if (isDown) viewModel.moveLeft = true else if (isUp) viewModel.moveLeft = false
              true
            }
            Key.DirectionRight, Key.D -> {
              if (isDown) viewModel.moveRight = true else if (isUp) viewModel.moveRight = false
              true
            }
            Key.Spacebar, Key.DirectionUp, Key.W -> {
              if (isDown) viewModel.triggerJump()
              true
            }
            Key.E, Key.Enter -> {
              if (isDown) viewModel.interact()
              true
            }
            Key.Escape, Key.P -> {
              if (isDown) viewModel.setPaused(!isPaused)
              true
            }
            else -> false
          }
        }
  ) {
    // 2D Game Canvas
    Canvas(
      modifier =
        Modifier.fillMaxSize().onSizeChanged { sz ->
          canvasW = sz.width.toFloat()
          canvasH = sz.height.toFloat()
        }
    ) {
      // Read frameTick so Canvas recomposes cleanly on every frame
      @Suppress("UNUSED_VARIABLE")
      val tick = session.frameTick
      val enemiesSnapshot = session.enemyX.indices.map { i -> session.enemyX[i] to session.enemyAlive[i] }
      drawTimehopWorldScene(
        world = session.world,
        charDef = session.charDef,
        playerX = session.playerX,
        playerY = session.playerY,
        playerW = session.playerW,
        playerH = session.playerH,
        playerVx = session.playerVx,
        playerFacing = session.playerFacing,
        playerOnGround = session.playerOnGround,
        playerInvuln = session.playerInvuln,
        camX = session.camX,
        time = session.time,
        puzzleSolved = session.puzzleSolved,
        coinsCollected = session.coinsCollected,
        specialsCollected = session.specialsCollected,
        crystalsCollected = session.crystalsCollected,
        timePartCollected = session.timePartCollected,
        checkpointsActive = session.checkpointsActive,
        enemiesState = enemiesSnapshot,
        particles = session.particles,
      )
    }

    // Top HUD Overlay
    val currentHud = hud
    if (currentHud != null) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              onClick = { viewModel.setPaused(true) },
              shape = CircleShape,
              color = Color.White,
              border = BorderStroke(2.5.dp, CartoonOutline),
              modifier = Modifier.size(48.dp).testTag("btn_pause"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("⏸", fontSize = 18.sp, fontWeight = FontWeight.Bold)
              }
            }
            StatBadge("❤️".repeat(currentHud.hearts.coerceAtLeast(1)))
          }

          Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            StatBadge("🪙 ${currentHud.coins}")
            StatBadge("💎 ${currentHud.crystals}/3")
            StatBadge("${currentHud.world.specialIcon} ${currentHud.specialCount}/${currentHud.world.specials.size}")
            StatBadge("🔧 ${if (currentHud.partCollected) "1/1" else "0/1"}")
          }

          Surface(
            onClick = { showMissionsDrawer = !showMissionsDrawer },
            shape = RoundedCornerShape(50),
            color = SunnyGold,
            border = BorderStroke(2.5.dp, CartoonOutline),
            modifier = Modifier.height(42.dp).testTag("btn_missions_toggle"),
          ) {
            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
              Text("🎯 ${currentHud.missionsDone}/3", style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        AnimatedVisibility(visible = showMissionsDrawer) {
          Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.5.dp, CartoonOutline),
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("${currentHud.world.name} • Lv.${currentHud.world.levelNumber}", style = MaterialTheme.typography.titleMedium)
              currentHud.missions.forEach { m ->
                Text("${if (m.done) "✅" else "⬜"} ${m.text}", style = MaterialTheme.typography.bodyMedium)
              }
              Text(
                "${if (currentHud.partCollected) "✅" else "⬜"} Bonus Part: ${currentHud.world.timePart.name}",
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }

        AnimatedVisibility(visible = toast != null, modifier = Modifier.align(Alignment.CenterHorizontally)) {
          Surface(
            color = CartoonOutline,
            shape = RoundedCornerShape(50),
            modifier = Modifier.padding(top = 8.dp),
          ) {
            Text(
              text = toast.orEmpty(),
              color = Color.White,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
        }
      }

      // Bottom Prompt + Touch Controls
      Column(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        AnimatedVisibility(visible = currentHud.interactLabel != null) {
          Surface(
            color = SunnyGold,
            shape = RoundedCornerShape(50),
            border = BorderStroke(2.5.dp, CartoonOutline),
            modifier = Modifier.padding(bottom = 10.dp),
          ) {
            Text(
              text = "${currentHud.interactLabel.orEmpty()} — Tap ★ or E",
              style = MaterialTheme.typography.labelLarge,
              color = CartoonOutline,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        if (showTouchControls) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              HoldTouchButton(
                label = "◀",
                bgColor = Color.White.copy(alpha = 0.88f),
                textColor = CartoonOutline,
                onPressChanged = { viewModel.moveLeft = it },
                tag = "ctrl_left",
              )
              HoldTouchButton(
                label = "▶",
                bgColor = Color.White.copy(alpha = 0.88f),
                textColor = CartoonOutline,
                onPressChanged = { viewModel.moveRight = it },
                tag = "ctrl_right",
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              TapTouchButton(
                label = "★",
                bgColor = SunnyGold.copy(alpha = 0.94f),
                textColor = CartoonOutline,
                onTap = { viewModel.interact() },
                tag = "ctrl_action",
              )
              TapTouchButton(
                label = "▲",
                bgColor = SunnyTurquoise.copy(alpha = 0.94f),
                textColor = Color.White,
                onTap = { viewModel.triggerJump() },
                tag = "ctrl_jump",
              )
            }
          }
        }
      }
    }

    // Modals
    if (isPaused && dialogue == null && puzzle == null && completion == null) {
      PauseModal(
        onResume = { viewModel.setPaused(false) },
        onRestart = { viewModel.startWorld(session.world.id) },
        onWorlds = { viewModel.navigateTo(TimehopScreen.Worlds) },
        onMenu = { viewModel.navigateTo(TimehopScreen.Menu) },
      )
    }

    dialogue?.let { npc ->
      DialogueModal(npc = npc, onClose = { viewModel.closeDialogue() })
    }

    puzzle?.let { pz ->
      PuzzleModal(
        puzzle = pz,
        audio = viewModel.audio,
        onSolved = { viewModel.onPuzzleSolved() },
        onClose = { viewModel.closePuzzle() },
      )
    }

    completion?.let { sum ->
      CompletionModal(
        summary = sum,
        onNextWorld = { sum.nextWorld?.let { viewModel.startWorld(it.id) } },
        onReplay = { viewModel.startWorld(sum.world.id) },
        onWorlds = { viewModel.navigateTo(TimehopScreen.Worlds) },
      )
    }
  }
}

@Composable
private fun HoldTouchButton(
  label: String,
  bgColor: Color,
  textColor: Color,
  onPressChanged: (Boolean) -> Unit,
  tag: String,
) {
  var pressed by remember { mutableStateOf(false) }
  Surface(
    shape = CircleShape,
    color = if (pressed) Color(0xFFFFF3B0) else bgColor,
    border = BorderStroke(3.dp, CartoonOutline),
    shadowElevation = if (pressed) 1.dp else 5.dp,
    modifier =
      Modifier.size(68.dp)
        .testTag(tag)
        .pointerInput(Unit) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            pressed = true
            onPressChanged(true)
            waitForUpOrCancellation()
            pressed = false
            onPressChanged(false)
          }
        },
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(label, fontSize = 24.sp, fontWeight = FontWeight.Black, color = textColor)
    }
  }
}

@Composable
private fun TapTouchButton(
  label: String,
  bgColor: Color,
  textColor: Color,
  onTap: () -> Unit,
  tag: String,
) {
  var pressed by remember { mutableStateOf(false) }
  Surface(
    shape = CircleShape,
    color = if (pressed) Color(0xFFFFF3B0) else bgColor,
    border = BorderStroke(3.dp, CartoonOutline),
    shadowElevation = if (pressed) 1.dp else 5.dp,
    modifier =
      Modifier.size(68.dp)
        .testTag(tag)
        .pointerInput(Unit) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            pressed = true
            onTap()
            waitForUpOrCancellation()
            pressed = false
          }
        },
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(label, fontSize = 24.sp, fontWeight = FontWeight.Black, color = textColor)
    }
  }
}
