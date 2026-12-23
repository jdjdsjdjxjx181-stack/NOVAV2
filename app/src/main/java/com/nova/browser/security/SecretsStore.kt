package com.nova.browser.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * API keys are encrypted with an AES key held by Android Keystore.
 *
 * New credentials are namespaced by assistant + provider. The provider-only
 * accessors remain for default credentials and migration from earlier NOVA builds.
 */
class SecretsStore(context: Context) {
    private val prefs = context.getSharedPreferences("nova_secrets", Context.MODE_PRIVATE)
    private val alias = "com.nova.browser.api-key-aes"

    /** Save a default/provider-level key, kept for backwards compatibility. */
    fun save(provider: String, value: String) = saveEncrypted(legacyKey(provider), value)

    /** Save a key that belongs only to one assistant and one provider. */
    fun save(provider: String, assistantId: String, value: String) =
        saveEncrypted(scopedKey(provider, assistantId), value)

    /** Read a default/provider-level key, kept for backwards compatibility. */
    fun read(provider: String): String? = readEncrypted(legacyKey(provider))

    /**
     * Read the scoped key first. Yuki may fall back to a legacy default key so
     * existing installations keep working; custom assistants never inherit it.
     */
    fun read(provider: String, assistantId: String): String? {
        return readEncrypted(scopedKey(provider, assistantId))
            ?: if (assistantId.equals("yuki", ignoreCase = true)) read(provider) else null
    }

    fun has(provider: String): Boolean = !prefs.getString(legacyKey(provider), null).isNullOrBlank()

    fun has(provider: String, assistantId: String): Boolean {
        val scoped = !prefs.getString(scopedKey(provider, assistantId), null).isNullOrBlank()
        val legacyYukiKey = assistantId.equals("yuki", ignoreCase = true) && has(provider)
        return scoped || legacyYukiKey
    }

    fun delete(provider: String) {
        prefs.edit().remove(legacyKey(provider)).apply()
    }

    fun delete(provider: String, assistantId: String) {
        val edit = prefs.edit().remove(scopedKey(provider, assistantId))
        // The default key was the original storage location for Yuki's credentials.
        if (assistantId.equals("yuki", ignoreCase = true)) edit.remove(legacyKey(provider))
        edit.apply()
    }

    /** Remove every provider key that belongs to a deleted custom assistant. */
    fun deleteAssistant(assistantId: String) {
        val safeAssistant = assistantId.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "assistant" }
        val prefix = "api_${safeAssistant}_"
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith(prefix) }.forEach { key -> editor.remove(key) }
        editor.apply()
    }

    private fun saveEncrypted(storageKey: String, value: String) {
        val clean = value.trim()
        if (clean.isEmpty()) {
            prefs.edit().remove(storageKey).apply()
            return
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(clean.toByteArray(Charsets.UTF_8))
        val packed = cipher.iv + encrypted
        prefs.edit().putString(storageKey, Base64.encodeToString(packed, Base64.NO_WRAP)).apply()
    }

    private fun readEncrypted(storageKey: String): String? {
        val packed = prefs.getString(storageKey, null) ?: return null
        return runCatching {
            val bytes = Base64.decode(packed, Base64.NO_WRAP)
            require(bytes.size > IV_LENGTH) { "Некорректный зашифрованный ключ" }
            val iv = bytes.copyOfRange(0, IV_LENGTH)
            val cipherText = bytes.copyOfRange(IV_LENGTH, bytes.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun legacyKey(provider: String): String =
        "api_${provider.lowercase().replace(Regex("[^a-z0-9]"), "")}"

    private fun scopedKey(provider: String, assistantId: String): String {
        val safeProvider = provider.lowercase().replace(Regex("[^a-z0-9]"), "")
        val safeAssistant = assistantId.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "assistant" }
        return "api_${safeAssistant}_$safeProvider"
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_LENGTH = 12
        const val TAG_LENGTH_BITS = 128
    }
}
