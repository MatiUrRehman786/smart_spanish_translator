package com.spanish.english.learn.spanish.ui.fragment.translation

sealed class TranslationState<out T>  {
    data object Loading : TranslationState<Nothing>()
    data object Empty : TranslationState<Nothing>()
    data class Success<out T>(val data : T) : TranslationState<T>()
    data class Error(val error: String) : TranslationState<Nothing>()
}