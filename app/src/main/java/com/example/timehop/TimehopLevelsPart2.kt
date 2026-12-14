package com.example.timehop

import androidx.compose.ui.graphics.Color

private val MedievalPaletteDay =
  WorldPalette(
    skyTop = Color(0xFF4EA8DE),
    skyBottom = Color(0xFFE0FBFC),
    hillBack = Color(0xFF80ED99),
    hillFront = Color(0xFF57CC99),
    groundTop = Color(0xFF6BCB3D),
    groundBottom = Color(0xFF6C757D),
    platformTop = Color(0xFFADB5BD),
    platformBody = Color(0xFF6C757D),
    hazard = Color(0xFFD90429),
  )

private val MedievalPaletteDusk =
  WorldPalette(
    skyTop = Color(0xFF5E60CE),
    skyBottom = Color(0xFFFFD6FF),
    hillBack = Color(0xFF64DFDF),
    hillFront = Color(0xFF48BFE3),
    groundTop = Color(0xFF57CC99),
    groundBottom = Color(0xFF495057),
    platformTop = Color(0xFFCED4DA),
    platformBody = Color(0xFF495057),
    hazard = Color(0xFFFF0054),
  )

private val FuturePaletteNeon =
  WorldPalette(
    skyTop = Color(0xFF2B2D42),
    skyBottom = Color(0xFF4CC9F0),
    hillBack = Color(0xFF4361EE),
    hillFront = Color(0xFF3A0CA3),
    groundTop = Color(0xFF00F5D4),
    groundBottom = Color(0xFF2B2D42),
    platformTop = Color(0xFF4CC9F0),
    platformBody = Color(0xFF3F37C9),
    hazard = Color(0xFFFF006E),
  )

private val SpacePaletteDeep =
  WorldPalette(
    skyTop = Color(0xFF10002B),
    skyBottom = Color(0xFF3C096C),
    hillBack = Color(0xFF7B2CBF),
    hillFront = Color(0xFF5A189A),
    groundTop = Color(0xFFC77DFF),
    groundBottom = Color(0xFF3C096C),
    platformTop = Color(0xFFFF9E00),
    platformBody = Color(0xFF7B2CBF),
    hazard = Color(0xFFFF0054),
  )

