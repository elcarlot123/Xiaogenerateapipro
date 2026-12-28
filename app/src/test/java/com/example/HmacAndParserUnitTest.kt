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

  private val validChallenge =
    "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff" +
      "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff"
  private val validNonce = "deadbeef0123456789abcdef"
  private val dummySecret = "dummy-test-secret-do-not-use"
  private val expectedOpenSslSignature =
    "557357032368042fd2c1f808959f1c77b0c27ea7c86558bd1a219961c52e390b"

  @Test
  fun `1 rfc 4231 test case 2 hmac sha256 vector matches`() {
    val result = HmacGenerator.computeRawHex(
      secret = "Jefe",
      message = "what do ya want for nothing?",
    )
    assertEquals(
      "5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843",
      result,
    )
  }

  @Test
  fun `2 hmac output matches openssl digest byte for byte`() {
    val sigFromString = HmacGenerator.generate(
      secret = dummySecret,
      challengeHex = validChallenge,
      nonceHex = validNonce,
    )
    val secretChars = dummySecret.toCharArray()
    val sigFromChars = HmacGenerator.generateFromChars(
      secretChars = secretChars,
      challengeHex = validChallenge.uppercase(),
      nonceHex = validNonce.uppercase(),
    )
    assertEquals(expectedOpenSslSignature, sigFromString)
    assertEquals(expectedOpenSslSignature, sigFromChars)
  }

  @Test
  fun `3 challenge 127 hex chars is rejected`() {
    val input = "challenge_hex=${validChallenge.dropLast(1)}\nnonce=$validNonce"
    val result = ChallengeParser.parse(input)
    assertFalse(result.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.CHALLENGE_INVALID_LENGTH),
      result.challengeValidation,
    )
  }

  @Test
  fun `4 challenge 129 hex chars is rejected`() {
    val input = "challenge_hex=${validChallenge}a\nnonce=$validNonce"
    val result = ChallengeParser.parse(input)
    assertFalse(result.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.CHALLENGE_INVALID_LENGTH),
      result.challengeValidation,
    )
  }

  @Test
  fun `5 nonce 23 hex chars is rejected`() {
    val input = "challenge_hex=$validChallenge\nnonce=${validNonce.dropLast(1)}"
    val result = ChallengeParser.parse(input)
    assertFalse(result.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.NONCE_INVALID_LENGTH),
      result.nonceValidation,
    )
  }

  @Test
  fun `6 nonce 25 hex chars is rejected`() {
    val input = "challenge_hex=$validChallenge\nnonce=${validNonce}f"
    val result = ChallengeParser.parse(input)
    assertFalse(result.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.NONCE_INVALID_LENGTH),
      result.nonceValidation,
    )
  }

  @Test
  fun `7 non hex characters are rejected`() {
    val badChallenge = "z" + validChallenge.drop(1)
    val badNonce = "g" + validNonce.drop(1)
    val result = ChallengeParser.parse("challenge_hex=$badChallenge\nnonce=$badNonce")
    assertFalse(result.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.CHALLENGE_NON_HEX),
      result.challengeValidation,
    )
    assertEquals(
      FieldValidation.Invalid(ValidationError.NONCE_NON_HEX),
      result.nonceValidation,
    )
  }

  @Test
  fun `8 missing line is rejected`() {
    val missingNonce = ChallengeParser.parse("challenge_hex=$validChallenge")
    assertFalse(missingNonce.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.MISSING_NONCE),
      missingNonce.nonceValidation,
    )

    val missingChallenge = ChallengeParser.parse("nonce=$validNonce")
    assertFalse(missingChallenge.isReady)
    assertEquals(
      FieldValidation.Invalid(ValidationError.MISSING_CHALLENGE),
      missingChallenge.challengeValidation,
    )
  }

  @Test
  fun `9 duplicate keys are rejected`() {
    val dupChallenge =
      "challenge_hex=$validChallenge\nCHALLENGE_HEX=$validChallenge\nnonce=$validNonce"
    val result = ChallengeParser.parse(dupChallenge)
    assertFalse(result.isReady)
    assertEquals(ValidationError.DUPLICATE_KEY, result.generalError)
    assertEquals(FieldValidation.Valid, result.nonceValidation)

    val dupNonce = "challenge_hex=$validChallenge\nnonce=$validNonce\nNonce=$validNonce"
    val result2 = ChallengeParser.parse(dupNonce)
    assertFalse(result2.isReady)
    assertEquals(ValidationError.DUPLICATE_KEY, result2.generalError)
    assertEquals(FieldValidation.Valid, result2.challengeValidation)
  }

  @Test
  fun `unknown keys and malformed lines are rejected`() {
    val unknown = "challenge_hex=$validChallenge\nnonce=$validNonce\nextra=abc"
    val res1 = ChallengeParser.parse(unknown)
    assertFalse(res1.isReady)
    assertEquals(ValidationError.UNKNOWN_KEY, res1.generalError)

    val malformed = "not_a_key_value_pair"
    val res2 = ChallengeParser.parse(malformed)
    assertFalse(res2.isReady)
    assertEquals(ValidationError.INVALID_LINE_FORMAT, res2.generalError)
  }

  @Test
  fun `10 reversed line order parses cleanly and normalizes lowercase`() {
    val input = "NONCE=${validNonce.uppercase()}\r\nCHALLENGE_HEX=${validChallenge.uppercase()}"
    val result = ChallengeParser.parse(input)
    assertTrue(result.isReady)
    assertNull(result.generalError)
    assertEquals(validChallenge, result.challengeHex)
    assertEquals(validNonce, result.nonceHex)
  }

  @Test
  fun `11 whitespace around keys values and blank lines is trimmed`() {
    val input = "\n   challenge_hex  =   ${validChallenge.uppercase()}   \n\n  nonce =  ${validNonce.uppercase()}  \n"
    val result = ChallengeParser.parse(input)
    assertTrue(result.isReady)
    assertEquals(validChallenge, result.challengeHex)
    assertEquals(validNonce, result.nonceHex)
  }

  @Test
  fun `12 output is always 64 lowercase hex characters`() {
    val sig = HmacGenerator.generate(
      secret = "utf8-secret-🔑-test",
      challengeHex = validChallenge.uppercase(),
      nonceHex = validNonce.uppercase(),
    )
    assertEquals(64, sig.length)
    assertTrue(InputValidator.isValidSignatureHex(sig))
    assertEquals(sig.lowercase(), sig)
  }

  @Test
  fun `13 ui state toString never leaks secret or signature`() {
    val state = MainUiState(
      secret = "super-sensitive-admin-secret-xyz",
      rawChallengeInput = "challenge_hex=$validChallenge\nnonce=$validNonce",
      parseResult = ChallengeParser.parse("challenge_hex=$validChallenge\nnonce=$validNonce"),
      signature = expectedOpenSslSignature,
    )
    val stringified = state.toString()
    assertFalse(stringified.contains("super-sensitive-admin-secret-xyz"))
    assertFalse(stringified.contains(expectedOpenSslSignature))
    assertFalse(stringified.contains(validChallenge))
    assertFalse(stringified.contains(validNonce))
  }
}
