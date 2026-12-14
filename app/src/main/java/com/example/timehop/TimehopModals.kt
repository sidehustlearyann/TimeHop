package com.example.timehop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CartoonOutline
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyTurquoise

@Composable
fun PauseModal(
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onWorlds: () -> Unit,
  onMenu: () -> Unit,
) {
  ModalBackdrop {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text("Game Paused", style = MaterialTheme.typography.headlineMedium)
      Spacer(Modifier.height(16.dp))
      ModalActionButton("▶ Resume", CoralPop, Color.White, onResume)
      Spacer(Modifier.height(10.dp))
      ModalActionButton("🔄 Restart Level", SunnyGold, CartoonOutline, onRestart)
      Spacer(Modifier.height(10.dp))
      ModalActionButton("🌍 World Map", SkyBlue, Color.White, onWorlds)
      Spacer(Modifier.height(10.dp))
      OutlinedButton(
        onClick = onMenu,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.5.dp, CartoonOutline),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Text("🏠 Main Menu", style = MaterialTheme.typography.labelLarge, color = CartoonOutline)
      }
    }
  }
}

@Composable
fun DialogueModal(
  npc: NpcDef,
  onClose: () -> Unit,
) {
  ModalBackdrop {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(npc.avatar, fontSize = 52.sp)
      Spacer(Modifier.height(6.dp))
      Text(npc.name, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
      Spacer(Modifier.height(8.dp))
      Text(
        npc.line,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(18.dp))
      ModalActionButton("Awesome! ✓", SunnyTurquoise, Color.White, onClose)
    }
  }
}

@Composable
fun PuzzleModal(
  puzzle: PuzzleConfig,
  audio: TimehopAudio,
  onSolved: () -> Unit,
  onClose: () -> Unit,
) {
  val shuffledOptions = remember(puzzle.title) { puzzle.sequence.shuffled() }
  var step by remember(puzzle.title) { mutableIntStateOf(0) }
  var feedback by remember(puzzle.title) { mutableStateOf("") }
  val toggleStates = remember(puzzle.title) {
    mutableStateListOf<Boolean>().apply { repeat(puzzle.sequence.size) { add(false) } }
  }

  ModalBackdrop {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(puzzle.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
      Spacer(Modifier.height(6.dp))
      Text(
        puzzle.instruction,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(16.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (puzzle.type == PuzzleType.TOGGLE_ALL) {
          val onIcon = if (puzzle.sequence.firstOrNull() == "⚙️") "✨" else "⚡"
          puzzle.sequence.forEachIndexed { idx, offIcon ->
            val isOn = toggleStates[idx]
            Surface(
              onClick = {
                toggleStates[idx] = !toggleStates[idx]
                audio.playCoin()
                if (toggleStates.all { it }) {
                  feedback = "All Systems Powered! 🎉"
                  onSolved()
                }
              },
              color = if (isOn) Color(0xFFD8F3DC) else Color.White,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(3.dp, if (isOn) MeadowGreen else CartoonOutline),
              modifier = Modifier.size(66.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(if (isOn) onIcon else offIcon, fontSize = 26.sp)
              }
            }
          }
        } else {
          shuffledOptions.forEach { sym ->
            val alreadyPicked = puzzle.sequence.indexOf(sym) < step
            Surface(
              onClick = {
                if (!alreadyPicked) {
                  if (sym == puzzle.sequence[step]) {
                    step++
                    audio.playCoin()
                    if (step >= puzzle.sequence.size) {
                      feedback = "Unlocked! 🎉"
                      onSolved()
                    }
                  } else {
                    audio.playHurt()
                    feedback = "Oops! Try the order from the start!"
                    step = 0
                  }
                }
              },
              color = if (alreadyPicked) Color(0xFFD8F3DC) else Color.White,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(3.dp, if (alreadyPicked) MeadowGreen else CartoonOutline),
              modifier = Modifier.size(66.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(sym, fontSize = 26.sp)
              }
            }
          }
        }
      }

      if (feedback.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Text(feedback, style = MaterialTheme.typography.titleMedium, color = Color(0xFF7B2CBF))
      }

      Spacer(Modifier.height(16.dp))
      OutlinedButton(
        onClick = onClose,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, CartoonOutline),
        modifier = Modifier.height(48.dp),
      ) {
        Text("Close", color = CartoonOutline)
      }
    }
  }
}

