package com.example.footballdigest.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.footballdigest.ui.favorites.FavoritesScreen
import com.example.footballdigest.ui.leagues.LeaguesScreen
import com.example.footballdigest.ui.matchdetail.MatchDetailScreen
import com.example.footballdigest.ui.matches.MatchesScreen

object Routes {
    const val LEAGUES = "leagues"
    const val MATCHES = "matches/{leagueCode}"
    const val FAVORITES = "favorites"
    const val MATCH_DETAIL = "match/{matchId}"
    fun matches(leagueCode: String) = "matches/$leagueCode"
    fun matchDetail(matchId: Int) = "match/$matchId"
}

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.LEAGUES,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { 1000 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -1000 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -1000 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { 1000 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(Routes.LEAGUES) {
            LeaguesScreen(
                onLeagueClicked = { league ->
                    navController.navigate(Routes.matches(league.code))
                },
                onFavoritesClicked = {
                    navController.navigate(Routes.FAVORITES)
                }
            )
        }

        composable(
            route = Routes.MATCHES,
            arguments = listOf(navArgument("leagueCode") { type = NavType.StringType })
        ) {
            MatchesScreen(
                onBack = { navController.navigateUp() },
                onFavoritesClicked = { navController.navigate(Routes.FAVORITES) },
                onMatchClick = { matchId ->
                    navController.navigate(Routes.matchDetail(matchId))
                }
            )
        }

        composable(
            route = Routes.MATCH_DETAIL,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) {
            MatchDetailScreen(onBack = { navController.navigateUp() })
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(onBack = { navController.navigateUp() })
        }
    }
}