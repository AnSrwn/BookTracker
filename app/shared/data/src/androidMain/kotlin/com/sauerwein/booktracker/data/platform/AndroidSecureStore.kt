package com.sauerwein.booktracker.data.platform

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Values encrypted with an AES-GCM key that never leaves the Android Keystore; only IV and ciphertext
 * are in SharedPreferences. The prefs file is excluded from backups, since the key does not move to
 * another device.
 */
class AndroidSecureStore(
    context: Context,
) : SecureStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    override fun read(key: String): String? {
        val stored = prefs.getString(key, null) ?: return null

        return try {
            val bytes = Base64.decode(stored, Base64.NO_WRAP)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(TAG_BITS, bytes, 0, IV_BYTES))

            cipher.doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES).decodeToString()
        } catch (e: Exception) {
            if (!e.isPermanent()) throw e

            delete(key)
            null
        }
    }

    @Synchronized
    override fun write(
        key: String,
        value: String,
    ) {
        // A Keystore error can be temporary, so the old key gets a second try before it is replaced
        if (tryToStore(key, value) || tryToStore(key, value)) return

        // Some devices break the key on an OS update, and every read and write would fail from then
        // on. Values saved with the old key can no longer be read and are dropped on their next read.
        deleteKey()
        encryptAndStore(key, value)
    }

    private fun tryToStore(
        key: String,
        value: String,
    ): Boolean =
        try {
            encryptAndStore(key, value)
            true
        } catch (_: Exception) {
            false
        }

    private fun encryptAndStore(
        key: String,
        value: String,
    ) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())

        val bytes = cipher.iv + cipher.doFinal(value.encodeToByteArray())

        prefs.edit().putString(key, Base64.encodeToString(bytes, Base64.NO_WRAP)).commit()
    }

    @Synchronized
    override fun delete(key: String) {
        prefs.edit().remove(key).commit()
    }

    private fun deleteKey() {
        KeyStore.getInstance(KEYSTORE).apply { load(null) }.deleteEntry(KEY_ALIAS)
    }

    // A removed or replaced key (a new one fails the tag check) or a damaged value can never be read
    // again. Other Keystore errors can be temporary, so the value stays for the next try.
    private fun Exception.isPermanent(): Boolean =
        this is AEADBadTagException ||
            this is KeyPermanentlyInvalidatedException ||
            this is UnrecoverableKeyException ||
            this is IllegalArgumentException

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val spec =
            KeyGenParameterSpec
                .Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()

        return KeyGenerator
            .getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    companion object {
        /** Named in the app's backup rules, which leave this file out. */
        const val PREFS_NAME = "booktracker_secure"

        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "booktracker_secure_store"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_BYTES = 12
        private const val TAG_BITS = 128
    }
}
