package org.blackcandy.shared.viewmodels

import com.rickclephas.kmp.nativecoroutines.NativeCoroutinesState
import com.rickclephas.kmp.observableviewmodel.MutableStateFlow
import com.rickclephas.kmp.observableviewmodel.ViewModel
import com.rickclephas.kmp.observableviewmodel.launch
import com.rickclephas.kmp.observableviewmodel.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import org.blackcandy.shared.data.AlbumRepository
import org.blackcandy.shared.models.Album
import org.blackcandy.shared.models.AlertMessage
import org.blackcandy.shared.utils.TaskResult

data class HomeUiState(
    val recentlyPlayedAlbums: List<Album> = emptyList(),
    val recentlyAddedAlbums: List<Album> = emptyList(),
    val alertMessage: AlertMessage? = null,
)

class HomeViewModel(
    private val albumRepository: AlbumRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(viewModelScope, HomeUiState())

    @NativeCoroutinesState
    val uiState: StateFlow<HomeUiState> =
        _uiState
            .onStart { load() }
            .stateIn(viewModelScope, SharingStarted.Lazily, HomeUiState())

    private fun load() {
        viewModelScope.launch {
            when (val result = albumRepository.getRecentlyPlayedAlbums()) {
                is TaskResult.Success -> {
                    _uiState.update { it.copy(recentlyPlayedAlbums = result.data) }
                }

                is TaskResult.Failure -> {
                    showLoadFailure(result.message)
                }
            }

            when (val result = albumRepository.getRecentlyAddedAlbums()) {
                is TaskResult.Success -> {
                    _uiState.update { it.copy(recentlyAddedAlbums = result.data) }
                }

                is TaskResult.Failure -> {
                    showLoadFailure(result.message)
                }
            }
        }
    }

    fun alertMessageShown() {
        _uiState.update { it.copy(alertMessage = null) }
    }

    fun alertActionPerformed(action: AlertMessage.Action) {
        when (action) {
            AlertMessage.Action.RETRY -> load()
        }
    }

    private fun showLoadFailure(message: String?) {
        _uiState.update { it.copy(alertMessage = AlertMessage.String(message, AlertMessage.Action.RETRY)) }
    }
}
