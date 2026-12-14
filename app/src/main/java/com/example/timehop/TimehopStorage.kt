package com.example.timehop

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

class TimehopStorage(context: Context) {
  private val prefs = context.getSharedPreferences("timehop_native_save", Context.MODE_PRIVATE)

  private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  private fun migrateLevelId(rawId: String): String =
    when (rawId) {
      "dino" -> "dino_1"
      "egypt" -> "egypt_1"
      "medieval" -> "medieval_1"
      "future" -> "future_1"
      "space" -> "space_1"
      else -> rawId
    }

  fun load(): TimehopSaveData {
    val today = todayKey()
    val raw = prefs.getString("save_json", null) ?: return TimehopSaveData(dailyDate = today)
    return try {
      val obj = JSONObject(raw)
      val charsArr = obj.optJSONArray("unlockedCharacters") ?: JSONArray().put("leo")
      val unlockedChars = mutableSetOf<String>()
      for (i in 0 until charsArr.length()) unlockedChars.add(charsArr.getString(i))
      if (unlockedChars.isEmpty()) unlockedChars.add("leo")

      val worldsArr = obj.optJSONArray("unlockedWorlds") ?: JSONArray().put("dino_1")
      val unlockedWorlds = mutableSetOf<String>()
      for (i in 0 until worldsArr.length()) unlockedWorlds.add(migrateLevelId(worldsArr.getString(i)))
      unlockedWorlds.add("dino_1")

      val wpObj = obj.optJSONObject("worldProgress") ?: JSONObject()
      val worldProgress = mutableMapOf<String, WorldProgressData>()
      wpObj.keys().forEach { key ->
        val item = wpObj.getJSONObject(key)
        worldProgress[migrateLevelId(key)] =
          WorldProgressData(
            stars = item.optInt("stars", 0),
            crystals = item.optInt("crystals", 0),
            missionsDone = item.optInt("missionsDone", 0),
            completed = item.optBoolean("completed", false),
          )
      }

      val partsArr = obj.optJSONArray("collectedParts") ?: JSONArray()
      val collectedParts = mutableSetOf<String>()
      for (i in 0 until partsArr.length()) collectedParts.add(partsArr.getString(i))

      val achArr = obj.optJSONArray("claimedAchievements") ?: JSONArray()
      val claimedAch = mutableSetOf<String>()
      for (i in 0 until achArr.length()) claimedAch.add(achArr.getString(i))

      val savedDate = obj.optString("dailyDate", today)
      val sameDay = savedDate == today
      val claimedDailyArr = obj.optJSONArray("claimedDailies") ?: JSONArray()
      val claimedDailies = mutableSetOf<String>()
      if (sameDay) {
        for (i in 0 until claimedDailyArr.length()) claimedDailies.add(claimedDailyArr.getString(i))
      }

      val touchName = obj.optString("touchMode", TouchMode.AUTO.name)
      val touchMode = TouchMode.entries.firstOrNull { it.name == touchName } ?: TouchMode.AUTO

      TimehopSaveData(
        coins = obj.optInt("coins", 0),
        crystals = obj.optInt("crystals", 0),
        selectedCharacter = obj.optString("selectedCharacter", "leo"),
        unlockedCharacters = unlockedChars,
        unlockedWorlds = unlockedWorlds,
        worldProgress = worldProgress,
        collectedParts = collectedParts,
        totalJumps = obj.optInt("totalJumps", 0),
        coinsCollected = obj.optInt("coinsCollected", 0),
        crystalsCollected = obj.optInt("crystalsCollected", 0),
        puzzlesSolved = obj.optInt("puzzlesSolved", 0),
        worldsCompleted = obj.optInt("worldsCompleted", 0),
        npcsMet = obj.optInt("npcsMet", 0),
        claimedAchievements = claimedAch,
        dailyDate = today,
        dailyJumps = if (sameDay) obj.optInt("dailyJumps", 0) else 0,
        dailyCoins = if (sameDay) obj.optInt("dailyCoins", 0) else 0,
        dailyWorlds = if (sameDay) obj.optInt("dailyWorlds", 0) else 0,
        claimedDailies = claimedDailies,
        sfxEnabled = obj.optBoolean("sfxEnabled", true),
        musicEnabled = obj.optBoolean("musicEnabled", true),
        touchMode = touchMode,
        unlockAllWorlds = obj.optBoolean("unlockAllWorlds", false),
      )
    } catch (_: Exception) {
      TimehopSaveData(dailyDate = today)
    }
  }

  fun save(data: TimehopSaveData) {
    val obj = JSONObject()
    obj.put("coins", data.coins)
    obj.put("crystals", data.crystals)
    obj.put("selectedCharacter", data.selectedCharacter)
    obj.put("unlockedCharacters", JSONArray(data.unlockedCharacters.toList()))
    obj.put("unlockedWorlds", JSONArray(data.unlockedWorlds.toList()))

    val wpObj = JSONObject()
    data.worldProgress.forEach { (k, v) ->
      val item = JSONObject()
      item.put("stars", v.stars)
      item.put("crystals", v.crystals)
      item.put("missionsDone", v.missionsDone)
      item.put("completed", v.completed)
      wpObj.put(k, item)
    }
    obj.put("worldProgress", wpObj)
    obj.put("collectedParts", JSONArray(data.collectedParts.toList()))

    obj.put("totalJumps", data.totalJumps)
    obj.put("coinsCollected", data.coinsCollected)
    obj.put("crystalsCollected", data.crystalsCollected)
    obj.put("puzzlesSolved", data.puzzlesSolved)
    obj.put("worldsCompleted", data.worldsCompleted)
    obj.put("npcsMet", data.npcsMet)
    obj.put("claimedAchievements", JSONArray(data.claimedAchievements.toList()))
    obj.put("dailyDate", data.dailyDate.ifEmpty { todayKey() })
    obj.put("dailyJumps", data.dailyJumps)
    obj.put("dailyCoins", data.dailyCoins)
    obj.put("dailyWorlds", data.dailyWorlds)
    obj.put("claimedDailies", JSONArray(data.claimedDailies.toList()))
    obj.put("sfxEnabled", data.sfxEnabled)
    obj.put("musicEnabled", data.musicEnabled)
    obj.put("touchMode", data.touchMode.name)
    obj.put("unlockAllWorlds", data.unlockAllWorlds)

    prefs.edit().putString("save_json", obj.toString()).apply()
  }

  fun reset(): TimehopSaveData {
    val fresh = TimehopSaveData(dailyDate = todayKey())
    save(fresh)
    return fresh
  }
}
