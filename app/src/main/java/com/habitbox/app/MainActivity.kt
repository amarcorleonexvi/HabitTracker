package com.habitbox.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.habitbox.app.ui.HabitViewModel
import com.habitbox.app.ui.screens.HabitDetailScreen
import com.habitbox.app.ui.screens.HabitHomeScreen
import com.habitbox.app.ui.theme.HabitBoxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as HabitBoxApplication
        setContent {
            HabitBoxTheme {
                val navController = rememberNavController()
                val viewModel: HabitViewModel = viewModel(
                    factory = HabitViewModel.Factory(app.repository)
                )

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HabitHomeScreen(
                            viewModel = viewModel,
                            onOpenDetail = { habitId ->
                                navController.navigate("detail/$habitId")
                            }
                        )
                    }
                    composable(
                        route = "detail/{habitId}",
                        arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val habitId = backStackEntry.arguments?.getLong("habitId") ?: return@composable
                        HabitDetailScreen(
                            habitId = habitId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
