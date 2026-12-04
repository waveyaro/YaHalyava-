package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PortalLanguage
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.adminDataStore: DataStore<Preferences> by preferencesDataStore(name = "yahalyava_prefs")

class AdminPreferencesRepository(private val context: Context) {

    private object Keys {
        val ADMIN_EMAIL = stringPreferencesKey("admin_email")
        val PASSWORD_SALT = stringPreferencesKey("password_salt")
        val PASSWORD_HASH = stringPreferencesKey("password_hash")
        val RECOVERY_CODE_HASH = stringPreferencesKey("recovery_code_hash")
        val RECOVERY_EXPIRES_AT = longPreferencesKey("recovery_expires_at")
        val PORTAL_LANGUAGE = stringPreferencesKey("portal_language")
    }

    companion object {
        const val DEFAULT_ADMIN_EMAIL = "yarovoycoffe@gmail.com"
        private const val INITIAL_SALT_HEX = "7a91c4e208b53f16d490a2c7e8513b6f"
        private const val INITIAL_HASH_HEX =
            "e499c4c8ea763ec1edc11e240fca32383729f64a642a12e4b684c009e4fbd733"
        private const val PBKDF2_ITERATIONS = 10_000
        private const val RECOVERY_TTL_MS = 15 * 60 * 1000L
    }

    val portalLanguage: Flow<PortalLanguage> = context.adminDataStore.data.map { prefs ->
        PortalLanguage.fromCode(prefs[Keys.PORTAL_LANGUAGE] ?: PortalLanguage.DE.code)
    }

    val adminEmail: Flow<String> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL
    }

    suspend fun setLanguage(language: PortalLanguage) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.PORTAL_LANGUAGE] = language.code
        }
    }

    suspend fun verifyCredentials(email: String, password: String): Boolean {
        val prefs = context.adminDataStore.data.first()
        val storedEmail = (prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL).trim()
        if (!email.trim().equals(storedEmail, ignoreCase = true)) {
            return false
        }
        val saltHex = prefs[Keys.PASSWORD_SALT] ?: INITIAL_SALT_HEX
        val expectedHashHex = prefs[Keys.PASSWORD_HASH] ?: INITIAL_HASH_HEX
        val computedHashHex = hashPassword(password, hexToBytes(saltHex))
        return MessageDigest.isEqual(
            computedHashHex.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8)
        )
    }

    suspend fun initiatePasswordRecovery(emailInput: String): Result<String> {
        val prefs = context.adminDataStore.data.first()
        val storedEmail = (prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL).trim()
        if (!emailInput.trim().equals(storedEmail, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("EMAIL_MISMATCH"))
        }
        val code = generateSixDigitCode()
        val codeHash = sha256Hex(code)
        val expiresAt = System.currentTimeMillis() + RECOVERY_TTL_MS
        context.adminDataStore.edit { editPrefs ->
            editPrefs[Keys.RECOVERY_CODE_HASH] = codeHash
            editPrefs[Keys.RECOVERY_EXPIRES_AT] = expiresAt
        }
        return Result.success(code)
    }

    suspend fun completePasswordRecovery(
        emailInput: String,
        codeInput: String,
        newPassword: String
    ): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        val prefs = context.adminDataStore.data.first()
        val storedEmail = (prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL).trim()
        if (!emailInput.trim().equals(storedEmail, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("EMAIL_MISMATCH"))
        }
        val expectedCodeHash = prefs[Keys.RECOVERY_CODE_HASH].orEmpty()
        val expiresAt = prefs[Keys.RECOVERY_EXPIRES_AT] ?: 0L
        if (expectedCodeHash.isBlank() || System.currentTimeMillis() > expiresAt) {
            return Result.failure(IllegalStateException("CODE_EXPIRED"))
        }
        val providedHash = sha256Hex(codeInput.trim())
        if (!MessageDigest.isEqual(
                providedHash.toByteArray(Charsets.UTF_8),
                expectedCodeHash.toByteArray(Charsets.UTF_8)
            )
        ) {
            return Result.failure(IllegalArgumentException("INVALID_CODE"))
        }
        updatePasswordInternal(newPassword)
        return Result.success(Unit)
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        val prefs = context.adminDataStore.data.first()
        val storedEmail = prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL
        if (!verifyCredentials(storedEmail, currentPassword)) {
            return Result.failure(IllegalArgumentException("WRONG_CURRENT_PASSWORD"))
        }
        updatePasswordInternal(newPassword)
        return Result.success(Unit)
    }

    suspend fun updateAdminEmail(newEmail: String): Result<Unit> {
        val trimmed = newEmail.trim()
        if (!trimmed.contains("@") || !trimmed.contains(".")) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        context.adminDataStore.edit { prefs ->
            prefs[Keys.ADMIN_EMAIL] = trimmed
        }
        return Result.success(Unit)
    }

    private suspend fun updatePasswordInternal(newPassword: String) {
        val newSalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val newHash = hashPassword(newPassword, newSalt)
        context.adminDataStore.edit { prefs ->
            prefs[Keys.PASSWORD_SALT] = bytesToHex(newSalt)
            prefs[Keys.PASSWORD_HASH] = newHash
            prefs.remove(Keys.RECOVERY_CODE_HASH)
            prefs.remove(Keys.RECOVERY_EXPIRES_AT)
        }
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return bytesToHex(bytes)
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytesToHex(digest)
    }

    private fun generateSixDigitCode(): String {
        val num = SecureRandom().nextInt(900_000) + 100_000
        return num.toString()
    }

    private fun bytesToHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
