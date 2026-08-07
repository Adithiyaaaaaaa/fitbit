package com.freefit.app.presentation.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class BaseViewModel<S, E> : ViewModel() {
    
    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<S> = _state.asStateFlow()

    abstract fun initialState(): S
    
    abstract fun onEvent(event: E)

    protected fun updateState(reducer: S.() -> S) {
        _state.value = _state.value.reducer()
    }
}
