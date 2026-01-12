package com.spanish.english.learn.spanish.ui.fragment.translation
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TranslationViewModel @Inject constructor(private val translationRepository: TranslationRepository) : ViewModel() {

    private val _translationResult2 = MutableStateFlow<TranslationState<String>>(TranslationState.Loading)
    val translationResult: StateFlow<TranslationState<String>?> = _translationResult2

    fun translateText(text: String, toLanguage: String, fromLanguage: String) : StateFlow<TranslationState<String>> {

         val translationResult = MutableStateFlow<TranslationState<String>>(TranslationState.Loading)

            viewModelScope.launch {
                translationRepository.frenchTranslatorTranslateText(text, toLanguage, fromLanguage)
                    .catch { e ->
                        translationResult.emit(TranslationState.Error(e.message ?: "Unknown error"))
                    }
                    .collect { result ->
                        Log.e("DEV TAG", "translateText: TranslationViewModel $result")
                        translationResult.emit(result)
                    }
            }

        return translationResult
    }

}