@Composable
fun CompletionModal(
  summary: CompletionSummary,
  onNextWorld: () -> Unit,
  onReplay: () -> Unit,
  onWorlds: () -> Unit,
) {
  val changingEra = summary.nextWorld != null && summary.nextWorld.worldGroupId != summary.world.worldGroupId
  ModalBackdrop {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text("🎉", fontSize = 40.sp)
      Text(
        "${summary.world.name} • Lv.${summary.world.levelNumber}",
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
      )
      Text(
        summary.world.levelTitle,
        style = MaterialTheme.typography.titleMedium,
        color = Color(0xFF7B2CBF),
      )
      Spacer(Modifier.height(4.dp))
      Text(
        if (summary.nextWorld != null) "Your Time Machine is ready for the next jump!"
        else "You conquered ALL 15 levels across 5 worlds!",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(8.dp))
      Text("⭐".repeat(summary.stars) + "☆".repeat(3 - summary.stars), fontSize = 32.sp)
      Spacer(Modifier.height(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatBadge("🪙 +${summary.coinsEarned}")
        StatBadge("💎 +${summary.crystalsEarned}")
        StatBadge("🔧 ${summary.totalPartsBuilt}/15")
      }

      Spacer(Modifier.height(10.dp))
      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        summary.missions.forEach { m ->
          Text(
            "${if (m.done) "✅" else "⬜"} ${m.text}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        Text(
          "${if (summary.timePartCollected) "✅" else "⬜"} Part: ${summary.world.timePart.icon} ${summary.world.timePart.name}",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      summary.newlyUnlockedWorldName?.let { name ->
        Spacer(Modifier.height(10.dp))
        Surface(
          color = Color(0xFFD8F3DC),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(2.dp, MeadowGreen),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            "🎉 Unlocked: $name!",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF1B4332),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(8.dp),
          )
        }
      }

      Spacer(Modifier.height(14.dp))
      if (summary.nextWorld != null) {
        ModalActionButton(
          if (changingEra) "🌀 Warp to ${summary.nextWorld.name}!" else "🚀 Next Level (Lv.${summary.nextWorld.levelNumber})",
          CoralPop,
          Color.White,
          onNextWorld,
        )
        Spacer(Modifier.height(8.dp))
      }
      ModalActionButton("🔄 Play Again", SunnyGold, CartoonOutline, onReplay)
      Spacer(Modifier.height(8.dp))
      ModalActionButton("🌍 World Select", SkyBlue, Color.White, onWorlds)
    }
  }
}

@Composable
private fun ModalBackdrop(content: @Composable () -> Unit) {
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = CreamCanvas,
      shape = RoundedCornerShape(28.dp),
      border = BorderStroke(3.5.dp, CartoonOutline),
      shadowElevation = 10.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    ) {
      Box(modifier = Modifier.padding(20.dp)) { content() }
    }
  }
}

@Composable
private fun ModalActionButton(
  text: String,
  containerColor: Color,
  contentColor: Color,
  onClick: () -> Unit,
) {
  Button(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(2.5.dp, CartoonOutline),
    colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
    modifier = Modifier.fillMaxWidth().height(52.dp),
  ) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
  }
}

@Composable
fun StatBadge(text: String) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(50),
    border = BorderStroke(2.5.dp, CartoonOutline),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = CartoonOutline,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}

@Composable
fun HeroPreviewCanvas(charDef: HeroCharacter, animTime: Float, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.clip(RoundedCornerShape(16.dp))) {
    drawRect(Color(0xFFD8F3DC))
    drawRect(Color(0xFF6BCB3D), topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.78f))
    val scale = size.height / 100f
    drawHeroCharacter(
      charDef = charDef,
      x = size.width / 2f - 17f,
      y = size.height * 0.78f - 48f * scale * 0.8f,
      w = 34f,
      h = 48f,
      facing = 1f,
      time = animTime,
      isMoving = true,
      onGround = true,
    )
  }
}
