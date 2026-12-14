package com.example

import com.example.timehop.TimehopCatalog
import com.example.timehop.TimehopWorlds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun timehopWorlds_haveFifteenLevelsAndUniqueParts() {
    assertEquals(5, TimehopWorlds.eraGroups.size)
    assertEquals(15, TimehopWorlds.worlds.size)
    assertEquals("dino_1", TimehopWorlds.worlds.first().id)

    val uniquePartIds = TimehopWorlds.worlds.map { it.timePart.id }.toSet()
    assertEquals(15, uniquePartIds.size)

    TimehopWorlds.eraGroups.forEach { era ->
      assertEquals(3, TimehopWorlds.levelsForEra(era.id).size)
    }

    TimehopWorlds.worlds.forEach { world ->
      assertEquals(3, world.missions.size)
      assertTrue(world.specials.isNotEmpty())
      assertEquals(3, world.crystals.size)
      assertTrue(world.puzzleConsole.sequence.isNotEmpty())
      assertTrue(world.portal.x > 0f)
    }
  }

  @Test
  fun timehopCatalog_hasHeroesAndAchievements() {
    assertEquals(4, TimehopCatalog.characters.size)
    assertEquals(7, TimehopCatalog.achievements.size)
    assertEquals(0, TimehopCatalog.characters.first().costCoins)
  }
}
