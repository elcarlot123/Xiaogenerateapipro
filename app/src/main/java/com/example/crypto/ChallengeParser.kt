package com.example.crypto

import java.util.Locale

data class ChallengeParseResult(
  val challengeHex: String = "",
  val nonceHex: String = "",
  val challengeValidation: FieldValidation = FieldValidation.Waiting,
  val nonceValidation: FieldValidation = FieldValidation.Waiting,
  val generalError: ValidationError? = null,
) {
  val isReady: Boolean
    get() =
      generalError == null &&
        challengeValidation is FieldValidation.Valid &&
        nonceValidation is FieldValidation.Valid

  override fun toString(): String =
    "ChallengeParseResult(challengeLen=${challengeHex.length}, nonceLen=${nonceHex.length}, isReady=$isReady, error=$generalError)"
}

object ChallengeParser {
  private const val KEY_CHALLENGE = "challenge_hex"
  private const val KEY_NONCE = "nonce"

  /**
   * Strictly parses two `key=value` lines (`challenge_hex` and `nonce`).
   * - Case-insensitive key matching.
   * - Trims leading/trailing whitespace on lines, keys, and values.
   * - Accepts either line order.
   * - Rejects unknown keys, duplicate keys, malformed lines, missing values, and non-hex chars.
   * - Normalizes hex values to lowercase.
   */
  fun parse(rawInput: String): ChallengeParseResult {
    if (rawInput.isBlank()) {
      return ChallengeParseResult()
    }

    val lines = rawInput.split(Regex("\\r\\n|\\n|\\r"))
      .map { it.trim() }
      .filter { it.isNotEmpty() }

    if (lines.isEmpty()) {
      return ChallengeParseResult()
    }

    var challengeRaw: String? = null
    var nonceRaw: String? = null
    var generalError: ValidationError? = null

    for (line in lines) {
      val separatorIndex = line.indexOf('=')
      if (separatorIndex <= 0) {
        if (generalError == null) {
          generalError = ValidationError.INVALID_LINE_FORMAT
        }
        continue
      }

      val key = line.substring(0, separatorIndex).trim().lowercase(Locale.ROOT)
      val value = line.substring(separatorIndex + 1).trim()

      when (key) {
        KEY_CHALLENGE -> {
          if (challengeRaw != null) {
            if (generalError == null) {
              generalError = ValidationError.DUPLICATE_KEY
            }
          } else {
            challengeRaw = value.lowercase(Locale.ROOT)
          }
        }

        KEY_NONCE -> {
          if (nonceRaw != null) {
            if (generalError == null) {
              generalError = ValidationError.DUPLICATE_KEY
            }
          } else {
            nonceRaw = value.lowercase(Locale.ROOT)
          }
        }

        else -> {
          if (generalError == null) {
            generalError = ValidationError.UNKNOWN_KEY
          }
        }
      }
    }

    val challengeValidation = when {
      challengeRaw == null -> FieldValidation.Invalid(ValidationError.MISSING_CHALLENGE)
      else -> InputValidator.validateChallengeHex(challengeRaw)
    }

    val nonceValidation = when {
      nonceRaw == null -> FieldValidation.Invalid(ValidationError.MISSING_NONCE)
      else -> InputValidator.validateNonceHex(nonceRaw)
    }

    if (generalError != null) {
      return ChallengeParseResult(
        challengeHex = challengeRaw.orEmpty(),
        nonceHex = nonceRaw.orEmpty(),
        challengeValidation = challengeValidation,
        nonceValidation = nonceValidation,
        generalError = generalError,
      )
    }

    return ChallengeParseResult(
      challengeHex = challengeRaw.orEmpty(),
      nonceHex = nonceRaw.orEmpty(),
      challengeValidation = challengeValidation,
      nonceValidation = nonceValidation,
      generalError = null,
    )
  }
}
