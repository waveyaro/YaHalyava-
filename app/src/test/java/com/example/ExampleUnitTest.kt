package com.example

import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun defaultAdminPasswordHashMatches1550355() {
    val saltHex = "7a91c4e208b53f16d490a2c7e8513b6f"
    val expectedHash = "e499c4c8ea763ec1edc11e240fca32383729f64a642a12e4b684c009e4fbd733"
    val salt = ByteArray(saltHex.length / 2) { idx ->
      ((Character.digit(saltHex[idx * 2], 16) shl 4) + Character.digit(saltHex[idx * 2 + 1], 16)).toByte()
    }
    val spec = PBEKeySpec("1550355".toCharArray(), salt, 10_000, 256)
    val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    val computed = bytes.joinToString("") { "%02x".format(it) }
    assertTrue(MessageDigest.isEqual(computed.toByteArray(Charsets.UTF_8), expectedHash.toByteArray(Charsets.UTF_8)))
  }
}
