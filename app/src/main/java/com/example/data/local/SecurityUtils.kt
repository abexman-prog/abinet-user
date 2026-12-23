package com.example.data.local

import java.security.MessageDigest

enum class PasswordStrength(val label: String, val score: Int) {
  WEAK("Weak", 1),
  FAIR("Fair", 2),
  STRONG("Strong", 3),
}

object SecurityUtils {
  private const val SALT_PREFIX = "abigram:"

  fun hashPassword(rawPassword: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = digest.digest("$SALT_PREFIX$rawPassword".toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun verifyPassword(rawPassword: String, expectedHash: String): Boolean {
    if (expectedHash.isBlank()) return false
    return hashPassword(rawPassword) == expectedHash
  }

  fun evaluateStrength(password: String): PasswordStrength {
    var points = 0
    if (password.length >= 6) points++
    if (password.length >= 10) points++
    if (password.any { it.isDigit() } && password.any { it.isLetter() }) points++
    if (password.any { !it.isLetterOrDigit() }) points++
    return when {
      password.length < 4 || points <= 1 -> PasswordStrength.WEAK
      points == 2 -> PasswordStrength.FAIR
      else -> PasswordStrength.STRONG
    }
  }
}
