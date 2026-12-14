package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.timehop.TimehopAboutScreen
import com.example.timehop.TimehopAudio
import com.example.timehop.TimehopCatalog
import com.example.timehop.TimehopCharactersScreen
import com.example.timehop.TimehopGameplayScreen
import com.example.timehop.TimehopLoadingScreen
import com.example.timehop.TimehopMenuScreen
import com.example.timehop.TimehopRewardsScreen
import com.example.timehop.TimehopScreen
import com.example.timehop.TimehopSettingsScreen
import com.example.timehop.TimehopStorage
import com.example.timehop.TimehopTimeTravelScreen
import com.example.timehop.TimehopViewModel
import com.example.timehop.TimehopViewModelFactory
import com.example.timehop.TimehopWorldsScreen
import com.example.ui.theme.SpotItTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val storage = TimehopStorage(applicationContext)
    val audio = TimehopAudio()

    setContent {
      SpotItTheme {
        val viewModel: TimehopViewModel =
          viewModel(factory = TimehopViewModelFactory(storage, audio))
        val screen by viewModel.screen.collectAsStateWithLifecycle()
        val saveData by viewModel.saveData.collectAsStateWithLifecycle()
        val activeHero =
          TimehopCatalog.characters.firstOrNull { it.id == saveData.selectedCharacter }
            ?: TimehopCatalog.characters.first()

        when (val currentScreen = screen) {
          TimehopScreen.Loading -> TimehopLoadingScreen()
          TimehopScreen.Menu -> TimehopMenuScreen(viewModel)
          TimehopScreen.Worlds -> TimehopWorldsScreen(viewModel)
          TimehopScreen.Characters -> TimehopCharactersScreen(viewModel)
          is TimehopScreen.TimeTravel ->
            TimehopTimeTravelScreen(
              targetWorld = currentScreen.targetWorld,
              fromWorldName = currentScreen.fromWorldName,
              hero = activeHero,
              collectedParts = saveData.collectedParts,
              onFinishWarp = { viewModel.beginGameplayNow(currentScreen.targetWorld) },
            )
          TimehopScreen.Gameplay -> TimehopGameplayScreen(viewModel)
          TimehopScreen.Rewards -> TimehopRewardsScreen(viewModel)
          TimehopScreen.Settings -> TimehopSettingsScreen(viewModel)
          TimehopScreen.About -> TimehopAboutScreen(viewModel)
        }
      }
    }
  }
}
