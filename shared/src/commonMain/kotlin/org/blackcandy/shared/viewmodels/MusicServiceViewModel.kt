package org.blackcandy.shared.viewmodels

import com.rickclephas.kmp.observableviewmodel.ViewModel
import com.rickclephas.kmp.observableviewmodel.launch
import org.blackcandy.shared.data.CurrentPlaylistRepository
import org.blackcandy.shared.media.MusicServiceController
import org.blackcandy.shared.utils.TaskResult

class MusicServiceViewModel(
    private val currentPlaylistRepository: CurrentPlaylistRepository,
    private val musicServiceController: MusicServiceController,
) : ViewModel() {
    fun setupMusicServiceController() {
        musicServiceController.initMediaController {
            getCurrentPlaylist()
        }
    }

    fun getCurrentPlaylist() {
        viewModelScope.launch {
            when (val result = currentPlaylistRepository.getSongs()) {
                is TaskResult.Success -> musicServiceController.updateSongs(result.data)
                is TaskResult.Failure -> Unit
            }
        }
    }
}
