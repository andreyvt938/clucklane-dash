package com.digbasi9.mezloz.presentation.app

import androidx.lifecycle.ViewModel
import com.digbasi9.mezloz.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) {
            backStack.addLast(current)
        }
        _screen.value = target
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openGame() {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.Game
    }

    fun showResult(result: Screen.GameOver) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = result
    }

    fun back(): Boolean {
        if (backStack.isEmpty()) {
            return false
        }
        _screen.value = backStack.removeLast()
        return true
    }
}
