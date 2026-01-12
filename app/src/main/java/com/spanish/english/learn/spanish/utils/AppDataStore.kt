package com.spanish.english.learn.spanish.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.model.TranslatorLanguage
import com.spanish.english.learn.spanish.utils.AppConstants.AUTO_PLAY
import com.spanish.english.learn.spanish.utils.AppConstants.AUTO_TRANSLATE
import com.spanish.english.learn.spanish.utils.AppConstants.FROM_LANG_KEY
import com.spanish.english.learn.spanish.utils.AppConstants.SMART_SPANISH_DATASTORE
import com.spanish.english.learn.spanish.utils.AppConstants.TO_LANG_KEY
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val Context.dataStore by preferencesDataStore(SMART_SPANISH_DATASTORE)

class AppDataStore(private var context: Context) {

    suspend fun saveFromLangDataStore(value: TranslatorLanguage) {
        val json = Gson().toJson(value)
        context.dataStore.edit { preferences ->
            preferences[FROM_LANG_KEY] = json
        }
    }


    val getFromLangDataStore: Flow<TranslatorLanguage> =
        context.dataStore.data.map { preferences ->
            preferences[FROM_LANG_KEY]?.let { json ->
                Gson().fromJson(json, TranslatorLanguage::class.java)
            } ?: TranslatorLanguage(
                "English",
                "",
                "en",
                "en-US",
                21,
                R.drawable.lang_en_flag,
                false
            )
        }

    suspend fun saveToLangDataStore(value: TranslatorLanguage) {
        val json = Gson().toJson(value)
        context.dataStore.edit { preferences ->
            preferences[TO_LANG_KEY] = json
        }
    }


    val getToLangDataStore: Flow<TranslatorLanguage> =
        context.dataStore.data.map { preferences ->
            preferences[TO_LANG_KEY]?.let { json ->
                Gson().fromJson(json, TranslatorLanguage::class.java)
            } ?: TranslatorLanguage(
                "Spanish ",
                "(Española)",
                "es",
                "es-ES",
                88,
                R.drawable.lang_es_flag,
                false
            )
        }

    suspend fun saveIsAutoPlayAudio(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_PLAY] = value

        }
    }

    val getIsAutoPlayAudio: Flow<Boolean> = context.dataStore.data.map { preferences ->
        (preferences[AUTO_PLAY] ?: false)
    }

    suspend fun saveIsAutoTranslate(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_TRANSLATE] = value

        }
    }

    val getIsAutoTranslate: Flow<Boolean> = context.dataStore.data.map { preferences ->
        (preferences[AUTO_TRANSLATE] ?: false)
    }

//    suspend fun saveIsPlayBackSpeedOn(value: Boolean) {
//        context.dataStore.edit { preferences ->
//            preferences[PLAYBACK_SPEED_SWITCH_STATE] = value
//
//        }
//    }
//
//    val getIsPlayBackSpeedOn: Flow<Boolean> = context.dataStore.data.map { preferences ->
//        (preferences[PLAYBACK_SPEED_SWITCH_STATE] ?: false)
//    }
//
//    suspend fun saveValeForShowingOnBoarding(value: Boolean) {
//        context.dataStore.edit { preferences ->
//            preferences[IS_NAVIGATE_TO_ON_BOARDINGS] = value
//
//        }
//    }
//
//    val getValeForShowingOnBoarding: Flow<Boolean> = context.dataStore.data.map { preferences ->
//        (preferences[IS_NAVIGATE_TO_ON_BOARDINGS] ?: true)
//    }

}