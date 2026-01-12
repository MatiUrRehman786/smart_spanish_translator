package com.spanish.english.learn.spanish.model

data class TranslatorLanguage(
    val langName: String,
    val langNameTranslation: String,
    val langCode: String,
    val langSpeechSupported: String,
    val langPosition: Int,
    val langFlag: Int,
    var langIsChecked: Boolean,
)
