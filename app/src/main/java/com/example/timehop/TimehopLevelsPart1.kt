package com.example.timehop

import androidx.compose.ui.graphics.Color

private val DinoPalette1 =
  WorldPalette(
    skyTop = Color(0xFF56CFE1),
    skyBottom = Color(0xFFD8F3DC),
    hillBack = Color(0xFF74C69D),
    hillFront = Color(0xFF52B788),
    groundTop = Color(0xFF6BCB3D),
    groundBottom = Color(0xFF7F4F24),
    platformTop = Color(0xFF8AC926),
    platformBody = Color(0xFF9C6644),
    hazard = Color(0xFF3D314A),
  )

private val DinoPaletteVolcano =
  WorldPalette(
    skyTop = Color(0xFFFF7B54),
    skyBottom = Color(0xFFFFE5B4),
    hillBack = Color(0xFF9D6B53),
    hillFront = Color(0xFF6A994E),
    groundTop = Color(0xFF8AC926),
    groundBottom = Color(0xFF5C3A21),
    platformTop = Color(0xFFFFB703),
    platformBody = Color(0xFF7F4F24),
    hazard = Color(0xFFD90429),
  )

private val EgyptPaletteDay =
  WorldPalette(
    skyTop = Color(0xFFFF9F1C),
    skyBottom = Color(0xFFFFF3B0),
    hillBack = Color(0xFFE9C46A),
    hillFront = Color(0xFFF4A261),
    groundTop = Color(0xFFFFD166),
    groundBottom = Color(0xFFBC6C25),
    platformTop = Color(0xFFF4A261),
    platformBody = Color(0xFFB5651D),
    hazard = Color(0xFFC1121F),
  )

private val EgyptPaletteSunset =
  WorldPalette(
    skyTop = Color(0xFFE76F51),
    skyBottom = Color(0xFFFFE6A7),
    hillBack = Color(0xFFD4A373),
    hillFront = Color(0xFFBC6C25),
    groundTop = Color(0xFFE9C46A),
    groundBottom = Color(0xFF9C6644),
    platformTop = Color(0xFFFFCA3A),
    platformBody = Color(0xFF8D5524),
    hazard = Color(0xFF9B2226),
  )

