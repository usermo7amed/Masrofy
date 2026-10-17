package com.masrofy.app.ui.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "masrofy_preferences")

enum class AppLanguage(val tag: String) {
    ARABIC("ar"),
    ENGLISH("en");

    fun toLocale(): java.util.Locale = when (this) {
        ARABIC -> java.util.Locale.forLanguageTag("ar-EG")
        ENGLISH -> java.util.Locale.ENGLISH
    }

    companion object {
        fun fromTag(tag: String?): AppLanguage = if (tag == ENGLISH.tag) ENGLISH else ARABIC
    }
}

/**
 * مدير لغة التطبيق بالاعتماد على Jetpack DataStore 1.1.1 (Preferences).
 *
 * يوفر تدفقاً تفاعلياً StateFlow متوافقاً مع دورة الحياة وبدون قفل لخيط الواجهة (Main Thread).
 */
class AppLanguageManager(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
) {
    val language: StateFlow<AppLanguage> = context.dataStore.data
        .map { prefs ->
            AppLanguage.fromTag(prefs[KEY_LANGUAGE])
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = AppLanguage.ARABIC,
        )

    fun setLanguage(language: AppLanguage) {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[KEY_LANGUAGE] = language.tag
            }
        }
    }

    private companion object {
        val KEY_LANGUAGE = stringPreferencesKey("language")
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ARABIC }
val LocalAppLanguageManager = staticCompositionLocalOf<AppLanguageManager> { error("AppLanguageManager not provided") }

fun AppLanguage.isRtl(): Boolean = this == AppLanguage.ARABIC
