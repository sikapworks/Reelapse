package com.reelapse.app.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object ReelapseState {
    private val _shortsCount = MutableStateFlow(0);

    val shortsCount: StateFlow<Int> = _shortsCount.asStateFlow()

    fun incrementCount() {
        _shortsCount.update {it + 1}
    }

}