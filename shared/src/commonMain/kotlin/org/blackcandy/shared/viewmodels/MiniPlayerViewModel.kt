package org.blackcandy.shared.viewmodels

import com.rickclephas.kmp.observableviewmodel.ViewModel
import org.blackcandy.shared.media.MusicServiceController

class MiniPlayerViewModel(
    private val musicServiceController: MusicServiceController,
) : ViewModel() {
    val musicState = musicServiceController.musicState

    fun play() {
        musicServiceController.play()
    }

    fun pause() {
        musicServiceController.pause()
    }

    fun next() {
        musicServiceController.next()
    }

    fun previous() {
        musicServiceController.previous()
    }
}
