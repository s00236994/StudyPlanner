package com.example.studyplanner.ui.test

import com.example.studyplanner.ui.focus.FocusViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusViewModelTest {

    private val viewModel = FocusViewModel()

    @Test
    fun focusViewModel_Initialization_TimerAt25MinutesAndNotRunning() {
        val uiState = viewModel.uiState.value

        assertEquals(1500, uiState.secondsLeft)
        assertFalse(uiState.isRunning)
        assertEquals(0, uiState.distractions)
    }

    @Test
    fun focusViewModel_StartTimer_IsRunning() {
        viewModel.startTimer()

        assertTrue(viewModel.uiState.value.isRunning)
    }

    @Test
    fun focusViewModel_PauseTimer_StopsRunning() {
        viewModel.startTimer()
        viewModel.pauseTimer()

        assertFalse(viewModel.uiState.value.isRunning)
    }

    @Test
    fun focusViewModel_TickWhileRunning_OneSecondRemoved() {
        viewModel.startTimer()
        viewModel.tick()

        assertEquals(1499, viewModel.uiState.value.secondsLeft)
    }

    @Test
    fun focusViewModel_TickWhilePaused_TimeUnchanged() {
        viewModel.tick()

        assertEquals(1500, viewModel.uiState.value.secondsLeft)
    }

    @Test
    fun focusViewModel_TimerRunsOut_StopsAtZero() {
        viewModel.startTimer()
        repeat(1500) {
            viewModel.tick()
        }
        val uiState = viewModel.uiState.value

        assertEquals(0, uiState.secondsLeft)
        assertFalse(uiState.isRunning)
    }

    @Test
    fun focusViewModel_StartAtZero_DoesNotRun() {
        viewModel.startTimer()
        repeat(1500) {
            viewModel.tick()
        }
        viewModel.startTimer()

        assertFalse(viewModel.uiState.value.isRunning)
    }
}