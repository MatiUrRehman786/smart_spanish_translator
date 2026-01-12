package com.spanish.english.learn.spanish.utils

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object AppConstants {
    var IS_Ad_SHOWING = true
    const val SMART_SPANISH_DATASTORE = "SMART_SPANISH_DATASTORE"
    val FROM_LANG_KEY = stringPreferencesKey("FROM_LANG_KEY")
    val TO_LANG_KEY = stringPreferencesKey("TO_LANG_KEY")
    val AUTO_PLAY = booleanPreferencesKey("AUTO_PLAY")
    val AUTO_TRANSLATE = booleanPreferencesKey("AUTO_TRANSLATE")

}