package com.example.timehop

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val InkColor = Color(0xFF232136)

data class ViewportTransform(
  val scale: Float,
  val logicalW: Float,
  val logicalH: Float,
  val offsetY: Float,
)

fun computeTimehopViewport(vw: Float, vh: Float): ViewportTransform {
  val scale = max(0.55f, min(vh / 450f, vw / 480f))
  val logicalW = vw / scale
  val logicalH = vh / scale
  val offsetY = max(0f, logicalH - 510f)
  return ViewportTransform(scale, logicalW, logicalH, offsetY)
}

fun DrawScope.drawBox(
  x: Float,
  y: Float,
  w: Float,
  h: Float,
  r: Float,
  fill: Color,
  strokeWidth: Float = 2.5f,
) {
  val cr = CornerRadius(r, r)
  drawRoundRect(color = fill, topLeft = Offset(x, y), size = Size(w, h), cornerRadius = cr)
  if (strokeWidth > 0f) {
    drawRoundRect(
      color = InkColor,
      topLeft = Offset(x, y),
      size = Size(w, h),
      cornerRadius = cr,
      style = Stroke(width = strokeWidth),
    )
  }
}

fun DrawScope.drawHeroCharacter(
  charDef: HeroCharacter,
  x: Float,
  y: Float,
  w: Float,
  h: Float,
  facing: Float,
  time: Float,
  isMoving: Boolean,
  onGround: Boolean,
) {
  val bob = if (isMoving && onGround) abs(sin(time * 12f)) * 4f else sin(time * 3f) * 1.5f
  val stretchY = if (!onGround) 1.07f else 1f
  val stretchX = if (!onGround) 0.94f else 1f

  withTransform({
    translate(left = x + w / 2f, top = y + h)
    scale(scaleX = facing * stretchX, scaleY = stretchY, pivot = Offset.Zero)
  }) {
    val legSwing = if (isMoving && onGround) sin(time * 14f) * 6f else 0f
    drawBox(-11f + legSwing, -14f, 9f, 14f, 4f, Color(0xFF2B2D42))
    drawBox(2f - legSwing, -14f, 9f, 14f, 4f, Color(0xFF2B2D42))

    // Cape / Backpack
    drawBox(-17f, -34f - bob, 9f, 18f, 4f, charDef.accent)

    // Body
    drawBox(-13f, -34f - bob, 26f, 22f, 8f, charDef.color)

    // Head
    drawCircle(color = Color(0xFFFFE5D9), radius = 14f, center = Offset(0f, -42f - bob))
    drawCircle(
      color = InkColor,
      radius = 14f,
      center = Offset(0f, -42f - bob),
      style = Stroke(width = 2.5f),
    )

    // Eye & blush
    drawCircle(color = InkColor, radius = 2.4f, center = Offset(5f, -43f - bob))
    drawCircle(color = Color(0xFFFF8FA3), radius = 2.5f, center = Offset(7f, -38f - bob))

    // Gear / Hat
    when (charDef.hat) {
      HeroHat.EXPLORER -> {
        drawBox(-15f, -55f - bob, 30f, 8f, 4f, charDef.accent)
        drawBox(-10f, -61f - bob, 20f, 8f, 4f, charDef.accent)
      }
      HeroHat.GOGGLES -> {
        drawBox(-12f, -53f - bob, 24f, 9f, 4f, charDef.accent)
        drawCircle(color = Color.White, radius = 4f, center = Offset(6f, -49f - bob))
      }
      HeroHat.ANTENNA -> {
        drawLine(
          color = InkColor,
          start = Offset(0f, -56f - bob),
          end = Offset(0f, -65f - bob),
          strokeWidth = 2.5f,
        )
        drawCircle(color = charDef.accent, radius = 4.5f, center = Offset(0f, -66f - bob))
        drawCircle(
          color = InkColor,
          radius = 4.5f,
          center = Offset(0f, -66f - bob),
          style = Stroke(width = 2f),
        )
      }
      HeroHat.HELMET -> {
        drawCircle(
          color = Color(0xFF90E0EF),
          radius = 17f,
          center = Offset(0f, -42f - bob),
          style = Stroke(width = 2.5f),
        )
      }
    }
  }
}

