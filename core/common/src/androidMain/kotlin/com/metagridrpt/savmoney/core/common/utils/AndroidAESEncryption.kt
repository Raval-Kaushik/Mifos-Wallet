package com.metagridrpt.savmoney.core.common.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import android.util.Log
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Simple AES-128 encryption/decryption utility for Android
 *
 * Usage:
 * - Encrypt sensitive data: AndroidAESEncryption.encrypt("sensitive data")
 * - Decrypt sensitive data: AndroidAESEncryption.decrypt("encrypted data")
 */
object AndroidAESEncryption {
    private const val AES_KEY_SIZE = 128
    private const val AES_ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "MifosPayEncryptionKey"
    private const val PREFS_NAME = "encryption_prefs"
    private const val IV_PREF_KEY = "encryption_iv"
    private const val TAG = "AndroidAESEncryption"

    // IMPORTANT: This should be the same key used by your backend
    // This is a 256-bit AES key (32 bytes)
    private const val SHARED_SECRET_KEY = "V8d3B7nEq4WzXj6pKm6TcRf9LgYuQzA1"

    private val iv = ByteArray(16).apply {
        SecureRandom().nextBytes(this)
    }

    private var secretKeySpec: SecretKeySpec? = null
    private var sharedPreferences: SharedPreferences? = null

    init {
        // Generate a default key when first initialized
        generateKey()
    }

    /**
     * Initialize encryption with application context
     * Should be called from Application.onCreate()
     */
    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Initialize IV from preferences or generate new one
        val savedIv = sharedPreferences?.getString(IV_PREF_KEY, null)

        if (savedIv != null) {
            try {
                System.arraycopy(Base64.decode(savedIv, Base64.DEFAULT), 0, iv, 0, iv.size)
            } catch (e: Exception) {
                Log.e(TAG, "Error loading IV, generating new one", e)
                regenerateIv()
            }
        } else {
            regenerateIv()
        }

        // Initialize encryption key
        generateKey()
    }

    /**
     * Generate new random IV and save to preferences
     */
    private fun regenerateIv() {
        SecureRandom().nextBytes(iv)
        sharedPreferences?.edit()
            ?.putString(IV_PREF_KEY, Base64.encodeToString(iv, Base64.DEFAULT))
            ?.apply()
    }

    /**
     * Generate a new encryption key
     */
    fun generateKey() {
        try {
            // Use the shared secret key
            secretKeySpec = SecretKeySpec(SHARED_SECRET_KEY.toByteArray(), AES_ALGORITHM)
        } catch (e: Exception) {
            Log.e(TAG, "Error generating key", e)
        }
    }

    /**
     * Set a custom encryption key if you need to change it at runtime
     * @param key The key (must be valid for AES-128)
     */
    fun setCustomKey(key: String) {
        try {
            val keyBytes = key.toByteArray()
            secretKeySpec = SecretKeySpec(keyBytes, AES_ALGORITHM)
        } catch (e: Exception) {
            Log.e(TAG, "Error setting custom key", e)
        }
    }

    /**
     * Encrypt data using AES-128
     * @param data The string to encrypt
     * @return The encrypted string in Base64 format
     */
    fun encrypt(data: String): String {
        return try {
            if (secretKeySpec == null) {
                generateKey()
            }

            // Generate new random IV each time for better security
            val freshIv = ByteArray(16).apply {
                SecureRandom().nextBytes(this)
            }

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, IvParameterSpec(freshIv))

            val encryptedBytes = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
            val result = ByteArray(freshIv.size + encryptedBytes.size)

            System.arraycopy(freshIv, 0, result, 0, freshIv.size)
            System.arraycopy(encryptedBytes, 0, result, freshIv.size, encryptedBytes.size)

            // Use NO_WRAP to ensure compatibility with backend
            Base64.encodeToString(result, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e(TAG, "Encryption failed", e)
            // Log error if needed
            data
        }
    }

    /**
     * Decrypt data using AES-128
     * @param encryptedData The encrypted string in Base64 format
     * @return The decrypted string
     */
    fun decrypt(encryptedData: String): String {
        return try {
            // Check for empty data
            if (encryptedData.isEmpty()) {
                return encryptedData
            }

            // Decode base64 with NO_WRAP for compatibility with backend
            val encryptedBytes = Base64.decode(encryptedData, Base64.NO_WRAP)

            // Make sure we have enough data (at least IV + 1 block)
            if (encryptedBytes.size <= 16) {
                Log.e(TAG, "Invalid encrypted data - too short")
                return encryptedData
            }

            // Extract IV from first 16 bytes
            val ivFromData = ByteArray(16)
            System.arraycopy(encryptedBytes, 0, ivFromData, 0, 16)

            // Extract actual encrypted data (everything after IV)
            val dataBytes = ByteArray(encryptedBytes.size - 16)
            System.arraycopy(encryptedBytes, 16, dataBytes, 0, dataBytes.size)

            // Initialize cipher with extracted IV
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, IvParameterSpec(ivFromData))

            // Decrypt and convert to string
            String(cipher.doFinal(dataBytes), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.e(TAG, "Decryption failed: ${e.message}", e)
            // Return original data on error
            encryptedData
        }
    }
}
