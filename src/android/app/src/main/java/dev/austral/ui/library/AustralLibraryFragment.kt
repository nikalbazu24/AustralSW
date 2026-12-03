// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.preference.PreferenceManager
import dev.austral.ui.theme.AustralTheme
import org.yuzu.yuzu_emu.HomeNavigationDirections
import org.yuzu.yuzu_emu.NativeLibrary
import org.yuzu.yuzu_emu.R
import org.yuzu.yuzu_emu.YuzuApplication
import org.yuzu.yuzu_emu.model.GamesViewModel
import org.yuzu.yuzu_emu.model.HomeViewModel
import org.yuzu.yuzu_emu.ui.main.MainActivity

/** Pantalla de inicio de Austral: reemplaza la lista de juegos de Eden. */
class AustralLibraryFragment : Fragment() {
    private val gamesViewModel: GamesViewModel by activityViewModels()
    private val homeViewModel: HomeViewModel by activityViewModels()
    private val libraryViewModel: AustralLibraryViewModel by activityViewModels()
    private val refresh = mutableIntStateOf(0)

    private val pickFolder = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) (requireActivity() as MainActivity).processGamesDir(uri, true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val prefs = PreferenceManager.getDefaultSharedPreferences(YuzuApplication.appContext)
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AustralTheme {
                    val games by gamesViewModel.games.collectAsState()
                    val reloading by gamesViewModel.isReloading.collectAsState()
                    LibraryScreen(
                        games = games.distinctBy { it.path },
                        isReloading = reloading,
                        refreshKey = refresh.intValue,
                        initialFocusKey = libraryViewModel.focusKey,
                        onFocusKey = { libraryViewModel.focusKey = it },
                        playSeconds = { g -> runCatching { NativeLibrary.playTimeManagerGetPlayTime(g.programId) }.getOrDefault(0L) },
                        lastPlayed = { g -> prefs.getLong(g.keyLastPlayedTime, 0L) },
                        onPlay = { g -> GameLauncher.launch(requireActivity() as AppCompatActivity, findNavController(), g) },
                        onDetails = { g -> findNavController().navigate(HomeNavigationDirections.actionGlobalPerGamePropertiesFragment(g)) },
                        onSettings = { findNavController().navigate(R.id.homeSettingsFragment) },
                        onAddFolder = { pickFolder.launch(null) }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Al volver de un juego o de otra pantalla se actualizan horas jugadas y "Última vez".
        refresh.intValue++
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        homeViewModel.setStatusBarShadeVisibility(false)
    }
}

/** Recuerda el juego seleccionado mientras la app está abierta (al volver de la ficha, ajustes o un juego). */
class AustralLibraryViewModel : androidx.lifecycle.ViewModel() {
    var focusKey: String? = null
}
