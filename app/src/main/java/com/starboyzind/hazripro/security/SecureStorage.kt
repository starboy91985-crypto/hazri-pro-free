package com.starboyzind.hazripro.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore (AES-256-GCM) backed secure storage for PIN hash, Terms consent,
 * and end-to-end encrypted backup/restore payloads.
 */
class SecureStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val combined = ByteBuffer.allocate(4 + iv.size + encrypted.size)
            .putInt(iv.size)
            .put(iv)
            .put(encrypted)
            .array()
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(cipherText: String): String? {
        return try {
            val combined = Base64.decode(cipherText, Base64.NO_WRAP)
            val buffer = ByteBuffer.wrap(combined)
            val ivSize = buffer.int
            if (ivSize < 12 || ivSize > 16) return null
            val iv = ByteArray(ivSize)
            buffer.get(iv)
            val encrypted = ByteArray(buffer.remaining())
            buffer.get(encrypted)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun isWelcomeSeen(): Boolean {
        val raw = prefs.getString(KEY_WELCOME, null) ?: return false
        return decrypt(raw) == "seen_v2"
    }

    fun setWelcomeSeen(seen: Boolean) {
        if (seen) {
            prefs.edit().putString(KEY_WELCOME, encrypt("seen_v2")).apply()
        } else {
            prefs.edit().remove(KEY_WELCOME).apply()
        }
    }

    fun isTermsAccepted(): Boolean {
        val raw = prefs.getString(KEY_TERMS, null) ?: return false
        return decrypt(raw) == "accepted_v1"
    }

    fun setTermsAccepted(accepted: Boolean) {
        if (accepted) {
            prefs.edit().putString(KEY_TERMS, encrypt("accepted_v1")).apply()
        } else {
            prefs.edit().remove(KEY_TERMS).apply()
        }
    }

    fun hasPin(): Boolean = prefs.contains(KEY_PIN_HASH)

    fun setPin(pin: String) {
        val hash = sha256("hazri_salt_$pin")
        prefs.edit().putString(KEY_PIN_HASH, encrypt(hash)).apply()
    }

    fun verifyPin(pin: String): Boolean {
        val raw = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val savedHash = decrypt(raw) ?: return false
        return savedHash == sha256("hazri_salt_$pin")
    }

    fun encryptBackupPayload(json: String): String = encrypt(json)

    fun decryptBackupPayload(cipherText: String): String? = decrypt(cipherText)

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val PREFS_NAME = "hazri_pro_secure_prefs"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "hazri_pro_master_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        private const val KEY_WELCOME = "enc_welcome"
        private const val KEY_TERMS = "enc_terms"
        private const val KEY_PIN_HASH = "enc_pin_hash"
    }
}
