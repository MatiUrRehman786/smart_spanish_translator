package com.spanish.english.learn.spanish.ui.fragment.conversation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.util.Log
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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.adapter.LanguageAdapter
import com.spanish.english.learn.spanish.databinding.FragmentConversationBinding
import com.spanish.english.learn.spanish.databinding.LanguageBottomSheetDialogBinding
import com.spanish.english.learn.spanish.databinding.PopupMenuBinding
import com.spanish.english.learn.spanish.databinding.PopupViewOptionBinding
import com.spanish.english.learn.spanish.dialog.DeleteConversationDialog
import com.spanish.english.learn.spanish.dialog.ExitDialog
import com.spanish.english.learn.spanish.dialog.LoadingDialog
import com.spanish.english.learn.spanish.extMethod.ShowToastMessage
import com.spanish.english.learn.spanish.model.TranslatorLanguage
import com.spanish.english.learn.spanish.ui.fragment.translation.TranslationState
import com.spanish.english.learn.spanish.ui.fragment.translation.TranslationViewModel
import com.spanish.english.learn.spanish.utils.AppDataStore
import com.spanish.english.learn.spanish.utils.AppLanguages
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ConversationFragment : Fragment() {

    private var binding: FragmentConversationBinding? = null
    private lateinit var speechRecognizerLauncher: ActivityResultLauncher<Intent>
    private lateinit var chatViewModel: ChatViewModel
    private val translationViewModel: TranslationViewModel by viewModels()
    private var fromLang: TranslatorLanguage? = null
    private var toLang: TranslatorLanguage? = null
    private var isFrom: Boolean = true
    private var isAutoPlay: Boolean = false

    @Inject
    lateinit var appDataStore: AppDataStore
    private lateinit var loadingDialog: LoadingDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): ConstraintLayout? {
        binding = FragmentConversationBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUp()
        speechRecognizerLauncher()
        setClickListener()
        loadChat()
    }

    private fun setUp() {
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
            appDataStore.getIsAutoPlayAudio.collect {
                isAutoPlay = it
            }
        }
    }

    private fun loadChat() {
        chatViewModel = ViewModelProvider(this)[ChatViewModel::class.java]

        val chatAdapter = ChatAdapter()

        val layoutManager = LinearLayoutManager(requireContext())
        layoutManager.stackFromEnd = true

        binding?.chatRecycler?.apply {
            this.layoutManager = layoutManager
            adapter = chatAdapter
            setHasFixedSize(true)
            itemAnimator = null
        }

        chatViewModel.chatList.observe(viewLifecycleOwner) { list ->
            chatAdapter.submitList(list)
            if (list.isNotEmpty()) {
                binding?.chatRecycler?.visibility = View.VISIBLE
                binding?.noDataLL?.visibility = View.GONE
                binding?.chatRecycler?.smoothScrollToPosition(list.size - 1)
            } else {

                binding?.chatRecycler?.visibility = View.GONE
                binding?.noDataLL?.visibility = View.VISIBLE
            }
        }
    }

    private fun speechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val resultList = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spokenText = resultList?.firstOrNull() ?: ""
//                binding?.fromET?.setText(spokenText)
                //  Toast.makeText(requireContext(), spokenText, Toast.LENGTH_SHORT).show()
                if (!spokenText.isEmpty()) {
                    translateAndAdToDB(spokenText)
                }
            } else {
                requireActivity().ShowToastMessage("Speech recognition failed")
            }
        }
    }

    private fun setClickListener() {
        binding?.apply {
            fromMic.setOnClickListener {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, fromLang!!.langCode)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to text")
                }
                try {
                    isFrom = true
                    speechRecognizerLauncher.launch(intent)

                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                }
            }
            toMic.setOnClickListener {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, toLang!!.langCode)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to text")
                }
                try {
                    isFrom = false
                    speechRecognizerLauncher.launch(intent)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                }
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
            menuIV.setOnClickListener { anchor ->
                showMenu(anchor)
            }
            viewIV.setOnClickListener { anchor ->
                showViewOption(anchor)
            }
            fromLangNameTV.setOnClickListener {
                showLanguageBottomSheet(true)
            }
            toLangNameTV.setOnClickListener {
                showLanguageBottomSheet(false)
            }
        }
    }

    private fun showMenu(anchor: View) {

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

        popupBinding.autoTranslateLL.visibility=View.GONE


        if(isAutoPlay){
            popupBinding.autoPlayIV.visibility=View.VISIBLE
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
        popupBinding.clearLL.setOnClickListener {
            DeleteConversationDialog().apply {
                setActionCallback { isExit ->
                    if (isExit) {
                        chatViewModel.clearAllChats()
                    }
                }
            }.show(parentFragmentManager, "DeleteDialog")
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

    private fun showViewOption(anchor: View) {

        val popupBinding = PopupViewOptionBinding.inflate(layoutInflater)
        val popupView = popupBinding.root

        val popup = PopupWindow(
            popupView,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        )

        popup.isOutsideTouchable = true
        popup.elevation = 20f

        popupBinding.faceToFaceLL.setOnClickListener {
            popup.dismiss()
            startActivity(Intent(context, SideBySideConversationActivity::class.java))
        }

        val anchorLocation = IntArray(2)
        anchor.getLocationOnScreen(anchorLocation)

        popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val popupWidth = popupView.measuredWidth

        val screenMargin = 40

        var x = anchorLocation[0] - popupWidth - 20
        if (x < screenMargin) x = screenMargin
        val y = anchorLocation[1]

        popup.showAtLocation(anchor, Gravity.TOP or Gravity.START, x, y)

    }


    private fun showLanguageBottomSheet(isFromLang: Boolean) {
        val name = if(isFromLang){
            fromLang!!.langName
        }else{
            toLang!!.langName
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

    private fun translateAndAdToDB(value: String) {

        var from = fromLang
        var to = toLang

        if (!isFrom) {
            from = toLang
            to = fromLang
        }

        viewLifecycleOwner.lifecycleScope.launch {
            translationViewModel.translateText(
                value,
                to!!.langCode,
                from!!.langCode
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
                            chatViewModel.insertChat(
                                fromText = value,
                                toText = translatedText,
                                fromIndex = from.langPosition,
                                toIndex = to.langPosition,
                                isFrom = isFrom
                            )
                        }

                        else -> {}
                    }
                }
            }
        }
    }
}