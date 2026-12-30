package com.HeheJuice.OneTune.app

import android.content.Context
import android.content.pm.PackageManager
import java.security.MessageDigest

object SignatureGuard {
    const val PREFS_NAME = "app_prefs"
    const val KEY_WELCOME_LAUNCHED = "welcome_launched"
    const val KEY_WELCOME_VERSION = "welcome_version"
    const val KEY_WELCOME_SIGNATURE = "welcome_signature_sha256"

    const val EXPECTED_SIGNATURE_SHA256 =
        "bbd053c0a67dbfc7938a3086d13325bfa212d550d6e6cbf39e48edf6b52bfc0d"

    fun getAppVersionName(context: Context): String = try {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0L)
        )
        info.versionName ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }

    fun getCurrentSignatureSha256(context: Context): String? {
        return try {
            val pi = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
            val cert = pi.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray() ?: return null
            val digest = MessageDigest.getInstance("SHA-256").digest(cert)
            digest.joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun isOfficialSignature(context: Context): Boolean {
        val current = getCurrentSignatureSha256(context) ?: return false
        return current.equals(EXPECTED_SIGNATURE_SHA256, ignoreCase = true)
    }

    fun verifyOnAppLaunch(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val launched = prefs.getBoolean(KEY_WELCOME_LAUNCHED, false)
        if (!launched) return false

        val savedSig = prefs.getString(KEY_WELCOME_SIGNATURE, null)
        val currentSig = getCurrentSignatureSha256(context)

        val matchesSaved = !savedSig.isNullOrBlank() &&
            currentSig != null &&
            savedSig.equals(currentSig, ignoreCase = true)

        if (!matchesSaved) {
            prefs.edit()
                .putBoolean(KEY_WELCOME_LAUNCHED, false)
                .remove(KEY_WELCOME_SIGNATURE)
                .apply()
            return false
        }
        return true
    }

    fun saveWelcomePassed(context: Context) {
        val sig = getCurrentSignatureSha256(context)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_WELCOME_LAUNCHED, true)
            .putString(KEY_WELCOME_VERSION, getAppVersionName(context))
            .apply {
                if (sig != null) putString(KEY_WELCOME_SIGNATURE, sig)
                else remove(KEY_WELCOME_SIGNATURE)
            }
            .apply()
    }

    fun isWelcomeValidForCurrentVersion(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_WELCOME_LAUNCHED, false)) return false
        val savedSig = prefs.getString(KEY_WELCOME_SIGNATURE, null)
        val currentSig = getCurrentSignatureSha256(context)
        if (savedSig.isNullOrBlank() || currentSig == null || !savedSig.equals(currentSig, ignoreCase = true)) {
            return false
        }
        return prefs.getString(KEY_WELCOME_VERSION, null) == getAppVersionName(context)
    }
}