fun DrawScope.drawTimehopWorldScene(
  world: TimeWorld,
  charDef: HeroCharacter,
  playerX: Float,
  playerY: Float,
  playerW: Float,
  playerH: Float,
  playerVx: Float,
  playerFacing: Float,
  playerOnGround: Boolean,
  playerInvuln: Float,
  camX: Float,
  time: Float,
  puzzleSolved: Boolean,
  coinsCollected: List<Boolean>,
  specialsCollected: List<Boolean>,
  crystalsCollected: List<Boolean>,
  timePartCollected: Boolean,
  checkpointsActive: List<Boolean>,
  enemiesState: List<Pair<Float, Boolean>>,
  particles: List<Particle>,
) {
  val vw = size.width
  val vh = size.height
  val vp = computeTimehopViewport(vw, vh)
  val p = world.palette
  val eraId = world.worldGroupId

  // Sky Gradient
  drawRect(
    brush = Brush.verticalGradient(listOf(p.skyTop, p.skyBottom)),
    size = Size(vw, vh),
  )

  // Space stars or Sun
  if (eraId == "space" || eraId == "future") {
    for (i in 0 until 36) {
      val sx = (((i * 193f - camX * 0.15f) % vw) + vw) % vw
      val sy = (i * 67f) % (vh * 0.6f)
      val r = ((i % 3) + 1.5f)
      drawCircle(color = Color.White.copy(alpha = 0.78f), radius = r, center = Offset(sx, sy))
    }
  } else {
    drawCircle(color = Color(0xFFFFCA3A), radius = vh * 0.08f, center = Offset(vw * 0.84f, vh * 0.16f))
  }

  // Parallax Back Scenery
  for (i in -1 until 8) {
    val bx = i * 320f - ((camX * 0.25f) % 320f)
    if (eraId == "egypt") {
      val pyr =
        Path().apply {
          moveTo(bx, vh)
          lineTo(bx + 140f, vh * 0.38f)
          lineTo(bx + 280f, vh)
          close()
        }
      drawPath(pyr, p.hillBack)
    } else if (eraId == "future") {
      drawRect(p.hillBack, Offset(bx + 30f, vh * (0.34f + (i % 3) * 0.06f)), Size(90f, vh))
      drawRect(p.hillBack, Offset(bx + 150f, vh * (0.40f + (i % 2) * 0.08f)), Size(110f, vh))
    } else {
      drawCircle(color = p.hillBack, radius = 190f, center = Offset(bx + 160f, vh - 20f))
    }
  }

  // Parallax Mid Scenery
  for (i in -1 until 9) {
    val mx = i * 260f - ((camX * 0.45f) % 260f)
    when (eraId) {
      "medieval" -> {
        drawRect(p.hillFront, Offset(mx + 40f, vh * 0.50f), Size(120f, vh))
        drawRect(p.hillFront, Offset(mx + 50f, vh * 0.45f), Size(22f, 28f))
        drawRect(p.hillFront, Offset(mx + 125f, vh * 0.45f), Size(22f, 28f))
      }
      "space" -> {
        drawCircle(
          color = p.hillFront,
          radius = 28f,
          center = Offset(mx + 120f, vh * 0.24f + (i % 2) * 40f),
        )
      }
      else -> {
        drawCircle(color = p.hillFront, radius = 145f, center = Offset(mx + 130f, vh - 10f))
      }
    }
  }

  // Clouds
  if (eraId != "space") {
    val cloudColor = Color.White.copy(alpha = 0.65f)
    for (i in 0 until 6) {
      val span = vw + 160f
      val cx = (((i * 290f + time * 14f - camX * 0.2f) % span) + span) % span - 80f
      val cy = vh * 0.12f + (i % 3) * 32f
      drawCircle(cloudColor, 20f, Offset(cx, cy))
      drawCircle(cloudColor, 24f, Offset(cx + 22f, cy - 6f))
      drawCircle(cloudColor, 18f, Offset(cx + 46f, cy))
    }
  }

  // World Space
  withTransform({
    scale(vp.scale, vp.scale, pivot = Offset.Zero)
    translate(left = -camX, top = vp.offsetY)
  }) {
    val groundFillH = max(120f, vp.logicalH - vp.offsetY - 370f + 40f)

    // Ground Segments
    world.groundSegments.forEach { seg ->
      drawBox(seg.x, 370f, seg.w, groundFillH, 10f, p.groundBottom, 3f)
      drawBox(seg.x, 370f, seg.w, 20f, 8f, p.groundTop, 3f)
    }

    // Platforms
    world.platforms.forEach { plat ->
      drawBox(plat.x, plat.y, plat.w, plat.h, 8f, p.platformBody, 2.5f)
      drawBox(plat.x, plat.y, plat.w, 9f, 6f, p.platformTop, 2f)
    }

    // Puzzle Bridge
    world.puzzleBridge?.let { b ->
      if (puzzleSolved) {
        drawBox(b.x, b.y, b.w, b.h, 8f, Color(0xFFFFCA3A), 3f)
      } else {
        drawRect(
          color = Color.White.copy(alpha = 0.65f),
          topLeft = Offset(b.x, b.y),
          size = Size(b.w, b.h),
          style =
            Stroke(
              width = 3f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
            ),
        )
      }
    }

    // Puzzle Door
    world.puzzleDoor?.let { d ->
      if (!puzzleSolved) {
        drawBox(d.x, d.y, d.w, d.h, 8f, Color(0xFFB5651D), 3f)
        drawCircle(Color(0xFFFFCA3A), 11f, Offset(d.x + d.w / 2f, d.y + d.h / 2f))
        drawCircle(InkColor, 4f, Offset(d.x + d.w / 2f, d.y + d.h / 2f))
      }
    }

    // Puzzle Console
    val pc = world.puzzleConsole
    drawBox(
      pc.x - 18f,
      pc.y,
      36f,
      52f,
      8f,
      if (puzzleSolved) Color(0xFF6BCB3D) else Color(0xFFFFCA3A),
      3f,
    )
    drawCircle(
      color = if (puzzleSolved) Color.White else Color(0xFF7B2CBF),
      radius = 8f,
      center = Offset(pc.x, pc.y + 22f),
    )

    // Checkpoints
    world.checkpoints.forEachIndexed { idx, cp ->
      val active = checkpointsActive.getOrElse(idx) { false }
      drawLine(InkColor, Offset(cp.x, cp.y), Offset(cp.x, cp.y - 54f), strokeWidth = 4f)
      drawBox(
        cp.x,
        cp.y - 54f,
        28f,
        20f,
        4f,
        if (active) Color(0xFF6BCB3D) else Color(0xFFFF595E),
        2f,
      )
    }

    // Hazards
    world.hazards.forEach { hz ->
      val count = max(3, (hz.w / 14f).toInt())
      val step = hz.w / count
      for (i in 0 until count) {
        val spPath =
          Path().apply {
            moveTo(hz.x + i * step, hz.y + hz.h)
            lineTo(hz.x + i * step + step / 2f, hz.y)
            lineTo(hz.x + (i + 1) * step, hz.y + hz.h)
            close()
          }
        drawPath(spPath, p.hazard)
      }
    }

    // Friendly NPCs
    world.npcs.forEach { npc ->
      val bob = sin(time * 3f + npc.x) * 3f
      val cx = npc.x
      val cy = npc.y - 28f + bob
      val npcColor =
        when (npc.kind) {
          "dino" -> Color(0xFF52B788)
          "babyDino" -> Color(0xFFFF9F1C)
          "cat" -> Color(0xFFFFD166)
          "dragon" -> Color(0xFFFF595E)
          "robot" -> Color(0xFF90E0EF)
          else -> Color(0xFF80ED99)
        }
      drawBox(cx - 18f, cy - 12f, 36f, 32f, 12f, npcColor, 2.5f)
      drawCircle(InkColor, 2.5f, Offset(cx - 6f, cy))
      drawCircle(InkColor, 2.5f, Offset(cx + 6f, cy))
      // Chat bubble above NPC
      drawCircle(Color.White, 11f, Offset(cx, cy - 28f))
      drawCircle(InkColor, 11f, Offset(cx, cy - 28f), style = Stroke(2f))
      drawCircle(Color(0xFF1982C4), 3f, Offset(cx, cy - 28f))
    }

    // Coins
    world.coins.forEachIndexed { idx, c ->
      if (!coinsCollected.getOrElse(idx) { false }) {
        val bob = sin(time * 5f + c.x) * 3f
        drawCircle(Color(0xFFFFCA3A), 11f, Offset(c.x, c.y + bob))
        drawCircle(InkColor, 11f, Offset(c.x, c.y + bob), style = Stroke(2.5f))
        drawRect(Color(0xFFFFF3B0), Offset(c.x - 2f, c.y + bob - 5f), Size(4f, 10f))
      }
    }

    // Era Special Collectibles (Eggs, Scarabs, Relics, Cores, Cosmic Stars)
    world.specials.forEachIndexed { idx, sp ->
      if (!specialsCollected.getOrElse(idx) { false }) {
        val bob = sin(time * 4f + sp.x) * 4f
        val cy = sp.y + bob
        val fillCol =
          when (eraId) {
            "dino" -> Color(0xFFFFF8E7)
            "egypt" -> Color(0xFFFFD166)
            "medieval" -> Color(0xFFFFCA3A)
            "future" -> Color(0xFF00F5D4)
            else -> Color(0xFFFF9E00)
          }
        drawCircle(fillCol, 13f, Offset(sp.x, cy))
        drawCircle(InkColor, 13f, Offset(sp.x, cy), style = Stroke(2.5f))
        drawCircle(Color(0xFFFF595E), 4.5f, Offset(sp.x, cy))
      }
    }

    // Time Crystals
    world.crystals.forEachIndexed { idx, cr ->
      if (!crystalsCollected.getOrElse(idx) { false }) {
        val bob = sin(time * 4.5f + cr.x) * 4f
        val cy = cr.y + bob
        val diamond =
          Path().apply {
            moveTo(cr.x, cy - 15f)
            lineTo(cr.x + 12f, cy)
            lineTo(cr.x, cy + 15f)
            lineTo(cr.x - 12f, cy)
            close()
          }
        drawPath(diamond, Color(0xFF4CC9F0))
        drawPath(diamond, InkColor, style = Stroke(2.5f))
      }
    }

    // Glowing Collectible Time Machine Part
    if (!timePartCollected) {
      val tp = world.timePart
      val bob = sin(time * 3.8f) * 5f
      val cy = tp.y + bob
      withTransform({
        translate(tp.x, cy)
        rotate(degrees = (time * 90f) % 360f, pivot = Offset.Zero)
      }) {
        drawCircle(Color(0xFF00F5D4).copy(alpha = 0.28f), 26f, Offset.Zero)
        for (tooth in 0 until 8) {
          val rad = (tooth * PI / 4.0).toFloat()
          drawCircle(Color(0xFFFFCA3A), 5f, Offset(cos(rad) * 16f, sin(rad) * 16f))
        }
        drawCircle(Color(0xFFFFCA3A), 15f, Offset.Zero)
        drawCircle(InkColor, 15f, Offset.Zero, style = Stroke(2.8f))
        drawCircle(Color(0xFF7B2CBF), 7f, Offset.Zero)
        drawCircle(Color.White, 3.2f, Offset.Zero)
      }
    }

    // Enemies
    world.enemies.forEachIndexed { idx, en ->
      val (ex, alive) = enemiesState.getOrElse(idx) { en.x to false }
      if (alive) {
        val hop = abs(sin(time * 6f + en.minX)) * 5f
        val fill =
          when (en.kind) {
            "compy" -> Color(0xFFE63946)
            "scarabBot" -> Color(0xFF9B5DE5)
            "guard" -> Color(0xFF495057)
            "drone" -> Color(0xFFFF006E)
            else -> Color(0xFFF72585)
          }
        drawBox(ex - 16f, en.y - 26f - hop, 32f, 26f, 10f, fill, 2.5f)
        drawCircle(Color.White, 4f, Offset(ex - 6f, en.y - 16f - hop))
        drawCircle(Color.White, 4f, Offset(ex + 6f, en.y - 16f - hop))
        drawCircle(InkColor, 2f, Offset(ex - 5f, en.y - 16f - hop))
        drawCircle(InkColor, 2f, Offset(ex + 7f, en.y - 16f - hop))
      }
    }

    // Swirling Finish Time Portal
    val pt = world.portal
    withTransform({
      translate(pt.x, pt.y - 48f)
      rotate(degrees = (time * 130f) % 360f, pivot = Offset.Zero)
    }) {
      drawCircle(Color(0xFF7B2CBF), 34f, Offset.Zero)
      drawCircle(Color(0xFFFFCA3A), 34f, Offset.Zero, style = Stroke(4.5f))
      drawArc(
        color = Color(0xFF2EC4B6),
        startAngle = 0f,
        sweepAngle = 260f,
        useCenter = false,
        topLeft = Offset(-20f, -20f),
        size = Size(40f, 40f),
        style = Stroke(width = 5f, cap = StrokeCap.Round),
      )
    }

    // Player
    if (playerInvuln <= 0f || ((time * 16f).toInt() % 2 == 0)) {
      drawHeroCharacter(
        charDef = charDef,
        x = playerX,
        y = playerY,
        w = playerW,
        h = playerH,
        facing = playerFacing,
        time = time,
        isMoving = abs(playerVx) > 15f,
        onGround = playerOnGround,
      )
    }

    // Particles
    particles.forEach { ptc ->
      drawCircle(
        color = ptc.color.copy(alpha = (ptc.life / ptc.maxLife).coerceIn(0f, 1f)),
        radius = ptc.size,
        center = Offset(ptc.x, ptc.y),
      )
    }
  }
}

data class Particle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  val size: Float,
  val color: Color,
  var life: Float,
  val maxLife: Float,
)
