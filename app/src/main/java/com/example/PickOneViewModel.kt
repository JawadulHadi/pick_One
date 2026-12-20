package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class DecisionOption(
    val id: Long,
    val label: String,
)

enum class InputError {
    BLANK,
    DUPLICATE,
}

data class PickOneUiState(
    val options: List<DecisionOption> = emptyList(),
    val inputText: String = "",
    val inputError: InputError? = null,
    val activePresetId: String? = null,
    val highlightedOptionId: Long? = null,
    val winnerOptionId: Long? = null,
    val isShuffling: Boolean = false,
    val pickCount: Int = 0,
    val isSoundEnabled: Boolean = true,
) {
    val canPick: Boolean
        get() = options.size >= 2 && !isShuffling

    val displayedPick: DecisionOption?
        get() {
            val targetId = if (isShuffling) highlightedOptionId else winnerOptionId
            return options.firstOrNull { it.id == targetId }
        }
}

class PickOneViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PickOneUiState())
    val uiState: StateFlow<PickOneUiState> = _uiState.asStateFlow()

    private var nextId = 1L
    private var pickJob: Job? = null

    fun onInputChanged(value: String) {
        _uiState.update { state ->
            state.copy(inputText = value, inputError = null)
        }
    }

    fun addOption() {
        val currentState = _uiState.value
        val trimmed = currentState.inputText.trim()

        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(inputError = InputError.BLANK) }
            return
        }

        val exists = currentState.options.any { it.label.equals(trimmed, ignoreCase = true) }
        if (exists) {
            _uiState.update { it.copy(inputError = InputError.DUPLICATE) }
            return
        }

        val newOption = DecisionOption(id = nextId++, label = trimmed)
        _uiState.update { state ->
            state.copy(
                options = state.options + newOption,
                inputText = "",
                inputError = null,
                activePresetId = null,
            )
        }
    }

    /**
     * Loads a quick preset list into the options.
     * Returns the previous options snapshot so the caller can offer an Undo snackbar when replacing items.
     */
    fun loadPreset(preset: OptionPreset): List<DecisionOption> {
        pickJob?.cancel()
        val previous = _uiState.value.options
        val newOptions = preset.items.map { label ->
            DecisionOption(id = nextId++, label = label)
        }

        _uiState.update { state ->
            state.copy(
                options = newOptions,
                inputText = "",
                inputError = null,
                activePresetId = preset.id,
                isShuffling = false,
                highlightedOptionId = null,
                winnerOptionId = null,
            )
        }
        return previous
    }

    fun restoreOptions(previousOptions: List<DecisionOption>) {
        pickJob?.cancel()
        _uiState.update { state ->
            state.copy(
                options = previousOptions,
                activePresetId = null,
                isShuffling = false,
                highlightedOptionId = null,
                winnerOptionId = null,
            )
        }
    }

    fun removeOption(optionId: Long) {
        pickJob?.cancel()
        _uiState.update { state ->
            val updatedOptions = state.options.filterNot { it.id == optionId }
            val clearWinner = state.winnerOptionId == optionId || updatedOptions.size < 2
            state.copy(
                options = updatedOptions,
                activePresetId = null,
                isShuffling = false,
                highlightedOptionId = null,
                winnerOptionId = if (clearWinner) null else state.winnerOptionId,
            )
        }
    }

    fun toggleSound() {
        _uiState.update { state ->
            state.copy(isSoundEnabled = !state.isSoundEnabled)
        }
    }

    fun clearAll() {
        pickJob?.cancel()
        _uiState.update { state ->
            PickOneUiState(isSoundEnabled = state.isSoundEnabled)
        }
    }

    fun pickOne() {
        val currentOptions = _uiState.value.options
        if (currentOptions.size < 2 || _uiState.value.isShuffling) return

        pickJob?.cancel()
        pickJob = viewModelScope.launch {
            val winner = currentOptions[Random.nextInt(currentOptions.size)]
            // 8 quick steps summing to 500ms with a gentle ease-out slowdown
            val stepDelaysMs = longArrayOf(45L, 45L, 50L, 55L, 65L, 75L, 80L, 85L)
            var lastHighlightedId: Long? = null

            _uiState.update { state ->
                state.copy(
                    isShuffling = true,
                    winnerOptionId = null,
                    highlightedOptionId = currentOptions.first().id,
                )
            }

            for (delayMs in stepDelaysMs) {
                val candidates = currentOptions.filterNot { it.id == lastHighlightedId }
                val nextHighlight = candidates[Random.nextInt(candidates.size)]
                lastHighlightedId = nextHighlight.id

                _uiState.update { state ->
                    state.copy(highlightedOptionId = nextHighlight.id)
                }
                delay(delayMs)
            }

            _uiState.update { state ->
                state.copy(
                    isShuffling = false,
                    highlightedOptionId = null,
                    winnerOptionId = winner.id,
                    pickCount = state.pickCount + 1,
                )
            }
        }
    }
}
