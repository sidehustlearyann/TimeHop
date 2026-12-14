package com.example.timehop

import androidx.compose.ui.graphics.Color

object TimehopWorlds {
  val eraGroups: List<EraGroup> =
    listOf(
      EraGroup(
        id = "dino",
        index = 0,
        name = "Dinosaur World",
        subtitle = "Prehistoric jungles, treetops & volcano ridges!",
        badge = "Era 1 • Prehistoric",
        icon = "🦕",
        unlockCostCoins = 0,
        moduleName = "Chassis Frame",
        skyTop = Color(0xFF56CFE1),
        skyBottom = Color(0xFFD8F3DC),
      ),
      EraGroup(
        id = "egypt",
        index = 1,
        name = "Ancient Egypt",
        subtitle = "Golden pyramids, sphinx courts & pharaoh vaults!",
        badge = "Era 2 • Ancient",
        icon = "🐪",
        unlockCostCoins = 40,
        moduleName = "Navigation Dial",
        skyTop = Color(0xFFFF9F1C),
        skyBottom = Color(0xFFFFF3B0),
      ),
      EraGroup(
        id = "medieval",
        index = 2,
        name = "Medieval Kingdom",
        subtitle = "Castles, knight villages & dragon keeps!",
        badge = "Era 3 • Castles",
        icon = "🏰",
        unlockCostCoins = 60,
        moduleName = "Chrono Gears",
        skyTop = Color(0xFF4EA8DE),
        skyBottom = Color(0xFFE0FBFC),
      ),
      EraGroup(
        id = "future",
        index = 3,
        name = "Future City",
        subtitle = "Neon skywalks, hover factories & quantum spires!",
        badge = "Era 4 • Future",
        icon = "🤖",
        unlockCostCoins = 80,
        moduleName = "Power Core",
        skyTop = Color(0xFF2B2D42),
        skyBottom = Color(0xFF4CC9F0),
      ),
      EraGroup(
        id = "space",
        index = 4,
        name = "Space World",
        subtitle = "Low-gravity alien moons, asteroids & cosmic core!",
        badge = "Era 5 • Space",
        icon = "🚀",
        unlockCostCoins = 100,
        moduleName = "Warp Engine",
        skyTop = Color(0xFF10002B),
        skyBottom = Color(0xFF3C096C),
      ),
    )

  val worlds: List<TimeWorld> = buildDinoAndEgyptLevels() + buildMedievalFutureSpaceLevels()

  fun levelsForEra(eraId: String): List<TimeWorld> = worlds.filter { it.worldGroupId == eraId }

  fun eraFor(eraId: String): EraGroup = eraGroups.firstOrNull { it.id == eraId } ?: eraGroups.first()
}