fun buildDinoAndEgyptLevels(): List<TimeWorld> =
  listOf(
    // ================= DINOSAUR WORLD (3 LEVELS) =================
    TimeWorld(
      id = "dino_1",
      worldGroupId = "dino",
      levelNumber = 1,
      levelTitle = "Jungle Hatchery",
      index = 0,
      name = "Dinosaur World",
      subtitle = "Prehistoric jungle, friendly dinos & egg hunt!",
      badge = "Era 1 • Level 1",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 2850f,
      specialLabel = "Dino Eggs",
      specialIcon = "🥚",
      palette = DinoPalette1,
      groundSegments =
        listOf(
          GroundSegment(0f, 680f),
          GroundSegment(785f, 460f),
          GroundSegment(1350f, 390f),
          GroundSegment(1960f, 890f),
        ),
      platforms =
        listOf(
          PlatformRect(260f, 295f, 120f, 20f),
          PlatformRect(460f, 245f, 130f, 20f),
          PlatformRect(655f, 315f, 120f, 20f),
          PlatformRect(930f, 285f, 130f, 20f),
          PlatformRect(1120f, 230f, 120f, 20f),
          PlatformRect(1265f, 315f, 110f, 20f),
          PlatformRect(1510f, 275f, 130f, 20f),
          PlatformRect(2120f, 285f, 140f, 20f),
          PlatformRect(2320f, 235f, 130f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1735f, 370f, 230f, 24f, "Vine Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1650f,
          y = 318f,
          title = "Ancient Vine Bridge Puzzle",
          type = PuzzleType.MATCH3,
          instruction = "Tap in order: Leaf 🌿 → Volcano 🌋 → Dino 🦕!",
          sequence = listOf("🌿", "🌋", "🦕"),
        ),
      npcs =
        listOf(
          NpcDef("bibi", 340f, 370f, "dino", "🦕", "Bibi the Bronto", "Collect 4 Dino Eggs, grab the Chrono Gear 🔧, and solve the Vine Bridge puzzle ahead!"),
          NpcDef("trixie", 1480f, 370f, "babyDino", "🦖", "Trixie the Triceratops", "Tap ★ near the glowing stone console ahead to grow the Vine Bridge!"),
        ),
      hazards = listOf(HazardDef(870f, 356f, 46f, 14f), HazardDef(2265f, 356f, 48f, 14f)),
      enemies =
        listOf(
          EnemyDef(1020f, 340f, 920f, 1180f, 65f, "compy"),
          EnemyDef(2180f, 340f, 2080f, 2440f, 75f, "compy"),
        ),
      coins =
        listOf(
          PointItem(200f, 335f), PointItem(295f, 260f), PointItem(345f, 260f), PointItem(500f, 210f),
          PointItem(550f, 210f), PointItem(710f, 280f), PointItem(965f, 250f), PointItem(1165f, 195f),
          PointItem(1315f, 280f), PointItem(1555f, 240f), PointItem(2040f, 335f), PointItem(2170f, 250f),
          PointItem(2365f, 200f), PointItem(2520f, 335f),
        ),
      specials = listOf(PointItem(525f, 205f), PointItem(1180f, 190f), PointItem(1575f, 235f), PointItem(2385f, 195f)),
      crystals = listOf(PointItem(715f, 275f), PointItem(1850f, 315f), PointItem(2560f, 325f)),
      timePart = TimeMachinePart("part_dino_1", "Chrono Brass Gear", "⚙️", 1180f, 155f, "Chassis Frame"),
      checkpoints = listOf(PointItem(990f, 370f), PointItem(2030f, 370f)),
      portal = PointItem(2700f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Dino Eggs", 4),
          MissionDef("puzzle", "Solve the Vine Bridge puzzle", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "dino_2",
      worldGroupId = "dino",
      levelNumber = 2,
      levelTitle = "Fern Tree Canopy",
      index = 1,
      name = "Dinosaur World",
      subtitle = "Climb high jungle treetops & fossil ledges!",
      badge = "Era 1 • Level 2",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 2950f,
      specialLabel = "Dino Eggs",
      specialIcon = "🥚",
      palette = DinoPalette1,
      groundSegments =
        listOf(
          GroundSegment(0f, 600f),
          GroundSegment(730f, 520f),
          GroundSegment(1380f, 440f),
          GroundSegment(2070f, 880f),
        ),
      platforms =
        listOf(
          PlatformRect(240f, 290f, 120f, 20f),
          PlatformRect(420f, 225f, 140f, 20f),
          PlatformRect(610f, 290f, 120f, 20f),
          PlatformRect(880f, 285f, 125f, 20f),
          PlatformRect(1070f, 215f, 130f, 20f),
          PlatformRect(1265f, 300f, 115f, 20f),
          PlatformRect(1540f, 275f, 130f, 20f),
          PlatformRect(2230f, 285f, 135f, 20f),
          PlatformRect(2430f, 220f, 140f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1820f, 370f, 250f, 24f, "Log Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1730f,
          y = 318f,
          title = "Jungle Totem Lock",
          type = PuzzleType.MATCH3,
          instruction = "Match the Canopy Code: Egg 🥚 → Fern 🌿 → Rex 🦖!",
          sequence = listOf("🥚", "🌿", "🦖"),
        ),
      npcs =
        listOf(
          NpcDef("ptero", 290f, 370f, "dino", "🦅", "Pip the Pterodactyl", "Hop across the giant fern platforms! Don't miss the Amber Coil on the treetop!"),
        ),
      hazards = listOf(HazardDef(950f, 356f, 48f, 14f), HazardDef(2360f, 356f, 50f, 14f)),
      enemies =
        listOf(
          EnemyDef(1030f, 340f, 990f, 1210f, 75f, "compy"),
          EnemyDef(2180f, 340f, 2110f, 2340f, 82f, "compy"),
          EnemyDef(2580f, 340f, 2470f, 2720f, 82f, "compy"),
        ),
      coins =
        listOf(
          PointItem(280f, 255f), PointItem(465f, 190f), PointItem(655f, 255f), PointItem(925f, 250f),
          PointItem(1120f, 180f), PointItem(1310f, 265f), PointItem(1585f, 240f), PointItem(2275f, 250f),
          PointItem(2475f, 185f), PointItem(2680f, 335f),
        ),
      specials = listOf(PointItem(485f, 185f), PointItem(1135f, 175f), PointItem(1600f, 235f), PointItem(2495f, 180f)),
      crystals = listOf(PointItem(660f, 250f), PointItem(1940f, 315f), PointItem(2720f, 325f)),
      timePart = TimeMachinePart("part_dino_2", "Amber Flux Coil", "🌀", 2495f, 145f, "Chassis Frame"),
      checkpoints = listOf(PointItem(810f, 370f), PointItem(2130f, 370f)),
      portal = PointItem(2830f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Dino Eggs", 4),
          MissionDef("puzzle", "Lower the Log Bridge", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "dino_3",
      worldGroupId = "dino",
      levelNumber = 3,
      levelTitle = "Volcano Valley",
      index = 2,
      name = "Dinosaur World",
      subtitle = "Cross glowing lava ridges to open the Egypt portal!",
      badge = "Era 1 • Level 3",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3050f,
      specialLabel = "Dino Eggs",
      specialIcon = "🥚",
      palette = DinoPaletteVolcano,
      groundSegments =
        listOf(
          GroundSegment(0f, 640f),
          GroundSegment(780f, 480f),
          GroundSegment(1400f, 490f),
          GroundSegment(2040f, 1010f),
        ),
      platforms =
        listOf(
          PlatformRect(270f, 290f, 120f, 20f),
          PlatformRect(470f, 230f, 130f, 20f),
          PlatformRect(670f, 305f, 115f, 20f),
          PlatformRect(920f, 275f, 130f, 20f),
          PlatformRect(1120f, 215f, 130f, 20f),
          PlatformRect(1310f, 305f, 110f, 20f),
          PlatformRect(1560f, 270f, 135f, 20f),
          PlatformRect(1770f, 220f, 125f, 20f),
          PlatformRect(1935f, 305f, 110f, 20f),
          PlatformRect(2470f, 275f, 135f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2330f, 220f, 46f, 150f, "Volcano Gate"),
      puzzleConsole =
        PuzzleConfig(
          x = 2215f,
          y = 318f,
          title = "Volcano Obsidian Lock",
          type = PuzzleType.SEQUENCE4,
          instruction = "Tap the Dino Stones in order 1 → 2 → 3 → 4!",
          sequence = listOf("1️⃣", "2️⃣", "3️⃣", "4️⃣"),
        ),
      npcs =
        listOf(
          NpcDef("rex", 320f, 370f, "dino", "🦖", "Captain Rex", "Careful near lava pits! Unlock the Volcano Gate at the end to warp to Ancient Egypt!"),
        ),
      hazards = listOf(HazardDef(850f, 356f, 52f, 14f), HazardDef(1670f, 356f, 56f, 14f), HazardDef(2620f, 356f, 54f, 14f)),
      enemies =
        listOf(
          EnemyDef(1050f, 340f, 940f, 1220f, 84f, "compy"),
          EnemyDef(2500f, 340f, 2410f, 2600f, 88f, "compy"),
        ),
      coins =
        listOf(
          PointItem(310f, 255f), PointItem(520f, 195f), PointItem(715f, 270f), PointItem(970f, 240f),
          PointItem(1170f, 180f), PointItem(1355f, 270f), PointItem(1615f, 235f), PointItem(1820f, 185f),
          PointItem(2525f, 240f), PointItem(2740f, 335f),
        ),
      specials = listOf(PointItem(535f, 190f), PointItem(1185f, 175f), PointItem(1835f, 180f), PointItem(2545f, 235f)),
      crystals = listOf(PointItem(720f, 265f), PointItem(1625f, 230f), PointItem(2790f, 325f)),
      timePart = TimeMachinePart("part_dino_3", "Magma Rotor Plate", "🔩", 1835f, 140f, "Chassis Frame"),
      checkpoints = listOf(PointItem(1000f, 370f), PointItem(2110f, 370f)),
      portal = PointItem(2920f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Dino Eggs", 4),
          MissionDef("puzzle", "Open the Volcano Gate", 1),
          MissionDef("portal", "Warp to Ancient Egypt", 1),
        ),
    ),

    // ================= ANCIENT EGYPT (3 LEVELS) =================
    TimeWorld(
      id = "egypt_1",
      worldGroupId = "egypt",
      levelNumber = 1,
      levelTitle = "Golden Dunes",
      index = 3,
      name = "Ancient Egypt",
      subtitle = "Golden pyramids, hieroglyphs & secret doors!",
      badge = "Era 2 • Level 1",
      unlockCostCoins = 40,
      gravity = 1420f,
      width = 3000f,
      specialLabel = "Scarabs",
      specialIcon = "🪲",
      palette = EgyptPaletteDay,
      groundSegments =
        listOf(
          GroundSegment(0f, 720f),
          GroundSegment(830f, 500f),
          GroundSegment(1445f, 520f),
          GroundSegment(2075f, 925f),
        ),
      platforms =
        listOf(
          PlatformRect(280f, 295f, 120f, 20f),
          PlatformRect(480f, 240f, 130f, 20f),
          PlatformRect(705f, 315f, 115f, 20f),
          PlatformRect(970f, 280f, 130f, 20f),
          PlatformRect(1160f, 225f, 125f, 20f),
          PlatformRect(1330f, 310f, 115f, 20f),
          PlatformRect(1620f, 270f, 140f, 20f),
          PlatformRect(1840f, 220f, 120f, 20f),
          PlatformRect(1965f, 310f, 115f, 20f),
          PlatformRect(2450f, 275f, 130f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2300f, 220f, 46f, 150f, "Pyramid Door"),
      puzzleConsole =
        PuzzleConfig(
          x = 2195f,
          y = 318f,
          title = "Hieroglyph Symbol Lock",
          type = PuzzleType.MATCH3,
          instruction = "Unlock the Pyramid Door! Tap: Sun ☀️ → Eye 👁️ → Ankh ☥!",
          sequence = listOf("☀️", "👁️", "☥"),
        ),
      npcs =
        listOf(
          NpcDef("cleo", 310f, 370f, "cat", "🐱", "Cleo the Desert Cat", "Meow-welcome to Ancient Egypt! Find 4 Golden Scarabs and grab the Solar Dial Part!"),
          NpcDef("ra_pup", 1540f, 370f, "cat", "🦊", "Scribe Ra-Pup", "Code reminder: Sun ☀️, then Eye 👁️, then Ankh ☥!"),
        ),
      hazards = listOf(HazardDef(900f, 356f, 48f, 14f), HazardDef(1760f, 356f, 50f, 14f)),
      enemies =
        listOf(
          EnemyDef(1080f, 340f, 980f, 1260f, 75f, "scarabBot"),
          EnemyDef(2540f, 340f, 2410f, 2740f, 80f, "scarabBot"),
        ),
      coins =
        listOf(
          PointItem(220f, 335f), PointItem(320f, 260f), PointItem(525f, 205f), PointItem(755f, 280f),
          PointItem(1015f, 245f), PointItem(1205f, 190f), PointItem(1380f, 275f), PointItem(1675f, 235f),
          PointItem(1890f, 185f), PointItem(2015f, 275f), PointItem(2495f, 240f), PointItem(2660f, 335f),
        ),
      specials = listOf(PointItem(540f, 200f), PointItem(1220f, 185f), PointItem(1900f, 180f), PointItem(2515f, 235f)),
      crystals = listOf(PointItem(760f, 275f), PointItem(1690f, 230f), PointItem(2700f, 325f)),
      timePart = TimeMachinePart("part_egypt_1", "Golden Solar Dial", "🧭", 1900f, 140f, "Navigation Dial"),
      checkpoints = listOf(PointItem(1040f, 370f), PointItem(2130f, 370f)),
      portal = PointItem(2850f, 370f),
      missions =
        listOf(
          MissionDef("special", "Find 4 Hidden Scarabs", 4),
          MissionDef("puzzle", "Unlock the Pyramid Door", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "egypt_2",
      worldGroupId = "egypt",
      levelNumber = 2,
      levelTitle = "Sphinx Courtyard",
      index = 4,
      name = "Ancient Egypt",
      subtitle = "Cross sandstone pillars & awaken the oasis bridge!",
      badge = "Era 2 • Level 2",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3050f,
      specialLabel = "Scarabs",
      specialIcon = "🪲",
      palette = EgyptPaletteDay,
      groundSegments =
        listOf(
          GroundSegment(0f, 650f),
          GroundSegment(780f, 520f),
          GroundSegment(1440f, 390f),
          GroundSegment(2070f, 980f),
        ),
      platforms =
        listOf(
          PlatformRect(250f, 290f, 120f, 20f),
          PlatformRect(440f, 230f, 130f, 20f),
          PlatformRect(650f, 305f, 120f, 20f),
          PlatformRect(920f, 280f, 130f, 20f),
          PlatformRect(1130f, 220f, 130f, 20f),
          PlatformRect(1310f, 305f, 115f, 20f),
          PlatformRect(1560f, 265f, 130f, 20f),
          PlatformRect(2230f, 275f, 135f, 20f),
          PlatformRect(2440f, 215f, 140f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1830f, 370f, 240f, 24f, "Oasis Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1735f,
          y = 318f,
          title = "Sphinx Bridge Riddle",
          type = PuzzleType.MATCH3,
          instruction = "Tap in order: Camel 🐪 → Pyramid 🔺 → Sun ☀️!",
          sequence = listOf("🐪", "🔺", "☀️"),
        ),
      npcs =
        listOf(
          NpcDef("sphinx", 300f, 370f, "cat", "🦁", "Mini-Sphinx", "Solve the riddle bridge ahead and find the Scarab Lens high on the courtyard ledges!"),
        ),
      hazards = listOf(HazardDef(850f, 356f, 48f, 14f), HazardDef(2360f, 356f, 52f, 14f)),
      enemies =
        listOf(
          EnemyDef(1050f, 340f, 950f, 1240f, 82f, "scarabBot"),
          EnemyDef(2580f, 340f, 2460f, 2780f, 88f, "scarabBot"),
        ),
      coins =
        listOf(
          PointItem(290f, 255f), PointItem(490f, 195f), PointItem(695f, 270f), PointItem(970f, 245f),
          PointItem(1180f, 185f), PointItem(1355f, 270f), PointItem(1610f, 230f), PointItem(2280f, 240f),
          PointItem(2490f, 180f), PointItem(2740f, 335f),
        ),
      specials = listOf(PointItem(505f, 190f), PointItem(1195f, 180f), PointItem(1625f, 225f), PointItem(2510f, 175f)),
      crystals = listOf(PointItem(700f, 265f), PointItem(1950f, 315f), PointItem(2770f, 325f)),
      timePart = TimeMachinePart("part_egypt_2", "Scarab Crystal Lens", "🔍", 1195f, 140f, "Navigation Dial"),
      checkpoints = listOf(PointItem(980f, 370f), PointItem(2130f, 370f)),
      portal = PointItem(2910f, 370f),
      missions =
        listOf(
          MissionDef("special", "Find 4 Hidden Scarabs", 4),
          MissionDef("puzzle", "Raise the Oasis Bridge", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "egypt_3",
      worldGroupId = "egypt",
      levelNumber = 3,
      levelTitle = "Pharaoh Vault",
      index = 5,
      name = "Ancient Egypt",
      subtitle = "Sunset treasure chamber guarding the Medieval Portal!",
      badge = "Era 2 • Level 3",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3100f,
      specialLabel = "Scarabs",
      specialIcon = "🪲",
      palette = EgyptPaletteSunset,
      groundSegments =
        listOf(
          GroundSegment(0f, 670f),
          GroundSegment(800f, 510f),
          GroundSegment(1450f, 500f),
          GroundSegment(2090f, 1010f),
        ),
      platforms =
        listOf(
          PlatformRect(260f, 290f, 125f, 20f),
          PlatformRect(470f, 235f, 130f, 20f),
          PlatformRect(685f, 310f, 115f, 20f),
          PlatformRect(950f, 275f, 130f, 20f),
          PlatformRect(1150f, 215f, 130f, 20f),
          PlatformRect(1335f, 305f, 115f, 20f),
          PlatformRect(1600f, 270f, 135f, 20f),
          PlatformRect(1810f, 215f, 130f, 20f),
          PlatformRect(1970f, 305f, 115f, 20f),
          PlatformRect(2530f, 270f, 135f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2370f, 220f, 46f, 150f, "Pharaoh Vault Gate"),
      puzzleConsole =
        PuzzleConfig(
          x = 2255f,
          y = 318f,
          title = "Pharaoh Vault Power Lock",
          type = PuzzleType.TOGGLE_ALL,
          instruction = "Power all 4 Sun Lamps (🌑) until they shine bright (⚡)!",
          sequence = listOf("🌑", "🌑", "🌑", "🌑"),
        ),
      npcs =
        listOf(
          NpcDef("pharaoh", 315f, 370f, "cat", "👑", "Prince Tut", "Light the Vault Lamps to unlock our royal portal into the Medieval Kingdom!"),
        ),
      hazards = listOf(HazardDef(880f, 356f, 48f, 14f), HazardDef(1720f, 356f, 52f, 14f), HazardDef(2690f, 356f, 52f, 14f)),
      enemies =
        listOf(
          EnemyDef(1070f, 340f, 960f, 1250f, 88f, "scarabBot"),
          EnemyDef(2580f, 340f, 2450f, 2670f, 90f, "scarabBot"),
        ),
      coins =
        listOf(
          PointItem(305f, 255f), PointItem(520f, 200f), PointItem(730f, 275f), PointItem(1000f, 240f),
          PointItem(1200f, 180f), PointItem(1380f, 270f), PointItem(1650f, 235f), PointItem(1860f, 180f),
          PointItem(2580f, 235f), PointItem(2820f, 335f),
        ),
      specials = listOf(PointItem(535f, 195f), PointItem(1215f, 175f), PointItem(1875f, 175f), PointItem(2595f, 230f)),
      crystals = listOf(PointItem(735f, 270f), PointItem(1665f, 230f), PointItem(2840f, 325f)),
      timePart = TimeMachinePart("part_egypt_3", "Sunstone Prism", "🔶", 2595f, 190f, "Navigation Dial"),
      checkpoints = listOf(PointItem(1020f, 370f), PointItem(2150f, 370f)),
      portal = PointItem(2960f, 370f),
      missions =
        listOf(
          MissionDef("special", "Find 4 Hidden Scarabs", 4),
          MissionDef("puzzle", "Power the Pharaoh Vault", 1),
          MissionDef("portal", "Warp to Medieval Kingdom", 1),
        ),
    ),
  )
