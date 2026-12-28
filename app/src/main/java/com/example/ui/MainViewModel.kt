package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.crypto.ChallengeParser
import com.example.crypto.HmacGenerator
import com.example.crypto.ValidationError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Arrays

class MainViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private var nextFeedbackToken = 1L

  fun onSecretChange(newValue: String) {
    _uiState.update { current ->
      if (current.secret == newValue) {
        current
      } else {
        // Clear any stale signature immediately whenever the secret changes
        current.copy(
          secret = newValue,
          signature = null,
          generationError = null,
        )
      }
    }
  }

  fun onToggleSecretVisibility() {
    _uiState.update { it.copy(isSecretVisible = !it.isSecretVisible) }
  }

  fun onChallengeInputChange(newValue: String) {
    val parsed = ChallengeParser.parse(newValue)
    _uiState.update { current ->
      current.copy(
        rawChallengeInput = newValue,
        parseResult = parsed,
        signature = null,
        generationError = null,
      )
    }
  }

  fun onPasteAndParse(clipboardText: String?) {
    if (clipboardText.isNullOrBlank()) {
      emitFeedback(FeedbackEvent.CLIPBOARD_EMPTY)
      return
    }
    val parsed = ChallengeParser.parse(clipboardText)
    _uiState.update { current ->
      current.copy(
        rawChallengeInput = clipboardText,
        parseResult = parsed,
        signature = null,
        generationError = null,
        feedbackEvent = if (parsed.isReady) FeedbackEvent.PARSED_SUCCESS else null,
        feedbackToken = if (parsed.isReady) nextFeedbackToken++ else current.feedbackToken,
      )
    }
  }

  fun onGenerateSignature() {
    val current = _uiState.value
    if (!current.canGenerate) {
      val error = when {
        !current.isSecretValid -> ValidationError.SECRET_EMPTY
        else -> current.parseResult.generalError ?: ValidationError.INVALID_LINE_FORMAT
      }
      _uiState.update { it.copy(generationError = error, signature = null) }
      return
    }

    val secretChars = current.secret.toCharArray()
    try {
      val computed = HmacGenerator.generateFromChars(
        secretChars = secretChars,
        challengeHex = current.parseResult.challengeHex,
        nonceHex = current.parseResult.nonceHex,
      )
      _uiState.update {
        it.copy(
          signature = computed,
          generationError = null,
        )
      }
    } catch (_: Exception) {
      _uiState.update {
        it.copy(
          signature = null,
          generationError = ValidationError.GENERATION_FAILED,
          feedbackEvent = FeedbackEvent.GENERATION_ERROR,
          feedbackToken = nextFeedbackToken++,
        )
      }
    } finally {
      Arrays.fill(secretChars, '\u0000')
    }
  }

  fun onSignatureCopied() {
    emitFeedback(FeedbackEvent.SIGNATURE_COPIED)
  }

  fun onClearAll() {
    _uiState.update { current ->
      val hadContent =
        current.secret.isNotEmpty() ||
          current.rawChallengeInput.isNotEmpty() ||
          current.signature != null
      MainUiState(
        feedbackEvent = if (hadContent) FeedbackEvent.CLEARED else null,
        feedbackToken = if (hadContent) nextFeedbackToken++ else current.feedbackToken,
      )
    }
  }

  /**
   * Clears in-memory secret and computed signature when the Activity stops
   * (leaving the screen or closing the app), keeping non-configuration lifecycle safe.
   */
  fun onAppStopped() {
    _uiState.update { current ->
      if (current.secret.isEmpty() && current.signature == null) {
        current
      } else {
        current.copy(
          secret = "",
          isSecretVisible = false,
          signature = null,
          generationError = null,
        )
      }
    }
  }

  fun onShowSecurityDialog(show: Boolean) {
    _uiState.update { it.copy(showSecurityDialog = show) }
  }

  fun onFeedbackConsumed() {
    _uiState.update { it.copy(feedbackEvent = null) }
  }

  private fun emitFeedback(event: FeedbackEvent) {
    _uiState.update {
      it.copy(
        feedbackEvent = event,
        feedbackToken = nextFeedbackToken++,
      )
    }
  }

  override fun onCleared() {
    super.onCleared()
    _uiState.value = MainUiState()
  }
}
