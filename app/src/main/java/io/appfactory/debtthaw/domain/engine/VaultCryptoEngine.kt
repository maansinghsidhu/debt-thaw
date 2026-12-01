package io.appfactory.debtthaw.domain.engine

import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * AES-256-GCM password-encrypted local backup codec using PBKDF2WithHmacSHA256.
 * Format: DT1:<base64(salt)>:<base64(iv)>:<base64(ciphertext+tag)>
 */
object VaultCryptoEngine {
    private const val HEADER = "DT1"
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val KEY_BITS = 256
    private const val PBKDF2_ITERATIONS = 120_000
    private val secureRandom = SecureRandom()

    fun encrypt(
        plaintext: String,
        passphrase: String,
    ): String {
        require(passphrase.length >= 6) { "Passphrase must be at least 6 characters." }
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val key = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))

        val encoder = Base64.getEncoder()
        return listOf(
            HEADER,
            encoder.encodeToString(salt),
            encoder.encodeToString(iv),
            encoder.encodeToString(ciphertext),
        ).joinToString(":")
    }

    fun decrypt(
        envelope: String,
        passphrase: String,
    ): String {
        val parts = envelope.trim().split(":")
        require(parts.size == 4 && parts[0] == HEADER) { "Unsupported or corrupted DebtThaw backup format." }
        val decoder = Base64.getDecoder()
        val salt = decoder.decode(parts[1])
        val iv = decoder.decode(parts[2])
        val ciphertext = decoder.decode(parts[3])
        require(salt.size == SALT_BYTES && iv.size == IV_BYTES) { "Invalid backup salt or IV length." }

        val key = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val plaintext = cipher.doFinal(ciphertext)
        return String(plaintext, StandardCharsets.UTF_8)
    }

    private fun deriveKey(
        passphrase: String,
        salt: ByteArray,
    ): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        val keyBytes = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(keyBytes, "AES")
    }
}
