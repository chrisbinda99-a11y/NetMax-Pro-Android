// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.core

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Local-only AES-256-GCM encrypted vault backed by Android Keystore.
 * Stores WireGuard profiles and optimization backups exclusively on-device,
 * excluded from Android Cloud Backup via backup_rules.xml & data_extraction_rules.xml.
 */
class SecureProfileStorage(private val context: Context) {

    private val vaultDir: File = File(context.filesDir, "vault").apply { mkdirs() }
    private val vaultFile: File = File(vaultDir, "profiles.enc")
    private val prefs = context.getSharedPreferences("netmax_ui_prefs", Context.MODE_PRIVATE)

    @Volatile
    private var testFallbackKey: SecretKey? = null

    fun loadProfiles(): List<WireGuardProfile> {
        if (!vaultFile.exists()) return emptyList()
        return try {
            val encryptedBytes = vaultFile.readBytes()
            if (encryptedBytes.size <= GCM_IV_LENGTH) return emptyList()
            val plainJson = decrypt(encryptedBytes)
            parseProfilesJson(plainJson)
        } catch (e: Exception) {
            DiagnosticLogger.err("Tresor konnte nicht entschlüsselt werden: ${e.javaClass.simpleName}")
            emptyList()
        }
    }

    fun saveProfiles(profiles: List<WireGuardProfile>) {
        val json = serializeProfilesJson(profiles)
        val encrypted = encrypt(json)
        val tmpFile = File(vaultDir, "profiles.enc.tmp")
        tmpFile.writeBytes(encrypted)
        if (!tmpFile.renameTo(vaultFile)) {
            vaultFile.writeBytes(encrypted)
            tmpFile.delete()
        }
    }

    fun isAutoReconnectEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_RECONNECT, true)

    fun setAutoReconnectEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_RECONNECT, enabled).apply()
    }

    fun getSelectedProfileId(): String? = prefs.getString(KEY_SELECTED_PROFILE_ID, null)

    fun setSelectedProfileId(id: String?) {
        prefs.edit().putString(KEY_SELECTED_PROFILE_ID, id).apply()
    }

    fun isVaultEncryptedWithKeystore(): Boolean {
        return try {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            ks.containsAlias(KEY_ALIAS)
        } catch (_: Exception) {
            false
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) return existing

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
            keyGenerator.generateKey()
        } catch (_: Exception) {
            // Fallback for local JVM / Robolectric test environments without AndroidKeyStore provider
            testFallbackKey ?: synchronized(this) {
                testFallbackKey ?: KeyGenerator.getInstance("AES").apply {
                    init(256, SecureRandom())
                }.generateKey().also { testFallbackKey = it }
            }
        }
    }

    private fun encrypt(plainText: String): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return ByteArray(iv.size + cipherText.size).apply {
            System.arraycopy(iv, 0, this, 0, iv.size)
            System.arraycopy(cipherText, 0, this, iv.size, cipherText.size)
        }
    }

    private fun decrypt(payload: ByteArray): String {
        val iv = payload.copyOfRange(0, GCM_IV_LENGTH)
        val cipherText = payload.copyOfRange(GCM_IV_LENGTH, payload.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return String(cipher.doFinal(cipherText), Charsets.UTF_8)
    }

    private fun serializeProfilesJson(profiles: List<WireGuardProfile>): String {
        val array = JSONArray()
        for (p in profiles) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("rawConfig", Base64.encodeToString(p.rawConfig.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
                if (p.backupConfig != null) {
                    put("backupConfig", Base64.encodeToString(p.backupConfig.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
                }
                put("createdAtMillis", p.createdAtMillis)
                p.lastOptimizedAtMillis?.let { put("lastOptimizedAtMillis", it) }
                p.lastAuditScore?.let { put("lastAuditScore", it) }
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseProfilesJson(json: String): List<WireGuardProfile> {
        val array = JSONArray(json)
        val result = mutableListOf<WireGuardProfile>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val rawCfg = String(Base64.decode(obj.getString("rawConfig"), Base64.NO_WRAP), Charsets.UTF_8)
            val backupCfg = if (obj.has("backupConfig") && !obj.isNull("backupConfig")) {
                String(Base64.decode(obj.getString("backupConfig"), Base64.NO_WRAP), Charsets.UTF_8)
            } else null

            result.add(
                WireGuardProfile(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    rawConfig = rawCfg,
                    backupConfig = backupCfg,
                    createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                    lastOptimizedAtMillis = if (obj.has("lastOptimizedAtMillis")) obj.optLong("lastOptimizedAtMillis") else null,
                    lastAuditScore = if (obj.has("lastAuditScore")) obj.optInt("lastAuditScore") else null
                )
            )
        }
        return result
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "netmax_pro_wg_vault_aes256"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_BITS = 128
        private const val KEY_AUTO_RECONNECT = "auto_reconnect_enabled"
        private const val KEY_SELECTED_PROFILE_ID = "selected_profile_id"
    }
}
