package com.example.timehop

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CartoonOutline
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCloud
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyTurquoise
import kotlinx.coroutines.delay

private const val INSTAGRAM_URL = "https://www.instagram.com/sidehustle.aryann/"

private fun openInstagramProfile(context: Context) {
  runCatching {
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_URL)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    context.startActivity(intent)
  }
}

@Composable
fun TimehopLoadingScreen() {
  val infiniteTransition = rememberInfiniteTransition(label = "portal")
  val spin by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
      label = "spin",
    )
  var progress by remember { mutableFloatStateOf(0.15f) }
  LaunchedEffect(Unit) {
    while (progress < 1f) {
      delay(80)
      progress = (progress + 0.1f).coerceAtMost(1f)
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF281859), Color(0xFF4B2B9E), Color(0xFF1982C4))))
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.widthIn(max = 420.dp),
    ) {
      Canvas(modifier = Modifier.size(150.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = Color(0xFF4CC9F0).copy(alpha = 0.25f), radius = size.minDimension * 0.48f)
        drawArc(
          color = SunnyGold,
          startAngle = spin,
          sweepAngle = 250f,
          useCenter = false,
          style = Stroke(width = 12f, cap = StrokeCap.Round),
        )
        drawArc(
          color = Color(0xFF80FFDB),
          startAngle = -spin * 1.4f,
          sweepAngle = 210f,
          useCenter = false,
          topLeft = Offset(size.width * 0.16f, size.height * 0.16f),
          size = size * 0.68f,
          style = Stroke(width = 10f, cap = StrokeCap.Round),
        )
        drawCircle(color = Color.White, radius = size.minDimension * 0.16f, center = c)
      }
      Spacer(Modifier.height(20.dp))
      Text(
        "TIMEHOP",
        style = MaterialTheme.typography.displayLarge,
        color = SunnyGold,
        letterSpacing = 2.sp,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        "Jump Through Time. Discover Everything.",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(24.dp))
      LinearProgressIndicator(
        progress = { progress },
        color = SunnyGold,
        trackColor = Color.White.copy(alpha = 0.25f),
        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)),
      )
      Spacer(Modifier.height(10.dp))
      Text("Charging Time Machine...", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE0FBFC))
    }
  }
}

