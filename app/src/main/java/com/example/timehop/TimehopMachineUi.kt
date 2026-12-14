package com.example.timehop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CartoonOutline
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCloud
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyTurquoise
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun TimehopTimeTravelScreen(
  targetWorld: TimeWorld,
  fromWorldName: String?,
  hero: HeroCharacter,
  collectedParts: Set<String>,
  onFinishWarp: () -> Unit,
) {
  BackHandler { onFinishWarp() }

  val transition = rememberInfiniteTransition(label = "warp")
  val spin by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
      label = "warp_spin",
    )
  val pulse by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
      label = "warp_pulse",
    )

  var warpProgress by remember(targetWorld.id) { mutableFloatStateOf(0f) }
  LaunchedEffect(targetWorld.id) {
    val steps = 44
    for (i in 1..steps) {
      delay(48)
      warpProgress = i / steps.toFloat()
    }
    onFinishWarp()
  }

  val era = remember(targetWorld.worldGroupId) { TimehopWorlds.eraFor(targetWorld.worldGroupId) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF13093A), Color(0xFF3C096C), targetWorld.palette.skyTop)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
    ) {
      Surface(
        color = Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(2.dp, SunnyGold),
      ) {
        Text(
          "⚡ TIME MACHINE ACTIVATED ⚡",
          style = MaterialTheme.typography.labelLarge,
          color = SunnyGold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
      }

      Spacer(Modifier.height(14.dp))

      // Animated Time-Travel Tunnel + Time Machine Pod
      Canvas(modifier = Modifier.fillMaxWidth().height(230.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f

        // Expanding Warp Vortex Rings
        for (ring in 0 until 6) {
          val phase = (pulse + ring / 6f) % 1f
          val radius = 34f + phase * (size.minDimension * 0.62f)
          val ringColor =
            when (ring % 3) {
              0 -> Color(0xFF4CC9F0)
              1 -> Color(0xFFFFCA3A)
              else -> Color(0xFFFF595E)
            }.copy(alpha = (1f - phase) * 0.7f)
          drawCircle(
            color = ringColor,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 6f + (1f - phase) * 6f),
          )
        }

        // Flying Warp Stars
        for (s in 0 until 20) {
          val ang = (s * 18.0 * PI / 180.0).toFloat()
          val dist = ((pulse * 220f + s * 17f) % 180f) + 28f
          val sx = cx + cos(ang) * dist
          val sy = cy + sin(ang) * dist * 0.68f
          drawCircle(Color.White.copy(alpha = 0.85f), 2.5f + (s % 3), Offset(sx, sy))
        }

        // Bobbing & Tilting Time Machine Capsule
        val bobY = sin(spin * 0.08f) * 10f
        val tilt = cos(spin * 0.06f) * 5f
        withTransform({
          translate(cx, cy + bobY)
          rotate(degrees = tilt, pivot = Offset.Zero)
        }) {
          drawTimeMachineCapsule(
            hero = hero,
            builtModulesCount = countBuiltModules(collectedParts),
            spinDeg = spin,
            flying = true,
          )
        }
      }

      Spacer(Modifier.height(10.dp))
      Text(
        "${fromWorldName ?: "Home Lab"} ➔ ${era.name}",
        style = MaterialTheme.typography.titleMedium,
        color = Color(0xFFE0FBFC),
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        "${era.icon} ${targetWorld.name}",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.ExtraBold,
        color = SunnyGold,
        textAlign = TextAlign.Center,
      )
      Text(
        "Level ${targetWorld.levelNumber}: ${targetWorld.levelTitle}",
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        textAlign = TextAlign.Center,
      )

      Spacer(Modifier.height(16.dp))
      LinearProgressIndicator(
        progress = { warpProgress },
        color = SunnyGold,
        trackColor = Color.White.copy(alpha = 0.25f),
        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)),
      )
      Spacer(Modifier.height(8.dp))
      Text(
        "🔧 Time Machine Built: ${collectedParts.size} / ${TimehopWorlds.worlds.size} Parts",
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFF80FFDB),
      )

      Spacer(Modifier.height(16.dp))
      OutlinedButton(
        onClick = onFinishWarp,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, Color.White),
        modifier = Modifier.height(48.dp).testTag("skip_warp_button"),
      ) {
        Text("Jump Now ▶", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun TimeMachineWorkshopModal(
  saveData: TimehopSaveData,
  onJumpToLevel: (TimeWorld) -> Unit,
  onClose: () -> Unit,
) {
  val transition = rememberInfiniteTransition(label = "workshop")
  val spin by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
      label = "gear_spin",
    )
  val activeHero =
    remember(saveData.selectedCharacter) {
      TimehopCatalog.characters.firstOrNull { it.id == saveData.selectedCharacter }
        ?: TimehopCatalog.characters.first()
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f)).padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = CreamCanvas,
      shape = RoundedCornerShape(28.dp),
      border = BorderStroke(3.5.dp, CartoonOutline),
      shadowElevation = 10.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("🔧 Time Machine Builder", style = MaterialTheme.typography.titleLarge)
          StatBadge("${saveData.collectedParts.size} / ${TimehopWorlds.worlds.size}")
        }
        Spacer(Modifier.height(10.dp))

        // Interactive Blueprint Canvas
        Surface(
          color = Color(0xFF1A1446),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(2.5.dp, CartoonOutline),
          modifier = Modifier.fillMaxWidth().height(155.dp),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f + 4f
            for (i in 0 until 18) {
              val sx = ((i * 83f) % size.width)
              val sy = ((i * 47f) % size.height)
              drawCircle(Color.White.copy(alpha = 0.55f), 2f, Offset(sx, sy))
            }
            withTransform({ translate(cx, cy) }) {
              drawTimeMachineCapsule(
                hero = activeHero,
                builtModulesCount = countBuiltModules(saveData.collectedParts),
                spinDeg = spin,
                flying = saveData.collectedParts.isNotEmpty(),
              )
            }
          }
        }

        Spacer(Modifier.height(8.dp))
        Text(
          "Collect glowing parts hidden inside levels across all 5 worlds to upgrade your Time Machine!",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(230.dp),
          contentPadding = PaddingValues(vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(TimehopWorlds.worlds) { lvl ->
            val owned = lvl.timePart.id in saveData.collectedParts
            val unlocked = saveData.unlockAllWorlds || lvl.id in saveData.unlockedWorlds
            Surface(
              color = if (owned) Color(0xFFD8F3DC) else Color.White,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(2.dp, if (owned) MeadowGreen else CartoonOutline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Text(lvl.timePart.icon, fontSize = 24.sp)
                  Spacer(Modifier.width(10.dp))
                  Column {
                    Text(lvl.timePart.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                      "${lvl.name} • Lv.${lvl.levelNumber} (${lvl.timePart.moduleName})",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                if (owned) {
                  Text("✅ Built", style = MaterialTheme.typography.labelLarge, color = Color(0xFF1B4332))
                } else if (unlocked) {
                  Button(
                    onClick = { onJumpToLevel(lvl) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPop),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(40.dp),
                  ) {
                    Text("Find", style = MaterialTheme.typography.labelLarge, color = Color.White)
                  }
                } else {
                  Text("🔒", fontSize = 18.sp)
                }
              }
            }
          }
        }

        Spacer(Modifier.height(12.dp))
        Button(
          onClick = onClose,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(2.5.dp, CartoonOutline),
          colors = ButtonDefaults.buttonColors(containerColor = SunnyTurquoise, contentColor = Color.White),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("close_workshop_button"),
        ) {
          Text("Back to Adventure", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
      }
    }
  }
}

private fun countBuiltModules(collectedParts: Set<String>): Int {
  var modules = 0
  if (collectedParts.any { it.startsWith("part_dino") }) modules++
  if (collectedParts.any { it.startsWith("part_egypt") }) modules++
  if (collectedParts.any { it.startsWith("part_med") }) modules++
  if (collectedParts.any { it.startsWith("part_future") }) modules++
  if (collectedParts.any { it.startsWith("part_space") }) modules++
  return modules
}

private fun DrawScope.drawTimeMachineCapsule(
  hero: HeroCharacter,
  builtModulesCount: Int,
  spinDeg: Float,
  flying: Boolean,
) {
  val ink = Color(0xFF232136)
  val activeHull = if (builtModulesCount >= 1) Color(0xFF4CC9F0) else Color(0xFF94A3B8)
  val activeGears = if (builtModulesCount >= 2) SunnyGold else Color(0xFFCBD5E1)
  val activeCore = if (builtModulesCount >= 3) Color(0xFF00F5D4) else Color(0xFF64748B)
  val activeDial = if (builtModulesCount >= 4) CoralPop else Color(0xFF94A3B8)
  val activeWarp = if (builtModulesCount >= 5) BerryPurple else Color(0xFF64748B)

  // Thruster Flame
  if (flying) {
    val flame =
      Path().apply {
        moveTo(-62f, -10f)
        lineTo(-98f - (spinDeg % 14f), 0f)
        lineTo(-62f, 10f)
        close()
      }
    drawPath(flame, Color(0xFFFF9F1C))
    drawCircle(SunnyGold, 10f, Offset(-64f, 0f))
  }

  // Rear Warp Thruster Nozzle
  drawRoundRect(activeWarp, Offset(-66f, -16f), Size(22f, 32f), CornerRadius(8f, 8f))
  drawRoundRect(ink, Offset(-66f, -16f), Size(22f, 32f), CornerRadius(8f, 8f), style = Stroke(3f))

  // Main Capsule Body (Chassis)
  drawRoundRect(activeHull, Offset(-48f, -32f), Size(96f, 64f), CornerRadius(30f, 30f))
  drawRoundRect(ink, Offset(-48f, -32f), Size(96f, 64f), CornerRadius(30f, 30f), style = Stroke(3.5f))

  // Top Glass Canopy with Hero Inside
  drawCircle(Color(0xFFE0FBFC), 26f, Offset(4f, -26f))
  drawCircle(ink, 26f, Offset(4f, -26f), style = Stroke(3f))
  drawCircle(hero.color, 12f, Offset(4f, -24f))
  drawCircle(Color(0xFFFFE5D9), 9f, Offset(4f, -34f))
  drawCircle(ink, 2f, Offset(7f, -35f))

  // Spinning Chrono Gear on side
  withTransform({
    translate(-22f, 6f)
    rotate(spinDeg, pivot = Offset.Zero)
  }) {
    for (t in 0 until 6) {
      val a = (t * PI / 3.0).toFloat()
      drawCircle(activeGears, 4.5f, Offset(cos(a) * 14f, sin(a) * 14f))
    }
    drawCircle(activeGears, 12f, Offset.Zero)
    drawCircle(ink, 12f, Offset.Zero, style = Stroke(2.5f))
    drawCircle(activeCore, 5f, Offset.Zero)
  }

  // Solar Navigation Antenna on top
  drawLine(ink, Offset(-24f, -32f), Offset(-32f, -54f), strokeWidth = 3f)
  drawCircle(activeDial, 7f, Offset(-32f, -56f))
  drawCircle(ink, 7f, Offset(-32f, -56f), style = Stroke(2.5f))

  // Power Core Window
  drawRoundRect(activeCore, Offset(6f, -2f), Size(30f, 18f), CornerRadius(9f, 9f))
  drawRoundRect(ink, Offset(6f, -2f), Size(30f, 18f), CornerRadius(9f, 9f), style = Stroke(2.5f))
}
