package com.spanish.english.learn.spanish.ui.fragment.translation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import kotlin.also
import kotlin.ranges.until
import kotlin.text.isNotEmpty
import kotlin.text.isNullOrEmpty

class TranslationRepository @Inject constructor() {

    private val formatCS = "UTF-8"

   suspend fun frenchTranslatorTranslateText(text: String, toLanguage: String, fromLanguage: String): Flow<TranslationState<String>> {
        return flow {
         // emit(TranslationState.Loading)
            try {
                val inputTextValue = URLEncoder.encode(text, "UTF-8")
                val inputToLangValue = URLEncoder.encode(toLanguage, "UTF-8")
                val inputFromLangValue = URLEncoder.encode(fromLanguage, "UTF-8")
                val data = frenchTranslatorFetchTranslationFromAPI(inputTextValue, inputToLangValue, inputFromLangValue)
                val translation = frenchTranslatorParseTranslationData(data)
                if (translation.isNotEmpty()) {
                    emit(TranslationState.Success(translation))
                } else {
                    emit(TranslationState.Error("No translation found"))
                }
            } catch (e: Exception) {
                emit(TranslationState.Error(e.localizedMessage ?: "Unknown error"))
            }

        }.flowOn(Dispatchers.IO)
    }


    private fun frenchTranslatorFetchTranslationFromAPI(
        text: String,
        toLang: String,
        fromLang: String
    ): String {
        val url = "https://translate.google.com/translate_a/single?&client=gtx&sl=$fromLang&tl=$toLang&q=$text&dt=t"
        return frenchTranslatorGetJunctionTextHTTP(url)
    }

    private fun frenchTranslatorParseTranslationData(dataValue: String): String {
        val jsonArray = JSONArray(dataValue).getJSONArray(0)
        val stringBuilder = kotlin.text.StringBuilder()
        for (i in 0 until jsonArray.length()) {
            val translatedText = jsonArray.getJSONArray(i).getString(0)
            if (!translatedText.isNullOrEmpty() && translatedText != "null") {
                stringBuilder.append(translatedText)
            }
        }
        return stringBuilder.toString()
    }

    private fun frenchTranslatorGetJunctionTextHTTP(linkUrl: String): String {
        val resultBuilder = kotlin.text.StringBuilder()
        var junction: HttpURLConnection? = null

        try {
            junction = URL(linkUrl).openConnection() as HttpURLConnection
            junction.setRequestProperty("Accept-Charset", formatCS)
            junction.addRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1; .NET CLR 1.1.4322; .NET CLR 2.0.50727; .NET CLR 3.0.04506.30)")

            val `in` = BufferedReader(InputStreamReader(junction.inputStream, formatCS))
            var inputString: String?

            while (`in`.readLine().also { inputString = it } != null) {
                resultBuilder.append(inputString)
            }

            `in`.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            junction?.disconnect()
        }

        return resultBuilder.toString()
    }
}
