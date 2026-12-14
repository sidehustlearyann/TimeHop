package com.example.timehop

import androidx.compose.ui.graphics.Color

enum class HeroHat { EXPLORER, GOGGLES, ANTENNA, HELMET }

data class HeroCharacter(
  val id: String,
  val name: String,
  val desc: String,
  val color: Color,
  val accent: Color,
  val hat: HeroHat,
  val costCoins: Int,
)

data class WorldPalette(
  val skyTop: Color,
  val skyBottom: Color,
  val hillBack: Color,
  val hillFront: Color,
  val groundTop: Color,
  val groundBottom: Color,
  val platformTop: Color,
  val platformBody: Color,
  val hazard: Color,
)

data class GroundSegment(val x: Float, val w: Float)

data class PlatformRect(val x: Float, val y: Float, val w: Float, val h: Float)

data class PuzzleBarrier(val x: Float, val y: Float, val w: Float, val h: Float, val label: String)

enum class PuzzleType { MATCH3, SEQUENCE4, TOGGLE_ALL }

data class PuzzleConfig(
  val x: Float,
  val y: Float,
  val title: String,
  val type: PuzzleType,
  val instruction: String,
  val sequence: List<String>,
)

data class NpcDef(
  val id: String,
  val x: Float,
  val y: Float,
  val kind: String,
  val avatar: String,
  val name: String,
  val line: String,
)

data class HazardDef(val x: Float, val y: Float, val w: Float, val h: Float)

data class EnemyDef(
  val x: Float,
  val y: Float,
  val minX: Float,
  val maxX: Float,
  val speed: Float,
  val kind: String,
)

data class PointItem(val x: Float, val y: Float)

data class TimeMachinePart(
  val id: String,
  val name: String,
  val icon: String,
  val x: Float,
  val y: Float,
  val moduleName: String,
)

data class MissionDef(val id: String, val text: String, val target: Int)

data class EraGroup(
  val id: String,
  val index: Int,
  val name: String,
  val subtitle: String,
  val badge: String,
  val icon: String,
  val unlockCostCoins: Int,
  val moduleName: String,
  val skyTop: Color,
  val skyBottom: Color,
)

data class TimeWorld(
  val id: String,
  val worldGroupId: String,
  val levelNumber: Int,
  val levelTitle: String,
  val index: Int,
  val name: String,
  val subtitle: String,
  val badge: String,
  val unlockCostCoins: Int,
  val gravity: Float,
  val width: Float,
  val specialLabel: String,
  val specialIcon: String,
  val palette: WorldPalette,
  val groundSegments: List<GroundSegment>,
  val platforms: List<PlatformRect>,
  val puzzleBridge: PuzzleBarrier? = null,
  val puzzleDoor: PuzzleBarrier? = null,
  val puzzleConsole: PuzzleConfig,
  val npcs: List<NpcDef>,
  val hazards: List<HazardDef>,
  val enemies: List<EnemyDef>,
  val coins: List<PointItem>,
  val specials: List<PointItem>,
  val crystals: List<PointItem>,
  val timePart: TimeMachinePart,
  val checkpoints: List<PointItem>,
  val portal: PointItem,
  val missions: List<MissionDef>,
)

data class AchievementDef(
  val id: String,
  val title: String,
  val desc: String,
  val target: Int,
  val statKey: String,
  val rewardCoins: Int,
)

data class DailyChallengeItem(
  val id: String,
  val title: String,
  val desc: String,
  val target: Int,
  val current: Int,
  val rewardCoins: Int,
  val claimed: Boolean,
)

data class WorldProgressData(
  val stars: Int = 0,
  val crystals: Int = 0,
  val missionsDone: Int = 0,
  val completed: Boolean = false,
)

enum class TouchMode(val label: String) {
  AUTO("Auto"),
  ALWAYS_ON("Always Show"),
  HIDE("Hide"),
}

data class TimehopSaveData(
  val coins: Int = 0,
  val crystals: Int = 0,
  val selectedCharacter: String = "leo",
  val unlockedCharacters: Set<String> = setOf("leo"),
  val unlockedWorlds: Set<String> = setOf("dino_1"),
  val worldProgress: Map<String, WorldProgressData> = emptyMap(),
  val collectedParts: Set<String> = emptySet(),
  val totalJumps: Int = 0,
  val coinsCollected: Int = 0,
  val crystalsCollected: Int = 0,
  val puzzlesSolved: Int = 0,
  val worldsCompleted: Int = 0,
  val npcsMet: Int = 0,
  val claimedAchievements: Set<String> = emptySet(),
  val dailyDate: String = "",
  val dailyJumps: Int = 0,
  val dailyCoins: Int = 0,
  val dailyWorlds: Int = 0,
  val claimedDailies: Set<String> = emptySet(),
  val sfxEnabled: Boolean = true,
  val musicEnabled: Boolean = true,
  val touchMode: TouchMode = TouchMode.AUTO,
  val unlockAllWorlds: Boolean = false,
)

object TimehopCatalog {
  val characters =
    listOf(
      HeroCharacter(
        id = "leo",
        name = "Leo the Explorer",
        desc = "Brave kid adventurer with a golden time watch!",
        color = Color(0xFFFF595E),
        accent = Color(0xFFFFCA3A),
        hat = HeroHat.EXPLORER,
        costCoins = 0,
      ),
      HeroCharacter(
        id = "maya",
        name = "Maya the Inventor",
        desc = "Clever gadget hero with glowing goggles!",
        color = Color(0xFF1982C4),
        accent = Color(0xFF80FFDB),
        hat = HeroHat.GOGGLES,
        costCoins = 25,
      ),
      HeroCharacter(
        id = "pip",
        name = "Robo-Pip",
        desc = "Friendly pocket robot powered by time sparks!",
        color = Color(0xFF2EC4B6),
        accent = Color(0xFFFF9F1C),
        hat = HeroHat.ANTENNA,
        costCoins = 50,
      ),
      HeroCharacter(
        id = "luna",
        name = "Astro-Luna",
        desc = "Star-hopping astronaut ready for any era!",
        color = Color(0xFF8338EC),
        accent = Color(0xFFFFD166),
        hat = HeroHat.HELMET,
        costCoins = 85,
      ),
    )

  val achievements =
    listOf(
      AchievementDef("first_jump", "First Hop!", "Jump 10 times on your adventure.", 10, "totalJumps", 15),
      AchievementDef("coin_fan", "Treasure Seeker", "Collect 30 shiny coins.", 30, "coinsCollected", 25),
      AchievementDef("dino_friend", "Dino Pal", "Complete your first level.", 1, "worldsCompleted", 30),
      AchievementDef("puzzle_whiz", "Puzzle Whiz", "Solve 3 time-travel puzzles.", 3, "puzzlesSolved", 35),
      AchievementDef("part_builder", "Time Mechanic", "Collect 5 Time Machine Parts.", 5, "partsCollected", 50),
      AchievementDef("crystal_master", "Crystal Collector", "Collect 10 Time Crystals.", 10, "crystalsCollected", 60),
      AchievementDef("time_legend", "Master of Time", "Complete all 15 levels across 5 worlds!", 15, "worldsCompleted", 150),
    )
}
