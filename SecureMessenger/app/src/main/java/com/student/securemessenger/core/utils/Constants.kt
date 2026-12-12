package com.student.securemessenger.core.utils

/**
 * 🔧 Constants - Shared static values
 */
object Constants {

    // ==================== KEYSTORE ====================
    const val KEYSTORE_ALIAS = "SecureMessengerKey"
    const val ANDROID_KEYSTORE = "AndroidKeyStore"

    // ==================== FIREBASE COLLECTIONS ====================
    const val COLLECTION_USERS = "users"
    const val COLLECTION_CHATS = "chats"
    const val COLLECTION_MESSAGES = "messages"

    // ==================== INTENT EXTRAS ====================
    const val EXTRA_CHAT_ID = "extra_chat_id"
    const val EXTRA_USER_ID = "extra_user_id"
    const val EXTRA_USER_NAME = "extra_user_name"

    // ==================== SHARED PREFERENCES ====================
    const val PREF_FILE_NAME = "secure_messenger_prefs"
    const val PREF_USER_NAME = "pref_user_name"
    const val PREF_USER_EMAIL = "pref_user_email"
    const val PREF_USER_AVATAR = "pref_user_avatar"
    const val PREF_IS_LOGGED_IN = "pref_is_logged_in"

    // ==================== ENCRYPTION ====================
    const val AES_MODE = "AES/GCM/NoPadding"
    const val AES_KEY_SIZE = 256
    const val GCM_IV_LENGTH = 12
    const val GCM_TAG_LENGTH = 128

    // ==================== ROOT DETECTION ====================
    val ROOT_PATHS = arrayOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su",
        "/su/bin/su"
    )

    val ROOT_PACKAGES = arrayOf(
        "com.topjohnwu.magisk",
        "com.koushikdutta.superuser",
        "com.noshufou.android.su",
        "eu.chainfire.supersu",
        "com.thirdparty.superuser"
    )
}