@Composable
fun TimehopMenuScreen(viewModel: TimehopViewModel) {
  val saveData by viewModel.saveData.collectAsStateWithLifecycle()
  val activeHero =
    remember(saveData.selectedCharacter) {
      TimehopCatalog.characters.firstOrNull { it.id == saveData.selectedCharacter }
        ?: TimehopCatalog.characters.first()
    }
  val totalStars = remember(saveData.worldProgress) { saveData.worldProgress.values.sumOf { it.stars } }
  var showWorkshop by remember { mutableStateOf(false) }

  val transition = rememberInfiniteTransition(label = "hero_idle")
  val animTime by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 6.28f,
      animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
      label = "idle_t",
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF4CC9F0), Color(0xFFD8F3DC), CreamCanvas)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp)
          .widthIn(max = 560.dp)
          .align(Alignment.TopCenter),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatBadge("🪙 ${saveData.coins}")
        StatBadge("🔧 ${saveData.collectedParts.size}/15")
        StatBadge("⭐ $totalStars/45")
      }

      Spacer(Modifier.height(22.dp))
      Text(
        "TIMEHOP",
        style = MaterialTheme.typography.displayLarge,
        color = BerryPurple,
        letterSpacing = 1.5.sp,
      )
      Text(
        "Jump Through Time. Discover Everything.",
        style = MaterialTheme.typography.titleMedium,
        color = CartoonOutline,
        textAlign = TextAlign.Center,
      )

      Spacer(Modifier.height(18.dp))
      Surface(
        color = Color.White,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(3.dp, CartoonOutline),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          HeroPreviewCanvas(
            charDef = activeHero,
            animTime = animTime,
            modifier = Modifier.size(96.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text("Ready to Time-Hop!", style = MaterialTheme.typography.labelLarge, color = SkyBlue)
            Text(activeHero.name, style = MaterialTheme.typography.titleLarge)
            Text(activeHero.desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      Spacer(Modifier.height(16.dp))
      Button(
        onClick = {
          viewModel.audio.playClick()
          viewModel.playNextUnlockedWorld()
        },
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(3.dp, CartoonOutline),
        colors = ButtonDefaults.buttonColors(containerColor = CoralPop, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().height(58.dp).testTag("play_button"),
      ) {
        Text("🚀 Play Adventure", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
      }

      Spacer(Modifier.height(10.dp))
      Button(
        onClick = {
          viewModel.audio.playClick()
          showWorkshop = true
        },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.5.dp, CartoonOutline),
        colors = ButtonDefaults.buttonColors(containerColor = BerryPurple, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("workshop_button"),
      ) {
        Text(
          "🔧 Time Machine Builder (${saveData.collectedParts.size}/15 Parts)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
        )
      }

      Spacer(Modifier.height(12.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MenuTileButton(
          label = "🌍 Worlds",
          color = SkyBlue,
          contentColor = Color.White,
          tag = "worlds_button",
          modifier = Modifier.weight(1f),
        ) {
          viewModel.audio.playClick()
          viewModel.navigateTo(TimehopScreen.Worlds)
        }
        MenuTileButton(
          label = "🦸 Heroes",
          color = SunnyGold,
          contentColor = CartoonOutline,
          tag = "heroes_button",
          modifier = Modifier.weight(1f),
        ) {
          viewModel.audio.playClick()
          viewModel.navigateTo(TimehopScreen.Characters)
        }
      }

      Spacer(Modifier.height(12.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MenuTileButton(
          label = "🏆 Rewards",
          color = MeadowGreen,
          contentColor = Color.White,
          tag = "rewards_button",
          modifier = Modifier.weight(1f),
        ) {
          viewModel.audio.playClick()
          viewModel.navigateTo(TimehopScreen.Rewards)
        }
        MenuTileButton(
          label = "⚙️ Settings",
          color = SunnyTurquoise,
          contentColor = Color.White,
          tag = "settings_button",
          modifier = Modifier.weight(1f),
        ) {
          viewModel.audio.playClick()
          viewModel.navigateTo(TimehopScreen.Settings)
        }
      }

      Spacer(Modifier.height(14.dp))
      OutlinedButton(
        onClick = {
          viewModel.audio.playClick()
          viewModel.navigateTo(TimehopScreen.About)
        },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.5.dp, CartoonOutline),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("about_button"),
      ) {
        Text("ℹ️ About TIMEHOP & Controls", style = MaterialTheme.typography.titleMedium, color = CartoonOutline)
      }

      Spacer(Modifier.height(10.dp))
      val context = LocalContext.current
      Surface(
        onClick = {
          viewModel.audio.playClick()
          openInstagramProfile(context)
        },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.5.dp, CartoonOutline),
        color = Color.Transparent,
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))))
            .testTag("instagram_link_menu"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            "📸 Follow @sidehustle.aryann on Instagram ↗",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
        }
      }
    }

    if (showWorkshop) {
      TimeMachineWorkshopModal(
        saveData = saveData,
        onJumpToLevel = { lvl ->
          showWorkshop = false
          viewModel.startWorld(lvl.id, forceTimeTravelAnim = true)
        },
        onClose = { showWorkshop = false },
      )
    }
  }
}

@Composable
private fun MenuTileButton(
  label: String,
  color: Color,
  contentColor: Color,
  tag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Button(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(2.5.dp, CartoonOutline),
    colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor),
    modifier = modifier.height(58.dp).testTag(tag),
  ) {
    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
  }
}

