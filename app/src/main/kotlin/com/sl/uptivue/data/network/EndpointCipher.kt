package com.sl.uptivue.data.network

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EndpointCipher @Inject constructor() {
    private val lock = Any()

    fun encrypt(id: UUID, address: String): ByteArray = synchronized(lock) {
        val plain = address.toByteArray(StandardCharsets.UTF_8)
        try {
            require(plain.size in 1..8192)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key(create = true))
            require(cipher.iv.size == IV_BYTES)
            cipher.updateAAD(aad(id))
            byteArrayOf(FORMAT) + cipher.iv + cipher.doFinal(plain)
        } finally {
            plain.fill(0)
        }
    }

    fun decrypt(id: UUID, value: ByteArray): String = synchronized(lock) {
        require(value.size in (1 + IV_BYTES + 16 + 1)..(1 + IV_BYTES + 16 + 8192))
        require(value[0] == FORMAT)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(create = false), GCMParameterSpec(128, value, 1, IV_BYTES))
        cipher.updateAAD(aad(id))
        val plain = cipher.doFinal(value, 1 + IV_BYTES, value.size - 1 - IV_BYTES)
        try {
            String(plain, StandardCharsets.UTF_8)
        } finally {
            plain.fill(0)
        }
    }

    private fun key(create: Boolean): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getKey(ALIAS, null)
        if (existing != null) return existing as? SecretKey ?: error("Invalid endpoint key type")
        check(create && !store.containsAlias(ALIAS)) { "Endpoint key unavailable" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build())
            generateKey()
        }
    }

    private fun aad(id: UUID): ByteArray =
        ("uptivue:endpoint:1:" + id).toByteArray(StandardCharsets.UTF_8)

    private companion object {
        const val ALIAS = "uptivue.endpoint.v1"
        const val FORMAT: Byte = 1
        const val IV_BYTES = 12
    }
}