fun buildMedievalFutureSpaceLevels(): List<TimeWorld> =
  listOf(
    // ================= MEDIEVAL KINGDOM (3 LEVELS) =================
    TimeWorld(
      id = "medieval_1",
      worldGroupId = "medieval",
      levelNumber = 1,
      levelTitle = "Sunny Castle Moat",
      index = 6,
      name = "Medieval Kingdom",
      subtitle = "Castles, friendly knights, dragons & royal relics!",
      badge = "Era 3 • Level 1",
      unlockCostCoins = 60,
      gravity = 1420f,
      width = 3100f,
      specialLabel = "Relics",
      specialIcon = "👑",
      palette = MedievalPaletteDay,
      groundSegments =
        listOf(
          GroundSegment(0f, 740f),
          GroundSegment(850f, 540f),
          GroundSegment(1500f, 320f),
          GroundSegment(2070f, 1030f),
        ),
      platforms =
        listOf(
          PlatformRect(290f, 295f, 125f, 20f),
          PlatformRect(495f, 240f, 130f, 20f),
          PlatformRect(730f, 315f, 115f, 20f),
          PlatformRect(980f, 280f, 130f, 20f),
          PlatformRect(1180f, 225f, 130f, 20f),
          PlatformRect(1380f, 310f, 115f, 20f),
          PlatformRect(1560f, 270f, 130f, 20f),
          PlatformRect(2240f, 280f, 140f, 20f),
          PlatformRect(2460f, 225f, 140f, 20f),
          PlatformRect(2680f, 275f, 130f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1820f, 370f, 250f, 24f, "Drawbridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1735f,
          y = 318f,
          title = "Royal Drawbridge Torches",
          type = PuzzleType.SEQUENCE4,
          instruction = "Tap Royal Badges 1 → 2 → 3 → 4 to lower the Castle Drawbridge!",
          sequence = listOf("1️⃣", "2️⃣", "3️⃣", "4️⃣"),
        ),
      npcs =
        listOf(
          NpcDef("barnaby", 330f, 370f, "knight", "🛡️", "Sir Barnaby", "Huzzah! Gather 4 Royal Relics and find the Chronos Spring for your Time Machine!"),
          NpcDef("ember", 1580f, 370f, "dragon", "🐲", "Ember the Baby Dragon", "Puff! Tap the Torch Console ahead from 1 to 4!"),
        ),
      hazards = listOf(HazardDef(920f, 356f, 48f, 14f), HazardDef(2380f, 356f, 50f, 14f)),
      enemies =
        listOf(
          EnemyDef(1100f, 340f, 1000f, 1310f, 80f, "guard"),
          EnemyDef(2560f, 340f, 2470f, 2790f, 88f, "guard"),
        ),
      coins =
        listOf(
          PointItem(220f, 335f), PointItem(335f, 260f), PointItem(540f, 205f), PointItem(775f, 280f),
          PointItem(1025f, 245f), PointItem(1225f, 190f), PointItem(1425f, 275f), PointItem(1610f, 235f),
          PointItem(2295f, 245f), PointItem(2515f, 190f), PointItem(2730f, 240f), PointItem(2820f, 335f),
        ),
      specials = listOf(PointItem(555f, 200f), PointItem(1245f, 185f), PointItem(1625f, 230f), PointItem(2530f, 185f)),
      crystals = listOf(PointItem(780f, 275f), PointItem(1945f, 310f), PointItem(2745f, 235f)),
      timePart = TimeMachinePart("part_med_1", "Chronos Clock Spring", "🕰️", 2530f, 145f, "Chrono Gears"),
      checkpoints = listOf(PointItem(1030f, 370f), PointItem(2150f, 370f)),
      portal = PointItem(2950f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Royal Relics", 4),
          MissionDef("puzzle", "Lower the Castle Drawbridge", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "medieval_2",
      worldGroupId = "medieval",
      levelNumber = 2,
      levelTitle = "Knight Village",
      index = 7,
      name = "Medieval Kingdom",
      subtitle = "Bounce across village rooftops & wizard towers!",
      badge = "Era 3 • Level 2",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3080f,
      specialLabel = "Relics",
      specialIcon = "👑",
      palette = MedievalPaletteDay,
      groundSegments =
        listOf(
          GroundSegment(0f, 680f),
          GroundSegment(820f, 540f),
          GroundSegment(1500f, 440f),
          GroundSegment(2120f, 960f),
        ),
      platforms =
        listOf(
          PlatformRect(260f, 290f, 125f, 20f),
          PlatformRect(465f, 230f, 130f, 20f),
          PlatformRect(685f, 305f, 120f, 20f),
          PlatformRect(960f, 275f, 130f, 20f),
          PlatformRect(1165f, 215f, 130f, 20f),
          PlatformRect(1365f, 300f, 115f, 20f),
          PlatformRect(1620f, 265f, 135f, 20f),
          PlatformRect(1840f, 215f, 120f, 20f),
          PlatformRect(1990f, 305f, 115f, 20f),
          PlatformRect(2530f, 270f, 135f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2380f, 220f, 46f, 150f, "Wizard Tower Gate"),
      puzzleConsole =
        PuzzleConfig(
          x = 2265f,
          y = 318f,
          title = "Wizard Spell Runes",
          type = PuzzleType.MATCH3,
          instruction = "Cast the door spell: Crown 👑 → Dragon 🐲 → Star ✨!",
          sequence = listOf("👑", "🐲", "✨"),
        ),
      npcs =
        listOf(
          NpcDef("merlin", 310f, 370f, "knight", "🧙", "Wizard Wally", "Seek the Royal Cog hidden above the rooftops and unlock the Wizard Gate!"),
        ),
      hazards = listOf(HazardDef(900f, 356f, 48f, 14f), HazardDef(1760f, 356f, 52f, 14f)),
      enemies =
        listOf(
          EnemyDef(1080f, 340f, 970f, 1260f, 84f, "guard"),
          EnemyDef(2580f, 340f, 2460f, 2780f, 92f, "guard"),
        ),
      coins =
        listOf(
          PointItem(305f, 255f), PointItem(515f, 195f), PointItem(730f, 270f), PointItem(1010f, 240f),
          PointItem(1215f, 180f), PointItem(1410f, 265f), PointItem(1670f, 230f), PointItem(1890f, 180f),
          PointItem(2580f, 235f), PointItem(2820f, 335f),
        ),
      specials = listOf(PointItem(530f, 190f), PointItem(1230f, 175f), PointItem(1900f, 175f), PointItem(2595f, 230f)),
      crystals = listOf(PointItem(740f, 265f), PointItem(1685f, 225f), PointItem(2840f, 325f)),
      timePart = TimeMachinePart("part_med_2", "Royal Pendulum Cog", "⚙️", 1900f, 140f, "Chrono Gears"),
      checkpoints = listOf(PointItem(1010f, 370f), PointItem(2170f, 370f)),
      portal = PointItem(2950f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Royal Relics", 4),
          MissionDef("puzzle", "Open the Wizard Gate", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "medieval_3",
      worldGroupId = "medieval",
      levelNumber = 3,
      levelTitle = "Dragon Keep",
      index = 8,
      name = "Medieval Kingdom",
      subtitle = "Cross twilight battlements to open the Future portal!",
      badge = "Era 3 • Level 3",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3150f,
      specialLabel = "Relics",
      specialIcon = "👑",
      palette = MedievalPaletteDusk,
      groundSegments =
        listOf(
          GroundSegment(0f, 680f),
          GroundSegment(820f, 520f),
          GroundSegment(1480f, 360f),
          GroundSegment(2100f, 1050f),
        ),
      platforms =
        listOf(
          PlatformRect(270f, 290f, 125f, 20f),
          PlatformRect(480f, 230f, 130f, 20f),
          PlatformRect(690f, 305f, 115f, 20f),
          PlatformRect(960f, 275f, 130f, 20f),
          PlatformRect(1170f, 215f, 130f, 20f),
          PlatformRect(1360f, 300f, 115f, 20f),
          PlatformRect(1565f, 265f, 130f, 20f),
          PlatformRect(2280f, 275f, 135f, 20f),
          PlatformRect(2500f, 220f, 140f, 20f),
          PlatformRect(2720f, 270f, 130f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1840f, 370f, 260f, 24f, "Dragon Sky-Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1745f,
          y = 318f,
          title = "Dragon Keep Torch Matrix",
          type = PuzzleType.TOGGLE_ALL,
          instruction = "Tap all 4 Dragon Braziers (🔥) to power the Sky-Bridge!",
          sequence = listOf("🔥", "🔥", "🔥", "🔥"),
        ),
      npcs =
        listOf(
          NpcDef("gold_dragon", 320f, 370f, "dragon", "🐉", "Elder Drake", "Light the Dragon Braziers ahead and grab the Dragon Rune Core for your Time Machine!"),
        ),
      hazards = listOf(HazardDef(900f, 356f, 50f, 14f), HazardDef(2430f, 356f, 54f, 14f)),
      enemies =
        listOf(
          EnemyDef(1090f, 340f, 970f, 1280f, 88f, "guard"),
          EnemyDef(2620f, 340f, 2510f, 2850f, 94f, "guard"),
        ),
      coins =
        listOf(
          PointItem(315f, 255f), PointItem(525f, 195f), PointItem(735f, 270f), PointItem(1010f, 240f),
          PointItem(1220f, 180f), PointItem(1405f, 265f), PointItem(1615f, 230f), PointItem(2330f, 240f),
          PointItem(2550f, 185f), PointItem(2770f, 235f),
        ),
      specials = listOf(PointItem(540f, 190f), PointItem(1235f, 175f), PointItem(1630f, 225f), PointItem(2565f, 180f)),
      crystals = listOf(PointItem(740f, 265f), PointItem(1965f, 310f), PointItem(2785f, 230f)),
      timePart = TimeMachinePart("part_med_3", "Dragon Chrono Core", "🛡️", 1235f, 140f, "Chrono Gears"),
      checkpoints = listOf(PointItem(1010f, 370f), PointItem(2180f, 370f)),
      portal = PointItem(2990f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Royal Relics", 4),
          MissionDef("puzzle", "Power the Dragon Bridge", 1),
          MissionDef("portal", "Warp to Future City", 1),
        ),
    ),

    // ================= FUTURE CITY (3 LEVELS) =================
    TimeWorld(
      id = "future_1",
      worldGroupId = "future",
      levelNumber = 1,
      levelTitle = "Neon Skywalk",
      index = 9,
      name = "Future City",
      subtitle = "Hovering robots, neon circuits & energy cores!",
      badge = "Era 4 • Level 1",
      unlockCostCoins = 80,
      gravity = 1420f,
      width = 3200f,
      specialLabel = "Energy Cores",
      specialIcon = "🔋",
      palette = FuturePaletteNeon,
      groundSegments =
        listOf(
          GroundSegment(0f, 720f),
          GroundSegment(840f, 540f),
          GroundSegment(1495f, 425f),
          GroundSegment(2170f, 1030f),
        ),
      platforms =
        listOf(
          PlatformRect(290f, 290f, 125f, 20f),
          PlatformRect(495f, 235f, 135f, 20f),
          PlatformRect(720f, 310f, 115f, 20f),
          PlatformRect(990f, 275f, 135f, 20f),
          PlatformRect(1200f, 220f, 130f, 20f),
          PlatformRect(1380f, 305f, 115f, 20f),
          PlatformRect(1620f, 265f, 135f, 20f),
          PlatformRect(2330f, 275f, 140f, 20f),
          PlatformRect(2545f, 220f, 140f, 20f),
          PlatformRect(2765f, 270f, 130f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1920f, 370f, 250f, 24f, "Holo Sky-Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1835f,
          y = 318f,
          title = "Holo-Bridge Power Circuit",
          type = PuzzleType.TOGGLE_ALL,
          instruction = "Tap all 4 Offline Nodes (🔴) until every node glows ⚡!",
          sequence = listOf("🔴", "🔴", "🔴", "🔴"),
        ),
      npcs =
        listOf(
          NpcDef("bot7", 330f, 370f, "robot", "🤖", "Bot-7 Helper", "Beep-boop! Collect 4 Energy Cores and grab the Neon Battery for your Time Machine!"),
          NpcDef("spark", 1610f, 370f, "robot", "⚡", "Professor Spark", "Tap the 4 circuit nodes ahead to energize the Holo Sky-Bridge!"),
        ),
      hazards = listOf(HazardDef(930f, 356f, 48f, 14f), HazardDef(2460f, 356f, 52f, 14f)),
      enemies =
        listOf(
          EnemyDef(1110f, 332f, 1000f, 1330f, 88f, "drone"),
          EnemyDef(2650f, 332f, 2540f, 2880f, 94f, "drone"),
        ),
      coins =
        listOf(
          PointItem(220f, 335f), PointItem(335f, 255f), PointItem(540f, 200f), PointItem(765f, 275f),
          PointItem(1040f, 240f), PointItem(1245f, 185f), PointItem(1425f, 270f), PointItem(1670f, 230f),
          PointItem(2380f, 240f), PointItem(2595f, 185f), PointItem(2815f, 235f), PointItem(2910f, 335f),
        ),
      specials = listOf(PointItem(560f, 195f), PointItem(1265f, 180f), PointItem(1685f, 225f), PointItem(2615f, 180f)),
      crystals = listOf(PointItem(775f, 270f), PointItem(2045f, 310f), PointItem(2830f, 230f)),
      timePart = TimeMachinePart("part_future_1", "Neon Hyper Battery", "🔋", 2615f, 140f, "Power Core"),
      checkpoints = listOf(PointItem(1040f, 370f), PointItem(2240f, 370f)),
      portal = PointItem(3040f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Energy Cores", 4),
          MissionDef("puzzle", "Power the Holo Sky-Bridge", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "future_2",
      worldGroupId = "future",
      levelNumber = 2,
      levelTitle = "Hover Factory",
      index = 10,
      name = "Future City",
      subtitle = "Ride cyber assembly ledges & unlock security laser doors!",
      badge = "Era 4 • Level 2",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3200f,
      specialLabel = "Energy Cores",
      specialIcon = "🔋",
      palette = FuturePaletteNeon,
      groundSegments =
        listOf(
          GroundSegment(0f, 700f),
          GroundSegment(830f, 540f),
          GroundSegment(1510f, 520f),
          GroundSegment(2170f, 1030f),
        ),
      platforms =
        listOf(
          PlatformRect(280f, 285f, 125f, 20f),
          PlatformRect(490f, 225f, 130f, 20f),
          PlatformRect(710f, 305f, 120f, 20f),
          PlatformRect(980f, 275f, 135f, 20f),
          PlatformRect(1195f, 215f, 130f, 20f),
          PlatformRect(1390f, 300f, 115f, 20f),
          PlatformRect(1660f, 265f, 135f, 20f),
          PlatformRect(1875f, 210f, 130f, 20f),
          PlatformRect(2030f, 300f, 115f, 20f),
          PlatformRect(2620f, 270f, 135f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2460f, 220f, 46f, 150f, "Cyber Laser Gate"),
      puzzleConsole =
        PuzzleConfig(
          x = 2345f,
          y = 318f,
          title = "Cyber Security Sequence",
          type = PuzzleType.SEQUENCE4,
          instruction = "Enter Passcode 1 → 2 → 3 → 4 to drop the Laser Gate!",
          sequence = listOf("1️⃣", "2️⃣", "3️⃣", "4️⃣"),
        ),
      npcs =
        listOf(
          NpcDef("zip", 325f, 370f, "robot", "🦾", "Zip-Bot", "Grab the Holo Processor Chip up on the assembly line before heading to the Laser Gate!"),
        ),
      hazards = listOf(HazardDef(910f, 356f, 50f, 14f), HazardDef(1790f, 356f, 54f, 14f), HazardDef(2770f, 356f, 52f, 14f)),
      enemies =
        listOf(
          EnemyDef(1100f, 332f, 990f, 1320f, 92f, "drone"),
          EnemyDef(2660f, 332f, 2540f, 2750f, 96f, "drone"),
        ),
      coins =
        listOf(
          PointItem(325f, 250f), PointItem(535f, 190f), PointItem(755f, 270f), PointItem(1030f, 240f),
          PointItem(1245f, 180f), PointItem(1435f, 265f), PointItem(1710f, 230f), PointItem(1925f, 175f),
          PointItem(2670f, 235f), PointItem(2900f, 335f),
        ),
      specials = listOf(PointItem(550f, 185f), PointItem(1260f, 175f), PointItem(1940f, 170f), PointItem(2685f, 230f)),
      crystals = listOf(PointItem(760f, 265f), PointItem(1720f, 225f), PointItem(2920f, 325f)),
      timePart = TimeMachinePart("part_future_2", "Holo Microchip", "💾", 1940f, 135f, "Power Core"),
      checkpoints = listOf(PointItem(1030f, 370f), PointItem(2230f, 370f)),
      portal = PointItem(3050f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Energy Cores", 4),
          MissionDef("puzzle", "Unlock the Laser Gate", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "future_3",
      worldGroupId = "future",
      levelNumber = 3,
      levelTitle = "Quantum Spire",
      index = 11,
      name = "Future City",
      subtitle = "Power the orbital launch pad to blast into Space World!",
      badge = "Era 4 • Level 3",
      unlockCostCoins = 0,
      gravity = 1420f,
      width = 3250f,
      specialLabel = "Energy Cores",
      specialIcon = "🔋",
      palette = FuturePaletteNeon,
      groundSegments =
        listOf(
          GroundSegment(0f, 700f),
          GroundSegment(830f, 540f),
          GroundSegment(1510f, 400f),
          GroundSegment(2180f, 1070f),
        ),
      platforms =
        listOf(
          PlatformRect(290f, 285f, 125f, 20f),
          PlatformRect(500f, 225f, 130f, 20f),
          PlatformRect(725f, 305f, 115f, 20f),
          PlatformRect(995f, 270f, 135f, 20f),
          PlatformRect(1205f, 215f, 130f, 20f),
          PlatformRect(1395f, 300f, 115f, 20f),
          PlatformRect(1630f, 260f, 135f, 20f),
          PlatformRect(2350f, 275f, 140f, 20f),
          PlatformRect(2565f, 220f, 140f, 20f),
          PlatformRect(2790f, 270f, 130f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1910f, 370f, 270f, 24f, "Quantum Plasma Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1815f,
          y = 318f,
          title = "Quantum Launch Synchronizer",
          type = PuzzleType.MATCH3,
          instruction = "Align Warp Sequence: Battery 🔋 → Robot 🤖 → Rocket 🚀!",
          sequence = listOf("🔋", "🤖", "🚀"),
        ),
      npcs =
        listOf(
          NpcDef("nova", 330f, 370f, "robot", "🚀", "Commander Nova", "Collect the Turbo Ion Thruster and reach the launch portal for Space World!"),
        ),
      hazards = listOf(HazardDef(920f, 356f, 50f, 14f), HazardDef(2490f, 356f, 54f, 14f)),
      enemies =
        listOf(
          EnemyDef(1120f, 332f, 1000f, 1340f, 94f, "drone"),
          EnemyDef(2670f, 332f, 2560f, 2900f, 98f, "drone"),
        ),
      coins =
        listOf(
          PointItem(335f, 250f), PointItem(545f, 190f), PointItem(770f, 270f), PointItem(1045f, 235f),
          PointItem(1255f, 180f), PointItem(1440f, 265f), PointItem(1680f, 225f), PointItem(2400f, 240f),
          PointItem(2615f, 185f), PointItem(2840f, 235f),
        ),
      specials = listOf(PointItem(560f, 185f), PointItem(1270f, 175f), PointItem(1695f, 220f), PointItem(2630f, 180f)),
      crystals = listOf(PointItem(775f, 265f), PointItem(2045f, 310f), PointItem(2855f, 230f)),
      timePart = TimeMachinePart("part_future_3", "Quantum Capacitor", "⚡", 1270f, 140f, "Power Core"),
      checkpoints = listOf(PointItem(1040f, 370f), PointItem(2250f, 370f)),
      portal = PointItem(3090f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Energy Cores", 4),
          MissionDef("puzzle", "Sync Quantum Bridge", 1),
          MissionDef("portal", "Warp to Space World", 1),
        ),
    ),

    // ================= SPACE WORLD (3 LEVELS) =================
    TimeWorld(
      id = "space_1",
      worldGroupId = "space",
      levelNumber = 1,
      levelTitle = "Candy Crater Moon",
      index = 12,
      name = "Space World",
      subtitle = "Low-gravity alien planets & Time Machine parts!",
      badge = "Era 5 • Level 1",
      unlockCostCoins = 100,
      gravity = 1060f,
      width = 3350f,
      specialLabel = "Cosmic Stars",
      specialIcon = "🌟",
      palette = SpacePaletteDeep,
      groundSegments =
        listOf(
          GroundSegment(0f, 720f),
          GroundSegment(860f, 540f),
          GroundSegment(1540f, 540f),
          GroundSegment(2220f, 1130f),
        ),
      platforms =
        listOf(
          PlatformRect(280f, 285f, 125f, 20f),
          PlatformRect(500f, 225f, 135f, 20f),
          PlatformRect(730f, 300f, 120f, 20f),
          PlatformRect(1010f, 265f, 135f, 20f),
          PlatformRect(1220f, 205f, 135f, 20f),
          PlatformRect(1410f, 295f, 120f, 20f),
          PlatformRect(1680f, 255f, 140f, 20f),
          PlatformRect(1900f, 200f, 130f, 20f),
          PlatformRect(2090f, 295f, 120f, 20f),
          PlatformRect(2770f, 265f, 135f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2610f, 220f, 46f, 150f, "Time Machine Gate"),
      puzzleConsole =
        PuzzleConfig(
          x = 2495f,
          y = 318f,
          title = "Time Gate Gear Lock",
          type = PuzzleType.TOGGLE_ALL,
          instruction = "Tap all 4 Time Gears (⚙️) to lock them into Overdrive (✨)!",
          sequence = listOf("⚙️", "⚙️", "⚙️", "⚙️"),
        ),
      npcs =
        listOf(
          NpcDef("zorp", 330f, 370f, "alien", "👾", "Zorp the Alien", "Zoop! Enjoy bouncy low gravity, grab the Star Antenna, and collect 4 Cosmic Stars!"),
          NpcDef("comet", 1660f, 370f, "alien", "🛸", "Captain Comet", "Align the 4 Time Gears ahead to open the Crater Gate!"),
        ),
      hazards = listOf(HazardDef(940f, 356f, 48f, 14f), HazardDef(1820f, 356f, 50f, 14f)),
      enemies =
        listOf(
          EnemyDef(1130f, 336f, 1020f, 1350f, 88f, "blob"),
          EnemyDef(2880f, 336f, 2750f, 3060f, 95f, "blob"),
        ),
      coins =
        listOf(
          PointItem(220f, 335f), PointItem(330f, 250f), PointItem(545f, 190f), PointItem(780f, 265f),
          PointItem(1055f, 230f), PointItem(1270f, 170f), PointItem(1460f, 260f), PointItem(1730f, 220f),
          PointItem(1950f, 165f), PointItem(2140f, 260f), PointItem(2820f, 230f), PointItem(2990f, 335f),
        ),
      specials = listOf(PointItem(565f, 185f), PointItem(1290f, 165f), PointItem(1970f, 160f), PointItem(2840f, 225f)),
      crystals = listOf(PointItem(790f, 260f), PointItem(1745f, 215f), PointItem(3040f, 325f)),
      timePart = TimeMachinePart("part_space_1", "Starlight Antenna", "📡", 1970f, 120f, "Warp Engine"),
      checkpoints = listOf(PointItem(1040f, 370f), PointItem(2330f, 370f)),
      portal = PointItem(3180f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Cosmic Stars", 4),
          MissionDef("puzzle", "Align the Crater Gears", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "space_2",
      worldGroupId = "space",
      levelNumber = 2,
      levelTitle = "Asteroid Hop",
      index = 13,
      name = "Space World",
      subtitle = "Float across purple asteroid bridges & cosmic rings!",
      badge = "Era 5 • Level 2",
      unlockCostCoins = 0,
      gravity = 1060f,
      width = 3300f,
      specialLabel = "Cosmic Stars",
      specialIcon = "🌟",
      palette = SpacePaletteDeep,
      groundSegments =
        listOf(
          GroundSegment(0f, 680f),
          GroundSegment(830f, 520f),
          GroundSegment(1500f, 400f),
          GroundSegment(2190f, 1110f),
        ),
      platforms =
        listOf(
          PlatformRect(280f, 280f, 125f, 20f),
          PlatformRect(490f, 220f, 135f, 20f),
          PlatformRect(715f, 295f, 115f, 20f),
          PlatformRect(990f, 265f, 135f, 20f),
          PlatformRect(1200f, 205f, 135f, 20f),
          PlatformRect(1390f, 295f, 115f, 20f),
          PlatformRect(1630f, 255f, 135f, 20f),
          PlatformRect(2360f, 265f, 140f, 20f),
          PlatformRect(2590f, 210f, 140f, 20f),
          PlatformRect(2820f, 265f, 135f, 20f),
        ),
      puzzleBridge = PuzzleBarrier(1900f, 370f, 290f, 24f, "Starlight Nebula Bridge"),
      puzzleConsole =
        PuzzleConfig(
          x = 1805f,
          y = 318f,
          title = "Nebula Constellation Lock",
          type = PuzzleType.MATCH3,
          instruction = "Connect the Stars: Moon 🌙 → Comet ☄️ → Galaxy 🌌!",
          sequence = listOf("🌙", "☄️", "🌌"),
        ),
      npcs =
        listOf(
          NpcDef("lumi", 325f, 370f, "alien", "👽", "Lumi the Star-Hopper", "Pick up the Plasma Gyro Ring on the high asteroid and activate the Nebula Bridge!"),
        ),
      hazards = listOf(HazardDef(910f, 356f, 50f, 14f), HazardDef(2500f, 356f, 54f, 14f)),
      enemies =
        listOf(
          EnemyDef(1120f, 336f, 1000f, 1310f, 92f, "blob"),
          EnemyDef(2740f, 336f, 2610f, 2940f, 98f, "blob"),
        ),
      coins =
        listOf(
          PointItem(330f, 245f), PointItem(540f, 185f), PointItem(760f, 260f), PointItem(1040f, 230f),
          PointItem(1250f, 170f), PointItem(1435f, 260f), PointItem(1680f, 220f), PointItem(2410f, 230f),
          PointItem(2640f, 175f), PointItem(2870f, 230f),
        ),
      specials = listOf(PointItem(555f, 180f), PointItem(1270f, 165f), PointItem(1695f, 215f), PointItem(2660f, 170f)),
      crystals = listOf(PointItem(765f, 255f), PointItem(2045f, 310f), PointItem(2885f, 225f)),
      timePart = TimeMachinePart("part_space_2", "Plasma Gyro Ring", "🪐", 1270f, 125f, "Warp Engine"),
      checkpoints = listOf(PointItem(1030f, 370f), PointItem(2260f, 370f)),
      portal = PointItem(3140f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Cosmic Stars", 4),
          MissionDef("puzzle", "Build the Nebula Bridge", 1),
          MissionDef("portal", "Reach the Time Portal", 1),
        ),
    ),
    TimeWorld(
      id = "space_3",
      worldGroupId = "space",
      levelNumber = 3,
      levelTitle = "Cosmic Time Core",
      index = 14,
      name = "Space World",
      subtitle = "Grand finale! Collect the final Warp Engine and return home!",
      badge = "Era 5 • Finale",
      unlockCostCoins = 0,
      gravity = 1060f,
      width = 3400f,
      specialLabel = "Cosmic Stars",
      specialIcon = "🌟",
      palette = SpacePaletteDeep,
      groundSegments =
        listOf(
          GroundSegment(0f, 700f),
          GroundSegment(850f, 540f),
          GroundSegment(1540f, 540f),
          GroundSegment(2240f, 1160f),
        ),
      platforms =
        listOf(
          PlatformRect(290f, 280f, 125f, 20f),
          PlatformRect(505f, 220f, 135f, 20f),
          PlatformRect(735f, 295f, 120f, 20f),
          PlatformRect(1020f, 260f, 135f, 20f),
          PlatformRect(1235f, 200f, 135f, 20f),
          PlatformRect(1425f, 290f, 115f, 20f),
          PlatformRect(1690f, 250f, 140f, 20f),
          PlatformRect(1910f, 195f, 130f, 20f),
          PlatformRect(2100f, 290f, 120f, 20f),
          PlatformRect(2800f, 260f, 140f, 20f),
        ),
      puzzleDoor = PuzzleBarrier(2640f, 220f, 46f, 150f, "Master Home Gate"),
      puzzleConsole =
        PuzzleConfig(
          x = 2520f,
          y = 318f,
          title = "Repair the Master Time Machine!",
          type = PuzzleType.SEQUENCE4,
          instruction = "Start the Final Countdown 1 → 2 → 3 → 4 to power the Home Portal!",
          sequence = listOf("1️⃣", "2️⃣", "3️⃣", "4️⃣"),
        ),
      npcs =
        listOf(
          NpcDef("cosmic_chief", 335f, 370f, "alien", "🌟", "Grand Timekeeper", "This is it! Grab the Hyper Warp Engine — the final Time Machine Part — and launch home!"),
        ),
      hazards = listOf(HazardDef(930f, 356f, 50f, 14f), HazardDef(1830f, 356f, 52f, 14f), HazardDef(2960f, 356f, 54f, 14f)),
      enemies =
        listOf(
          EnemyDef(1140f, 336f, 1030f, 1350f, 95f, "blob"),
          EnemyDef(2830f, 336f, 2710f, 2940f, 100f, "blob"),
        ),
      coins =
        listOf(
          PointItem(335f, 245f), PointItem(550f, 185f), PointItem(785f, 260f), PointItem(1070f, 225f),
          PointItem(1285f, 165f), PointItem(1470f, 255f), PointItem(1740f, 215f), PointItem(1960f, 160f),
          PointItem(2850f, 225f), PointItem(3090f, 335f),
        ),
      specials = listOf(PointItem(565f, 180f), PointItem(1300f, 160f), PointItem(1975f, 155f), PointItem(2870f, 220f)),
      crystals = listOf(PointItem(790f, 255f), PointItem(1755f, 210f), PointItem(3120f, 325f)),
      timePart = TimeMachinePart("part_space_3", "Hyper Warp Engine", "🚀", 2870f, 180f, "Warp Engine"),
      checkpoints = listOf(PointItem(1060f, 370f), PointItem(2330f, 370f)),
      portal = PointItem(3240f, 370f),
      missions =
        listOf(
          MissionDef("special", "Collect 4 Cosmic Stars", 4),
          MissionDef("puzzle", "Repair the Master Time Machine", 1),
          MissionDef("portal", "Enter the Golden Home Portal", 1),
        ),
    ),
  )
