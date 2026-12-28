package com.example.crypto

import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.StandardCharsets
import java.util.Arrays
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Local HMAC-SHA256 generator strictly following the Xiao Ai Admin protocol:
 *
 *   HMAC-SHA256(ADMIN_HMAC_SECRET, CHALLENGE_HEX + ":" + NONCE)
 *
 * Equivalent to:
 *   printf '%s' "${CHALLENGE}:${NONCE}" | openssl dgst -sha256 -hmac "$SECRET"
 *
 * No newline is appended. Both secret and message are encoded as UTF-8.
 * Output is guaranteed to be exactly 64 lowercase hexadecimal characters.
 *
 * Memory note: Temporary byte arrays are zeroed in a `finally` block. Because
 * immutable JVM `String` objects cannot be forensically erased from memory,
 * `generateFromChars` is also provided when callers hold a mutable `CharArray`.
 */
object HmacGenerator {
  private const val ALGORITHM = "HmacSHA256"
  private const val DELIMITER = ':'
  private val HEX_CHARS = "0123456789abcdef".toCharArray()

  fun generate(
    secret: String,
    challengeHex: String,
    nonceHex: String,
  ): String {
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
    if (secretBuffer.hasArray()) {
      Arrays.fill(secretBuffer.array(), 0.toByte())
    }

    val messageBytes = "$normalizedChallenge$DELIMITER$normalizedNonce".toByteArray(StandardCharsets.UTF_8)
    return computeAndZero(secretBytes, messageBytes)
  }

  /**
   * Computes raw HMAC-SHA256(keyUtf8, messageUtf8) as 64 lowercase hex characters.
   * Useful for verifying standard RFC 4231 test vectors and OpenSSL compatibility.
   */
  fun computeRawHex(secret: String, message: String): String {
    require(secret.isNotEmpty()) { "Secret must not be empty" }
    val secretBytes = secret.toByteArray(StandardCharsets.UTF_8)
    val messageBytes = message.toByteArray(StandardCharsets.UTF_8)
    return computeAndZero(secretBytes, messageBytes)
  }

  private fun validateChallengeAndNonce(challengeHex: String, nonceHex: String) {
    require(InputValidator.validateChallengeHex(challengeHex) is FieldValidation.Valid) {
      "Challenge hex must be exactly 128 hex characters"
    }
    require(InputValidator.validateNonceHex(nonceHex) is FieldValidation.Valid) {
      "Nonce hex must be exactly 24 hex characters"
    }
  }

  private fun computeAndZero(secretBytes: ByteArray, messageBytes: ByteArray): String {
    var digestBytes: ByteArray? = null
    return try {
      val mac = Mac.getInstance(ALGORITHM)
      val keySpec = SecretKeySpec(secretBytes, ALGORITHM)
      mac.init(keySpec)
      digestBytes = mac.doFinal(messageBytes)
      toLowerHex(digestBytes)
    } finally {
      Arrays.fill(secretBytes, 0.toByte())
      Arrays.fill(messageBytes, 0.toByte())
      if (digestBytes != null) {
        Arrays.fill(digestBytes, 0.toByte())
      }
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