@Composable
fun TimehopWorldsScreen(viewModel: TimehopViewModel) {
  BackHandler { viewModel.navigateTo(TimehopScreen.Menu) }
  val saveData by viewModel.saveData.collectAsStateWithLifecycle()
  var showWorkshop by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize()) {
    ScreenScaffold(
      title = "5 Worlds • 15 Levels",
      trailingBadge = "🪙 ${saveData.coins}",
      onBack = {
        viewModel.audio.playClick()
        viewModel.navigateTo(TimehopScreen.Menu)
      },
    ) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        item {
          Surface(
            onClick = {
              viewModel.audio.playClick()
              showWorkshop = true
            },
            color = Color(0xFF281859),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(3.dp, CartoonOutline),
            modifier = Modifier.fillMaxWidth().testTag("worlds_workshop_banner"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("🔧 Time Machine Parts", style = MaterialTheme.typography.titleMedium, color = SunnyGold)
                Text(
                  "Built ${saveData.collectedParts.size}/15 parts • Tap to view Blueprint",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White,
                )
              }
              StatBadge("${saveData.collectedParts.size}/15")
            }
          }
        }

        itemsIndexed(TimehopWorlds.eraGroups) { idx, era ->
          val levels = TimehopWorlds.levelsForEra(era.id)
          val eraUnlocked =
            saveData.unlockAllWorlds ||
              idx == 0 ||
              levels.any { it.id in saveData.unlockedWorlds }
          val eraStars = levels.sumOf { saveData.worldProgress[it.id]?.stars ?: 0 }
          val eraParts = levels.count { it.timePart.id in saveData.collectedParts }

          Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(3.dp, if (eraUnlocked) CartoonOutline else Color(0xFFB8C0CC)),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth().testTag("world_card_${era.id}"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = era.skyTop.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(50),
                  border = BorderStroke(1.5.dp, CartoonOutline),
                ) {
                  Text(
                    era.badge,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  StatBadge("⭐ $eraStars/9")
                  StatBadge("🔧 $eraParts/3")
                }
              }

              Spacer(Modifier.height(8.dp))
              Text("${era.icon} ${era.name}", style = MaterialTheme.typography.headlineMedium)
              Text(era.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(
                "Time Machine Module: ${era.moduleName}",
                style = MaterialTheme.typography.labelLarge,
                color = BerryPurple,
              )

              Spacer(Modifier.height(12.dp))
              if (eraUnlocked) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  levels.forEach { lvl ->
                    val lvlUnlocked = saveData.unlockAllWorlds || lvl.id in saveData.unlockedWorlds || lvl.index == 0
                    val prog = saveData.worldProgress[lvl.id] ?: WorldProgressData()
                    val hasPart = lvl.timePart.id in saveData.collectedParts

                    Surface(
                      color = if (lvlUnlocked) SoftCloud else Color(0xFFF1F5F9),
                      shape = RoundedCornerShape(16.dp),
                      border = BorderStroke(2.dp, if (lvlUnlocked) CartoonOutline else Color(0xFFCBD5E1)),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                          Text(
                            "Level ${lvl.levelNumber}: ${lvl.levelTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                          )
                          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                              if (prog.stars > 0) "⭐".repeat(prog.stars) + "☆".repeat(3 - prog.stars) else "☆☆☆",
                              fontSize = 13.sp,
                            )
                            Text(
                              if (hasPart) "${lvl.timePart.icon} Part Found ✅" else "${lvl.timePart.icon} ${lvl.timePart.name}",
                              style = MaterialTheme.typography.bodySmall,
                              color = if (hasPart) Color(0xFF1B4332) else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                          }
                        }

                        if (lvlUnlocked) {
                          Button(
                            onClick = {
                              viewModel.audio.playClick()
                              viewModel.startWorld(lvl.id, forceTimeTravelAnim = true)
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, CartoonOutline),
                            colors = ButtonDefaults.buttonColors(
                              containerColor = if (prog.completed) SunnyTurquoise else CoralPop,
                              contentColor = Color.White,
                            ),
                            modifier = Modifier.height(48.dp).testTag("play_world_${lvl.id}"),
                          ) {
                            Text(
                              if (prog.completed) "Replay" else "Play ▶",
                              style = MaterialTheme.typography.labelLarge,
                              fontWeight = FontWeight.ExtraBold,
                            )
                          }
                        } else {
                          Text("🔒", fontSize = 20.sp, modifier = Modifier.padding(horizontal = 12.dp))
                        }
                      }
                    }
                  }
                }
              } else {
                val canAfford = saveData.coins >= era.unlockCostCoins
                Button(
                  onClick = { viewModel.unlockEraWithCoins(era) },
                  enabled = canAfford,
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(2.5.dp, CartoonOutline),
                  colors = ButtonDefaults.buttonColors(containerColor = SunnyGold, contentColor = CartoonOutline),
                  modifier = Modifier.fillMaxWidth().height(50.dp).testTag("unlock_world_${era.id}"),
                ) {
                  Text(
                    if (canAfford) "🔓 Unlock ${era.name} (${era.unlockCostCoins} 🪙)"
                    else "🔒 Finish previous world or save ${era.unlockCostCoins} 🪙",
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
              }
            }
          }
        }
      }
    }

    if (showWorkshop) {
      TimeMachineWorkshopModal(
        saveData = saveData,
        onJumpToLevel = { lvl ->
          showWorkshop = false
          viewModel.startWorld(lvl.id, forceTimeTravelAnim = true)
        },
        onClose = { showWorkshop = false },
      )
    }
  }
}

