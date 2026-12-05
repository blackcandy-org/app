package org.blackcandy.shared.viewmodels

import com.rickclephas.kmp.nativecoroutines.NativeCoroutinesState
import com.rickclephas.kmp.observableviewmodel.MutableStateFlow
import com.rickclephas.kmp.observableviewmodel.ViewModel
import com.rickclephas.kmp.observableviewmodel.launch
import com.rickclephas.kmp.observableviewmodel.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import org.blackcandy.shared.data.ServerAddressRepository
import org.blackcandy.shared.data.SystemInfoRepository
import org.blackcandy.shared.data.UserRepository
import org.blackcandy.shared.models.AlertMessage
import org.blackcandy.shared.models.User
import org.blackcandy.shared.utils.TaskResult

data class LoginUiState(
    val serverAddress: String? = null,
    val alertMessage: AlertMessage? = null,
    val email: String = "",
    val password: String = "",
    val currentUser: User? = null,
)

class LoginViewModel(
    private val systemInfoRepository: SystemInfoRepository,
    private val serverAddressRepository: ServerAddressRepository,
    private val userRepository: UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(viewModelScope, LoginUiState())

    @NativeCoroutinesState
    val uiState: StateFlow<LoginUiState> =
        combine(
            _uiState,
            serverAddressRepository.getServerAddressFlow(),
            userRepository.getCurrentUserFlow(),
        ) { state, serverAddress, currentUser ->
            state.copy(
                serverAddress = state.serverAddress ?: serverAddress,
                currentUser = currentUser,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoginUiState())

    fun updateServerAddress(serverAddress: String) {
        _uiState.update { it.copy(serverAddress = serverAddress) }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun checkSystemInfo(onSuccess: () -> Unit) {
        var serverAddress = uiState.value.serverAddress ?: return

        if (!Regex("^https?://.*").matches(serverAddress)) {
            serverAddress = "http://$serverAddress"
        }

        if (!isValidUrl(serverAddress)) {
            _uiState.update { it.copy(alertMessage = AlertMessage.LocalizedString(AlertMessage.DefinedMessages.INVALID_SERVER_ADDRESS)) }
            return
        }

        viewModelScope.launch {
            serverAddressRepository.updateServerAddress(serverAddress)

            when (val result = systemInfoRepository.getSystemInfo()) {
                is TaskResult.Success -> {
                    if (!result.data.isServerSupported) {
                        _uiState.update {
                            it.copy(
                                alertMessage = AlertMessage.LocalizedString(AlertMessage.DefinedMessages.UNSUPPORTED_SERVER),
                            )
                        }
                    } else if (!result.data.isAppSupported) {
                        _uiState.update {
                            it.copy(
                                alertMessage = AlertMessage.LocalizedString(AlertMessage.DefinedMessages.UNSUPPORTED_APP),
                            )
                        }
                    } else {
                        val responseServerAddress = result.data.serverAddress

                        if (responseServerAddress != null && responseServerAddress != serverAddress) {
                            serverAddressRepository.updateServerAddress(responseServerAddress)
                        }

                        onSuccess()
                    }
                }

                is TaskResult.Failure -> {
                    _uiState.update { it.copy(alertMessage = AlertMessage.String(result.message)) }
                }
            }
        }
    }

    fun login(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = userRepository.login(uiState.value.email, uiState.value.password)) {
                is TaskResult.Success -> {
                    onSuccess()
                }

                is TaskResult.Failure -> {
                    _uiState.update { it.copy(alertMessage = AlertMessage.String(result.message)) }
                }
            }
        }
    }

    fun alertMessageShown() {
        _uiState.update { it.copy(alertMessage = null) }
    }

    private fun isValidUrl(url: String): Boolean {
        val urlRegex = Regex("https?://(www\\.)?[-a-zA-Z0-9@:%._+~#=]{1,256}\\.[a-zA-Z0-9()]{1,6}\\b([-a-zA-Z0-9()@:%_+.~#?&/=]*)")
        return urlRegex.matches(url)
    }
}
