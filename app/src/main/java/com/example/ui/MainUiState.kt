package com.example.ui

import com.example.crypto.ChallengeParseResult
import com.example.crypto.ValidationError

enum class FeedbackEvent {
  CLIPBOARD_EMPTY,
  PARSED_SUCCESS,
  SIGNATURE_COPIED,
  CLEARED,
  GENERATION_ERROR,
}

data class MainUiState(
  val secret: String = "",
  val isSecretVisible: Boolean = false,
  val rawChallengeInput: String = "",
  val parseResult: ChallengeParseResult = ChallengeParseResult(),
  val signature: String? = null,
  val generationError: ValidationError? = null,
  val showSecurityDialog: Boolean = false,
  val feedbackEvent: FeedbackEvent? = null,
  val feedbackToken: Long = 0L,
) {
  val isSecretValid: Boolean
    get() = secret.isNotEmpty()

  val canGenerate: Boolean
    get() = isSecretValid && parseResult.isReady

  override fun toString(): String =
    "MainUiState(secretLen=${secret.length}, isSecretVisible=$isSecretVisible, " +
      "parseReady=${parseResult.isReady}, hasSignature=${signature != null}, " +
      "error=$generationError)"
}
