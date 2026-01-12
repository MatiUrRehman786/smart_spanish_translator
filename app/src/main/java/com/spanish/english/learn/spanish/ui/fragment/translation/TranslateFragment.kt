package com.spanish.english.learn.spanish.ui.fragment.translation

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.adapter.LanguageAdapter
import com.spanish.english.learn.spanish.databinding.DrawerBottomSheetDialogBinding
import com.spanish.english.learn.spanish.databinding.FragmentTranslateBinding
import com.spanish.english.learn.spanish.databinding.LanguageBottomSheetDialogBinding
import com.spanish.english.learn.spanish.databinding.PopupMenuBinding
import com.spanish.english.learn.spanish.dialog.ExitDialog
import com.spanish.english.learn.spanish.dialog.LoadingDialog
import com.spanish.english.learn.spanish.dialog.RateUsDialog
import com.spanish.english.learn.spanish.extMethod.ShowToastMessage
import com.spanish.english.learn.spanish.model.TranslatorLanguage
import com.spanish.english.learn.spanish.ui.ExpendedTextActivity
import com.spanish.english.learn.spanish.utils.AppDataStore
import com.spanish.english.learn.spanish.utils.AppLanguages
import com.spanish.english.learn.spanish.utils.Utility.copyTextFromTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class TranslateFragment : Fragment(), TextToSpeech.OnInitListener {
    private var binding: FragmentTranslateBinding? = null
    private var fromLang: TranslatorLanguage? = null
    private var toLang: TranslatorLanguage? = null
    private var isAutoTranslate: Boolean = false
    private var isAutoPlay: Boolean = false
    private val translationViewModel: TranslationViewModel by viewModels()
    private lateinit var loadingDialog: LoadingDialog
    private var textToSpeech: TextToSpeech? = null
    private lateinit var speechRecognizerLauncher: ActivityResultLauncher<Intent>
    @Inject
    lateinit var appDataStore: AppDataStore
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): ConstraintLayout? {
        binding = FragmentTranslateBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        speechRecognizerLauncher()
        setUp()
        setClickListener()
    }
    private fun setUp() {
        textToSpeech = TextToSpeech(requireContext(), this)
        loadingDialog = LoadingDialog(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            appDataStore.getFromLangDataStore.collect {
                fromLang = it
                binding?.fromLangNameTV?.text = fromLang?.langName
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            appDataStore.getToLangDataStore.collect {
                toLang = it
                binding?.toLangNameTV?.text = toLang?.langName
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            appDataStore.getIsAutoTranslate.collect {
                isAutoTranslate = it
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            appDataStore.getIsAutoPlayAudio.collect {
                isAutoPlay = it
            }
        }
    }
    private fun setClickListener() {
        binding?.apply {
            fromET.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val length = s?.length ?: 0
                    when {
                        length > 250 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            14f
                        )
                        length > 200 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            16f
                        )
                        length > 150 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            18f
                        )
                        length > 100 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            20f
                        )
                        else -> binding?.fromET?.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            toTV.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val length = s?.length ?: 0
                    when {
                        length > 250 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            14f
                        )

                        length > 200 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            16f
                        )

                        length > 150 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            18f
                        )

                        length > 100 -> binding?.fromET?.setTextSize(
                            TypedValue.COMPLEX_UNIT_SP,
                            20f
                        )

                        else -> binding?.fromET?.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            menuIV.setOnClickListener { anchor ->
                val popupBinding = PopupMenuBinding.inflate(layoutInflater)
                val popupView = popupBinding.root
                val popup = PopupWindow(
                    popupView,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    true
                )
                popup.isOutsideTouchable = true
                popup.elevation = 20f
                popupBinding.clearTV.text="Cancel"
                popupBinding.clearLL.setOnClickListener {
                    popup.dismiss()
                }

                if(isAutoTranslate){
                    popupBinding.autoTranslateIV.visibility=View.VISIBLE
                }
                if(isAutoPlay){
                    popupBinding.autoPlayIV.visibility=View.VISIBLE
                }

                popupBinding.autoTranslateLL.setOnClickListener {

                    if(isAutoTranslate){
                        lifecycleScope.launch {
                            appDataStore.saveIsAutoTranslate(false)
                        }
                    }else{
                        lifecycleScope.launch {
                            appDataStore.saveIsAutoTranslate(true)
                        }
                    }

                    popup.dismiss()
                }
                popupBinding.autoPlayLL.setOnClickListener {

                    if(isAutoPlay){
                        lifecycleScope.launch {
                            appDataStore.saveIsAutoPlayAudio(false)
                        }
                    }else{
                        lifecycleScope.launch {
                            appDataStore.saveIsAutoPlayAudio(true)
                        }
                    }

                    popup.dismiss()
                }
                val displayMetrics = resources.displayMetrics
                val screenWidth = displayMetrics.widthPixels
                val marginRight = 60
                popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
                val popupWidth = popupView.measuredWidth
                val x = screenWidth - popupWidth - marginRight
                val y = -anchor.height
                popup.showAtLocation(anchor, Gravity.TOP or Gravity.START, x, y)
            }
            drawerIV.setOnClickListener { anchor ->
                showRoundedBottomSheet()
            }
            fromLL.setOnClickListener { anchor ->
                showLanguageBottomSheet(true)
            }
            toLL.setOnClickListener { anchor ->
                showLanguageBottomSheet(false)
            }
            swapIV.setOnClickListener {
                swapIV.animate()
                    .rotationBy(360f)
                    .setDuration(300)
                    .start()
                lifecycleScope.launch {
                    val dummyV1 = fromLang
                    val dummyV2 = toLang
                    appDataStore.saveFromLangDataStore(dummyV2!!)
                    appDataStore.saveToLangDataStore(dummyV1!!)
                }
            }
            fromMic.setOnClickListener {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, fromLang!!.langCode)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to text")
                }
                try {
                    speechRecognizerLauncher.launch(intent)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            toPlay.setOnClickListener {
                if (toTV.text.toString().isNotEmpty())
                    speakOut(toTV.text.toString())
                else
                    requireContext().ShowToastMessage("Nothing to Show")
            }
            maximizeIV.setOnClickListener {
                if (toTV.text.toString().isNotEmpty()){
                    val intent = Intent(requireContext(), ExpendedTextActivity::class.java)
                    intent.putExtra("TEXT_DATA", toTV.text.toString())
                    startActivity(intent)
                }
                else
                    requireContext().ShowToastMessage("Nothing to Speak")
            }
            copyIV.setOnClickListener {
                if (toTV.text.toString().isNotEmpty())
                    copyTextFromTextView(requireContext(), toTV.text.toString())
                else
                    requireContext().ShowToastMessage("Nothing to Copy")
            }
            heartIV.setOnClickListener {
                val isSelected = (it.tag as? Boolean) ?: false
                it.tag = !isSelected
                heartIV.setImageResource(
                    if (!isSelected) R.drawable.heart_icon_filled
                    else R.drawable.heart_icon
                )
            }
            translateBtn.setOnClickListener {
              translateNow()
            }
        }
    }

    private fun translateNow(){

        if (binding?.fromET?.text.toString().isEmpty()) {
            requireContext().ShowToastMessage("Nothing to Translate")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            translationViewModel.translateText(
                binding?.fromET?.text.toString(),
                toLang!!.langCode,
                fromLang!!.langCode
            ).collect { state ->
                state.let {
                    when (state) {
                        is TranslationState.Error -> {
                            loadingDialog.hide()
                            Log.e("DEV TAG", "observeData: ${state.error}")
                            requireContext().ShowToastMessage("Something went wrong")
                        }
                        TranslationState.Loading -> {
                            loadingDialog.show()
                        }
                        is TranslationState.Success -> {
                            loadingDialog.hide()
                            Log.e("DEV TAG", "observeData: Success ${state.data}}")
                            val translatedText = state.data
                            binding?.toTV?.text = translatedText
                            if (isAutoPlay){
                                speakOut(translatedText)
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun speechRecognizerLauncher(){
        speechRecognizerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val resultList = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spokenText = resultList?.firstOrNull() ?: ""
                binding?.fromET?.setText(spokenText)
                if(isAutoTranslate){
                    translateNow()
                }
                //  Toast.makeText(requireContext(), spokenText, Toast.LENGTH_SHORT).show()
            } else {
                requireActivity().ShowToastMessage("Speech recognition failed")
            }
        }
    }

    private fun speakOut(textToSpeechText: String) {
        textToSpeech?.speak(textToSpeechText, TextToSpeech.QUEUE_FLUSH, null, "")
    }


    private fun showRoundedBottomSheet() {
        val dialog = BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialog)
        val binding = DrawerBottomSheetDialogBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.window?.setDimAmount(0.5f)
        val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        sheet?.apply {
            background = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.top_rounded_bg_white
            )
            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        }
        binding.rateUsTV.setOnClickListener {
            RateUsDialog().apply {
                setOnRateCallback { stars ->
                }
            }.show(parentFragmentManager, "RateUsDialog")
            dialog.dismiss()
        }
        binding.exitTV.setOnClickListener {
            ExitDialog().apply {
                setActionCallback { isExit ->
                    if (isExit) {
                        requireActivity().finish()
                    }
                }
            }.show(parentFragmentManager, "ExitDialog")
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showLanguageBottomSheet(isFromLang: Boolean) {
        var name=""
        if(isFromLang){
            name=fromLang!!.langName
        }else{

            name=toLang!!.langName
        }
        val dialog = BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialog)
        val binding = LanguageBottomSheetDialogBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.window?.setDimAmount(0.5f)
        val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        sheet?.apply {
            background = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.top_rounded_bg_white
            )
            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        }
        val recycler = binding.langRecycler
        recycler.layoutManager = LinearLayoutManager(requireContext())
        val adapter = LanguageAdapter(name,AppLanguages.langNamesForSimple) { selected ->
            lifecycleScope.launch {
                if (isFromLang)
                    appDataStore.saveFromLangDataStore(selected)
                else
                    appDataStore.saveToLangDataStore(selected)
            }
            dialog.dismiss()
        }
        recycler.adapter = adapter
        binding.searchLang.addTextChangedListener {
            adapter.filter(it.toString())
        }
        dialog.show()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "The Language not supported!")
            } else {
                // btnSpeak!!.isEnabled = true
            }
        }
    }

    override fun onPause() {
        super.onPause()
        textToSpeech?.stop()
    }

}