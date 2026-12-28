package com.example.crypto

enum class ValidationError {
  EMPTY_INPUT,
  INVALID_LINE_FORMAT,
  UNKNOWN_KEY,
  DUPLICATE_KEY,
  MISSING_CHALLENGE,
  MISSING_NONCE,
  CHALLENGE_NON_HEX,
  CHALLENGE_INVALID_LENGTH,
  NONCE_NON_HEX,
  NONCE_INVALID_LENGTH,
  SECRET_EMPTY,
  GENERATION_FAILED,
}

sealed interface FieldValidation {
  data object Waiting : FieldValidation
  data object Valid : FieldValidation
  data class Invalid(val error: ValidationError) : FieldValidation
}

object InputValidator {
  const val CHALLENGE_HEX_LENGTH = 128
  const val NONCE_HEX_LENGTH = 24
  const val SIGNATURE_HEX_LENGTH = 64

  fun isHexOnly(value: String): Boolean {
    if (value.isEmpty()) return false
    for (ch in value) {
      val isDigit = ch in '0'..'9'
      val isLowerHex = ch in 'a'..'f'
      val isUpperHex = ch in 'A'..'F'
      if (!isDigit && !isLowerHex && !isUpperHex) {
        return false
      }
    }
    return true
  }

  fun isLowercaseHexOnly(value: String): Boolean {
    if (value.isEmpty()) return false
    for (ch in value) {
      val isDigit = ch in '0'..'9'
      val isLowerHex = ch in 'a'..'f'
      if (!isDigit && !isLowerHex) {
        return false
      }
    }
    return true
  }

  fun validateSecret(secret: String): FieldValidation {
    return if (secret.isEmpty()) {
      FieldValidation.Waiting
    } else {
      FieldValidation.Valid
    }
  }

  fun validateChallengeHex(value: String): FieldValidation {
    if (value.isEmpty()) {
      return FieldValidation.Invalid(ValidationError.MISSING_CHALLENGE)
    }
    if (!isHexOnly(value)) {
      return FieldValidation.Invalid(ValidationError.CHALLENGE_NON_HEX)
    }
    if (value.length != CHALLENGE_HEX_LENGTH) {
      return FieldValidation.Invalid(ValidationError.CHALLENGE_INVALID_LENGTH)
    }
    return FieldValidation.Valid
  }

  fun validateNonceHex(value: String): FieldValidation {
    if (value.isEmpty()) {
      return FieldValidation.Invalid(ValidationError.MISSING_NONCE)
    }
    if (!isHexOnly(value)) {
      return FieldValidation.Invalid(ValidationError.NONCE_NON_HEX)
    }
    if (value.length != NONCE_HEX_LENGTH) {
      return FieldValidation.Invalid(ValidationError.NONCE_INVALID_LENGTH)
    }
    return FieldValidation.Valid
  }

  fun isValidSignatureHex(signature: String): Boolean {
    return signature.length == SIGNATURE_HEX_LENGTH && isLowercaseHexOnly(signature)
  }
}
