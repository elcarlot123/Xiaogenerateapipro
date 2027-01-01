package com.example

import com.example.crypto.ChallengeParser
import com.example.crypto.FieldValidation
import com.example.crypto.HmacGenerator
import com.example.crypto.InputValidator
import com.example.crypto.ValidationError
import com.example.ui.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HmacAndParserUnitTest {
  private val validChallenge = "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff"
  private val validNonce = "deadbeef0123456789abcdef01234567"
  private val dummySecret = "dummy-test-secret-do-not-use"
  private val expectedSignature = "aeb0c3cb9be623f79610b298522b2740a36fc6e30ccbac2e7417f30fce2646bf"

  @Test
  fun `rfc 4231 hmac sha256 vector matches`() {
    assertEquals(
      "5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843",
      HmacGenerator.computeRawHex("Jefe", "what do ya want for nothing?"),
    )
  }

  @Test
  fun `worker protocol hmac matches expected output for owner and tenant secrets`() {
    assertEquals(expectedSignature, HmacGenerator.generate(dummySecret, validChallenge, validNonce))
    assertEquals(
      expectedSignature,
      HmacGenerator.generateFromChars(dummySecret.toCharArray(), validChallenge.uppercase(), validNonce.uppercase()),
    )
  }

  @Test
  fun `challenge must be exactly 64 hex characters`() {
    assertEquals(64, InputValidator.CHALLENGE_HEX_LENGTH)
    assertEquals(
      FieldValidation.Invalid(ValidationError.CHALLENGE_INVALID_LENGTH),
      InputValidator.validateChallengeHex(validChallenge.dropLast(1)),
    )
    assertEquals(
      FieldValidation.Invalid(ValidationError.CHALLENGE_INVALID_LENGTH),
      InputValidator.validateChallengeHex(validChallenge + "a"),
    )
  }

  @Test
  fun `nonce must be exactly 32 hex characters`() {
    assertEquals(32, InputValidator.NONCE_HEX_LENGTH)
    assertEquals(
      FieldValidation.Invalid(ValidationError.NONCE_INVALID_LENGTH),
      InputValidator.validateNonceHex(validNonce.dropLast(1)),
    )
    assertEquals(
      FieldValidation.Invalid(ValidationError.NONCE_INVALID_LENGTH),
      InputValidator.validateNonceHex(validNonce + "a"),
    )
  }

  @Test
  fun `non hex characters are rejected`() {
    assertEquals(
      FieldValidation.Invalid(ValidationError.CHALLENGE_NON_HEX),
      InputValidator.validateChallengeHex("z" + validChallenge.drop(1)),
    )
    assertEquals(
      FieldValidation.Invalid(ValidationError.NONCE_NON_HEX),
      InputValidator.validateNonceHex("g" + validNonce.drop(1)),
    )
  }

  @Test
  fun `missing challenge or nonce is rejected`() {
    assertEquals(
      FieldValidation.Invalid(ValidationError.MISSING_NONCE),
      ChallengeParser.parse("challenge_hex=$validChallenge").nonceValidation,
    )
    assertEquals(
      FieldValidation.Invalid(ValidationError.MISSING_CHALLENGE),
      ChallengeParser.parse("nonce=$validNonce").challengeValidation,
    )
  }

  @Test
  fun `duplicate keys are rejected`() {
    val result = ChallengeParser.parse(
      "challenge_hex=$validChallenge\nCHALLENGE_HEX=$validChallenge\nnonce=$validNonce",
    )
    assertFalse(result.isReady)
    assertEquals(ValidationError.DUPLICATE_KEY, result.generalError)
  }

  @Test
  fun `unknown keys including challenge id are rejected from hmac input`() {
    val result = ChallengeParser.parse(
      "challenge_id=tenant-challenge-id\nchallenge_hex=$validChallenge\nnonce=$validNonce",
    )
    assertFalse(result.isReady)
    assertEquals(ValidationError.UNKNOWN_KEY, result.generalError)
  }

  @Test
  fun `reversed order uppercase and whitespace parse cleanly`() {
    val result = ChallengeParser.parse(
      "\n NONCE = ${validNonce.uppercase()} \r\n CHALLENGE_HEX = ${validChallenge.uppercase()} \n",
    )
    assertTrue(result.isReady)
    assertNull(result.generalError)
    assertEquals(validChallenge, result.challengeHex)
    assertEquals(validNonce, result.nonceHex)
  }

  @Test
  fun `signature is 64 lowercase hex characters`() {
    val signature = HmacGenerator.generate(
      "utf8-secret-🔑-test",
      validChallenge.uppercase(),
      validNonce.uppercase(),
    )
    assertEquals(64, signature.length)
    assertTrue(InputValidator.isValidSignatureHex(signature))
    assertEquals(signature.lowercase(), signature)
  }

  @Test
  fun `ui state toString never leaks secret signature challenge or nonce`() {
    val state = MainUiState(
      secret = "super-sensitive-admin-secret-xyz",
      rawChallengeInput = "challenge_hex=$validChallenge\nnonce=$validNonce",
      parseResult = ChallengeParser.parse("challenge_hex=$validChallenge\nnonce=$validNonce"),
      signature = expectedSignature,
    )
    val stringified = state.toString()
    assertFalse(stringified.contains("super-sensitive-admin-secret-xyz"))
    assertFalse(stringified.contains(expectedSignature))
    assertFalse(stringified.contains(validChallenge))
    assertFalse(stringified.contains(validNonce))
  }
}
