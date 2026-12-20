package heh.atarijhn.cbm.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import heh.atarijhn.cbm.domain.LyricsSettings
import heh.atarijhn.cbm.domain.SongRepository
import heh.atarijhn.cbm.presentation.components.BottomDestination
import heh.atarijhn.cbm.presentation.lyrics.LyricsRoute
import heh.atarijhn.cbm.presentation.lyrics.LyricsViewModel
import heh.atarijhn.cbm.presentation.songs.SongsRoute
import heh.atarijhn.cbm.presentation.songs.SongsViewModel
import heh.atarijhn.cbm.presentation.search.SearchRoute
import heh.atarijhn.cbm.presentation.search.SearchViewModel
import heh.atarijhn.cbm.presentation.settings.SettingsRoute
import heh.atarijhn.cbm.presentation.settings.SettingsViewModel


private const val SONGS = "songs"
private const val SEARCH = "search"
private const val FAVORITES = "favorites"
private const val SETTINGS = "settings"

private const val ARG_SONG_ID = "songId"
private const val LYRICS = "lyrics/{$ARG_SONG_ID}"

private fun lyricsRoute(songId: Long) = "lyrics/$songId"

private fun BottomDestination.route(): String = when (this) {
    BottomDestination.Songs -> SONGS
    BottomDestination.Search -> SEARCH
    BottomDestination.Favorites -> FAVORITES
    BottomDestination.Settings -> SETTINGS
}

@Composable
fun AppNavigation(
    repository: SongRepository,
    lyricsSettings: LyricsSettings,
) {
    val navController = rememberNavController()

    val navigateToTab: (BottomDestination) -> Unit = { destination ->
        navController.navigate(destination.route()) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = SONGS,
    ) {
        composable(SONGS) {
            SongsRoute(
                viewModel = viewModel(
                    factory = SongsViewModel.factory(repository)
                ),
                onSongClick = { songId ->
                    navController.navigate(lyricsRoute(songId))
                },
                onNavigate = navigateToTab,
            )
        }

        composable(SEARCH) {
            SearchRoute(
                viewModel = viewModel(factory = SearchViewModel.factory(repository)),
                onSongClick = { songId -> navController.navigate(lyricsRoute(songId)) },
                onNavigate = navigateToTab,
            )
        }

        composable(FAVORITES) {
            SongsRoute(
                viewModel = viewModel(
                    factory = SongsViewModel.factory(repository, favoritesOnly = true),
                ),
                title = "Favorites",
                selectedTab = BottomDestination.Favorites,
                emptyMessage = "No favorites yet.\nTap the heart on a song to add it.",
                onSongClick = { songId -> navController.navigate(lyricsRoute(songId)) },
                onNavigate = navigateToTab,
            )
        }

        composable(SETTINGS) {
            SettingsRoute(
                viewModel = viewModel(factory = SettingsViewModel.factory(
                    lyricsSettings,
                    repository
                    )
                ),
                onNavigate = navigateToTab,
            )
        }

        composable(
            route = LYRICS,
            arguments = listOf(
                navArgument(ARG_SONG_ID) {
                    type = NavType.LongType
                }
            ),
        ) { entry ->
            val songId = checkNotNull(entry.arguments).getLong(ARG_SONG_ID)

            LyricsRoute(
                viewModel = viewModel(
                    factory = LyricsViewModel.factory(
                        songId,
                        repository,
                        lyricsSettings,
                    )
                ),
                onBack = {
                    navController.popBackStack()
                },
            )
        }
    }
}
