package com.example.crypto

import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.StandardCharsets
import java.util.Arrays
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Offline HMAC-SHA256 helper for both Platform Owner (/v1) and Tenant Admin (/v2).
 *
 * HMAC-SHA256(secretUtf8, challenge_hex_lowercase + ":" + nonce_lowercase)
 *
 * challenge_id (required by the Tenant Admin verify request) is deliberately NOT
 * part of the HMAC message. Multi AI must retain and send challenge_id separately.
 * This app never requests challenges or verifies signatures with the Worker.
 */
object HmacGenerator {
  private const val ALGORITHM = "HmacSHA256"
  private const val DELIMITER = ':'
  private val HEX_CHARS = "0123456789abcdef".toCharArray()

  fun generate(secret: String, challengeHex: String, nonceHex: String): String {
    require(secret.isNotEmpty()) { "Secret must not be empty" }
    val normalizedChallenge = challengeHex.lowercase(Locale.ROOT)
    val normalizedNonce = nonceHex.lowercase(Locale.ROOT)
    validateChallengeAndNonce(normalizedChallenge, normalizedNonce)
    val secretBytes = secret.toByteArray(StandardCharsets.UTF_8)
    val messageBytes = "$normalizedChallenge$DELIMITER$normalizedNonce".toByteArray(StandardCharsets.UTF_8)
    return computeAndZero(secretBytes, messageBytes)
  }

  fun generateFromChars(
    secretChars: CharArray,
    challengeHex: String,
    nonceHex: String,
  ): String {
    require(secretChars.isNotEmpty()) { "Secret must not be empty" }
    val normalizedChallenge = challengeHex.lowercase(Locale.ROOT)
    val normalizedNonce = nonceHex.lowercase(Locale.ROOT)
    validateChallengeAndNonce(normalizedChallenge, normalizedNonce)

    val secretBuffer: ByteBuffer = StandardCharsets.UTF_8.encode(CharBuffer.wrap(secretChars))
    val secretBytes = ByteArray(secretBuffer.remaining())
    secretBuffer.get(secretBytes)
    if (secretBuffer.hasArray()) Arrays.fill(secretBuffer.array(), 0.toByte())
    val messageBytes = "$normalizedChallenge$DELIMITER$normalizedNonce".toByteArray(StandardCharsets.UTF_8)
    return computeAndZero(secretBytes, messageBytes)
  }

  /** Raw HMAC helper used by standard test vectors. */
  fun computeRawHex(secret: String, message: String): String {
    require(secret.isNotEmpty()) { "Secret must not be empty" }
    return computeAndZero(
      secret.toByteArray(StandardCharsets.UTF_8),
      message.toByteArray(StandardCharsets.UTF_8),
    )
  }

  private fun validateChallengeAndNonce(challengeHex: String, nonceHex: String) {
    require(InputValidator.validateChallengeHex(challengeHex) is FieldValidation.Valid) {
      "Challenge hex must be exactly 64 hex characters"
    }
    require(InputValidator.validateNonceHex(nonceHex) is FieldValidation.Valid) {
      "Nonce hex must be exactly 32 hex characters"
    }
  }

  private fun computeAndZero(secretBytes: ByteArray, messageBytes: ByteArray): String {
    var digestBytes: ByteArray? = null
    return try {
      val mac = Mac.getInstance(ALGORITHM)
      mac.init(SecretKeySpec(secretBytes, ALGORITHM))
      digestBytes = mac.doFinal(messageBytes)
      toLowerHex(digestBytes)
    } finally {
      Arrays.fill(secretBytes, 0.toByte())
      Arrays.fill(messageBytes, 0.toByte())
      digestBytes?.let { Arrays.fill(it, 0.toByte()) }
    }
  }

  private fun toLowerHex(bytes: ByteArray): String {
    val result = CharArray(bytes.size * 2)
    for (i in bytes.indices) {
      val value = bytes[i].toInt() and 0xFF
      result[i * 2] = HEX_CHARS[value ushr 4]
      result[i * 2 + 1] = HEX_CHARS[value and 0x0F]
    }
    return String(result)
  }
}