@Composable
fun TimehopCharactersScreen(viewModel: TimehopViewModel) {
  BackHandler { viewModel.navigateTo(TimehopScreen.Menu) }
  val saveData by viewModel.saveData.collectAsStateWithLifecycle()
  val transition = rememberInfiniteTransition(label = "heroes")
  val animTime by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 6.28f,
      animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
      label = "hero_t",
    )

  ScreenScaffold(
    title = "Time Travelers",
    trailingBadge = "🪙 ${saveData.coins}",
    onBack = {
      viewModel.audio.playClick()
      viewModel.navigateTo(TimehopScreen.Menu)
    },
  ) {
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      itemsIndexed(TimehopCatalog.characters) { _, hero ->
        val unlocked = hero.id in saveData.unlockedCharacters
        val selected = saveData.selectedCharacter == hero.id
        Surface(
          color = Color.White,
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(3.dp, if (selected) BerryPurple else CartoonOutline),
          shadowElevation = 4.dp,
          modifier = Modifier.fillMaxWidth().testTag("hero_card_${hero.id}"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            HeroPreviewCanvas(charDef = hero, animTime = animTime, modifier = Modifier.size(88.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(hero.name, style = MaterialTheme.typography.titleLarge)
              Text(hero.desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.height(10.dp))
              val canBuy = saveData.coins >= hero.costCoins
              Button(
                onClick = { viewModel.selectOrUnlockHero(hero) },
                enabled = unlocked || canBuy,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, CartoonOutline),
                colors = ButtonDefaults.buttonColors(
                  containerColor =
                    when {
                      selected -> MeadowGreen
                      unlocked -> SkyBlue
                      else -> SunnyGold
                    },
                  contentColor = if (!unlocked) CartoonOutline else Color.White,
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("select_hero_${hero.id}"),
              ) {
                Text(
                  when {
                    selected -> "✅ Selected Hero"
                    unlocked -> "Choose Hero"
                    else -> "🔓 Unlock (${hero.costCoins} 🪙)"
                  },
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun TimehopRewardsScreen(viewModel: TimehopViewModel) {
  BackHandler { viewModel.navigateTo(TimehopScreen.Menu) }
  val saveData by viewModel.saveData.collectAsStateWithLifecycle()
  var selectedTab by remember { mutableIntStateOf(0) }
  val dailies = remember(saveData) { viewModel.dailyChallenges() }

  ScreenScaffold(
    title = "Rewards & Goals",
    trailingBadge = "🪙 ${saveData.coins}",
    onBack = {
      viewModel.audio.playClick()
      viewModel.navigateTo(TimehopScreen.Menu)
    },
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      TabRow(selectedTabIndex = selectedTab, containerColor = SoftCloud) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("📅 Daily Challenges", fontWeight = FontWeight.Bold) },
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("🏆 Achievements", fontWeight = FontWeight.Bold) },
        )
      }

      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        if (selectedTab == 0) {
          itemsIndexed(dailies) { _, item ->
            RewardCard(
              title = item.title,
              desc = item.desc,
              current = item.current,
              target = item.target,
              rewardCoins = item.rewardCoins,
              claimed = item.claimed,
              tag = "claim_daily_${item.id}",
              onClaim = { viewModel.claimDaily(item) },
            )
          }
        } else {
          itemsIndexed(TimehopCatalog.achievements) { _, ach ->
            val current = viewModel.statFor(ach.statKey)
            val claimed = ach.id in saveData.claimedAchievements
            RewardCard(
              title = ach.title,
              desc = ach.desc,
              current = current,
              target = ach.target,
              rewardCoins = ach.rewardCoins,
              claimed = claimed,
              tag = "claim_ach_${ach.id}",
              onClaim = { viewModel.claimAchievement(ach) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RewardCard(
  title: String,
  desc: String,
  current: Int,
  target: Int,
  rewardCoins: Int,
  claimed: Boolean,
  tag: String,
  onClaim: () -> Unit,
) {
  val ready = current >= target && !claimed
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(2.5.dp, if (ready) MeadowGreen else CartoonOutline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        StatBadge("+${rewardCoins} 🪙")
      }
      Spacer(Modifier.height(4.dp))
      Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) },
        color = if (claimed || ready) MeadowGreen else SkyBlue,
        trackColor = SoftCloud,
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
      )
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("${current.coerceAtMost(target)} / $target", style = MaterialTheme.typography.labelLarge)
        Button(
          onClick = onClaim,
          enabled = ready,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(2.dp, CartoonOutline),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (claimed) SoftCloud else SunnyGold,
            contentColor = CartoonOutline,
          ),
          modifier = Modifier.height(48.dp).testTag(tag),
        ) {
          Text(if (claimed) "Claimed ✓" else if (ready) "Claim!" else "In Progress")
        }
      }
    }
  }
}

@Composable
fun TimehopSettingsScreen(viewModel: TimehopViewModel) {
  BackHandler { viewModel.navigateTo(TimehopScreen.Menu) }
  val saveData by viewModel.saveData.collectAsStateWithLifecycle()
  var confirmReset by remember { mutableStateOf(false) }

  ScreenScaffold(
    title = "Settings",
    trailingBadge = null,
    onBack = {
      viewModel.audio.playClick()
      viewModel.navigateTo(TimehopScreen.Menu)
    },
  ) {
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SettingSwitchRow(
        title = "🔊 Sound Effects",
        subtitle = "Play jump, coin, crystal & puzzle sounds",
        checked = saveData.sfxEnabled,
        tag = "sfx_switch",
      ) { viewModel.updateSettings(sfx = it) }

      SettingSwitchRow(
        title = "🎵 Era Background Music",
        subtitle = "Friendly chiptune melodies for each world",
        checked = saveData.musicEnabled,
        tag = "music_switch",
      ) { viewModel.updateSettings(music = it) }

      SettingSwitchRow(
        title = "🗝️ Explorer Mode (Unlock All Worlds)",
        subtitle = "Let kids jump straight into any of the 5 eras",
        checked = saveData.unlockAllWorlds,
        tag = "unlock_all_switch",
      ) { viewModel.updateSettings(unlockAll = it) }

      Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.5.dp, CartoonOutline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text("🎮 On-Screen Touch Buttons", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TouchMode.entries.forEach { mode ->
              FilterChip(
                selected = saveData.touchMode == mode,
                onClick = {
                  viewModel.audio.playClick()
                  viewModel.updateSettings(touchMode = mode)
                },
                label = { Text(mode.label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SunnyGold),
              )
            }
          }
        }
      }

      Spacer(Modifier.height(6.dp))
      if (!confirmReset) {
        OutlinedButton(
          onClick = { confirmReset = true },
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(2.5.dp, CoralPop),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reset_progress_button"),
        ) {
          Text("🗑️ Reset All Progress", color = CoralPop, fontWeight = FontWeight.Bold)
        }
      } else {
        Surface(
          color = Color(0xFFFFE1E2),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(2.5.dp, CoralPop),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Reset all coins, stars, and unlocked heroes?", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { confirmReset = false },
                modifier = Modifier.weight(1f).height(48.dp),
              ) { Text("Cancel") }
              Button(
                onClick = {
                  viewModel.resetAllProgress()
                  confirmReset = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = CoralPop),
                modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_reset_button"),
              ) { Text("Yes, Reset") }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  tag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(2.5.dp, CartoonOutline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
  }
}

@Composable
fun TimehopAboutScreen(viewModel: TimehopViewModel) {
  BackHandler { viewModel.navigateTo(TimehopScreen.Menu) }

  ScreenScaffold(
    title = "About TIMEHOP",
    trailingBadge = null,
    onBack = {
      viewModel.audio.playClick()
      viewModel.navigateTo(TimehopScreen.Menu)
    },
  ) {
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AboutCard(
        title = "⏳ The Story",
        body = "You discovered a magical glowing Time Machine! Hop through 5 exciting eras—Dinosaur World, Ancient Egypt, Medieval Kingdom, Future City, and Space World—meeting friendly guides, solving fun puzzles, and collecting Time Crystals!",
      )
      AboutCard(
        title = "📱 Mobile Touch Controls",
        body = "• Left (◀) / Right (▶) buttons: Run across platforms\n• Jump (▲) button: Hop over gaps & bounce on baddies\n• Action (★) button: Talk to friends, solve puzzles & enter the Time Portal!",
      )
      AboutCard(
        title = "⌨️ Keyboard Controls",
        body = "• Arrow Keys or A / D: Move left and right\n• Space / W / Up Arrow: Jump\n• E / Enter: Talk, open puzzle console, or activate Portal",
      )
      AboutCard(
        title = "⭐ Tips for 3 Stars",
        body = "Complete all 3 missions in each level: collect every special era treasure, solve the interactive puzzle console to unlock the path, and reach the swirling Time Portal!",
      )

      val context = LocalContext.current
      Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.5.dp, CartoonOutline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text("📸 Creator", style = MaterialTheme.typography.titleLarge, color = BerryPurple)
          Spacer(Modifier.height(6.dp))
          Text(
            "Follow @sidehustle.aryann on Instagram for updates and behind-the-scenes builds!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(12.dp))
          Surface(
            onClick = {
              viewModel.audio.playClick()
              openInstagramProfile(context)
            },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.5.dp, CartoonOutline),
            color = Color.Transparent,
            modifier =
              Modifier.fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))))
                .testTag("instagram_link_about"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                "📸 @sidehustle.aryann ↗",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AboutCard(title: String, body: String) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(2.5.dp, CartoonOutline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(title, style = MaterialTheme.typography.titleLarge, color = BerryPurple)
      Spacer(Modifier.height(6.dp))
      Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun ScreenScaffold(
  title: String,
  trailingBadge: String?,
  onBack: () -> Unit,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(CreamCanvas)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp).align(Alignment.TopCenter)) {
      Surface(
        color = Color(0xFFE0FBFC),
        border = BorderStroke(2.dp, CartoonOutline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              onClick = onBack,
              color = Color.White,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(2.dp, CartoonOutline),
              modifier = Modifier.size(48.dp).testTag("back_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CartoonOutline)
              }
            }
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
          }
          if (trailingBadge != null) {
            StatBadge(trailingBadge)
          }
        }
      }
      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        content()
      }
    }
  }
}
