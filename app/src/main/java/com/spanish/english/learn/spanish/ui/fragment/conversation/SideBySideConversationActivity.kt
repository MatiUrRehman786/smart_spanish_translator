package com.spanish.english.learn.spanish.ui.fragment.conversation

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.adapter.LanguageAdapter
import com.spanish.english.learn.spanish.databinding.ActivityMainBinding
import com.spanish.english.learn.spanish.databinding.ActivitySideBySideConversationBinding
import com.spanish.english.learn.spanish.databinding.LanguageBottomSheetDialogBinding
import com.spanish.english.learn.spanish.databinding.LanguageBottomSheetDialogReverseBinding
import com.spanish.english.learn.spanish.databinding.PopupMenuBinding
import com.spanish.english.learn.spanish.databinding.PopupViewOptionBinding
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
import kotlin.getValue


@AndroidEntryPoint
class SideBySideConversationActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySideBySideConversationBinding
    private lateinit var speechRecognizerLauncher: ActivityResultLauncher<Intent>
    private lateinit var chatViewModel: ChatViewModel
    private val translationViewModel: TranslationViewModel by viewModels()
    private var fromLang: TranslatorLanguage? = null
    private var toLang: TranslatorLanguage? = null
    private var isFrom: Boolean = true
    @Inject
    lateinit var appDataStore: AppDataStore
    private lateinit var loadingDialog: LoadingDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivitySideBySideConversationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUp()
        speechRecognizerLauncher()
        setClickListener()
        loadChat()

    }


    private fun setUp() {
        loadingDialog = LoadingDialog(this@SideBySideConversationActivity)
        lifecycleScope.launch {
            appDataStore.getFromLangDataStore.collect {
                fromLang = it
                binding.fromLangNameTV?.text = fromLang?.langName
            }
        }
        lifecycleScope.launch {
            appDataStore.getToLangDataStore.collect {
                toLang = it
                binding.toLangNameTV?.text = toLang?.langName
            }
        }
    }

    private fun loadChat() {

        chatViewModel = ViewModelProvider(this)[ChatViewModel::class.java]

        val fromAdapter = ChatAdapter()
        val toAdapter = ChatAdapter()

        val fromLayoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }

        val toLayoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }

        binding.fromRecycler.apply {
            layoutManager = fromLayoutManager
            adapter = fromAdapter
            itemAnimator = null
        }

        binding.toRecycler.apply {
            layoutManager = toLayoutManager
            adapter = toAdapter
            itemAnimator = null
        }

        chatViewModel.chatList.observe(this@SideBySideConversationActivity) { list ->

            if (list.isNotEmpty()) {

                val fromList = list.filter { it.isFrom }
                val toList = list.filter { !it.isFrom }

                if (fromList.isNotEmpty()) {
                    binding.fromNoDataLL.visibility = View.GONE
                }else {
                    binding.fromNoDataLL.visibility = View.VISIBLE
                }

                if (toList.isNotEmpty()) {
                    binding.toNoDataLL.visibility = View.GONE
                }else {
                    binding.toNoDataLL.visibility = View.VISIBLE
                }


                fromAdapter.submitList(fromList)
                toAdapter.submitList(toList)

                binding.fromRecycler.smoothScrollToPosition(
                    (fromList.size - 1).coerceAtLeast(0)
                )

                binding.toRecycler.smoothScrollToPosition(
                    (toList.size - 1).coerceAtLeast(0)
                )

            } else {
                binding.fromNoDataLL.visibility = View.VISIBLE
                binding.toNoDataLL.visibility = View.VISIBLE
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
                ShowToastMessage("Speech recognition failed")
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
                    Toast.makeText(this@SideBySideConversationActivity, "Error: ${e.message}", Toast.LENGTH_SHORT)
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
                    Toast.makeText(this@SideBySideConversationActivity, "Error: ${e.message}", Toast.LENGTH_SHORT)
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
//            menuIV.setOnClickListener { anchor ->
//                showMenu(anchor)
//            }
//            viewIV.setOnClickListener { anchor ->
//                showViewOption(anchor)
//            }
            fromLangNameTV.setOnClickListener {
                showLanguageBottomSheet(true)
            }
            toLangNameTV.setOnClickListener {
                showLanguageBottomSheetTo(false)
            }
            crossIV.setOnClickListener {
                finish()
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

//                popupBinding.option1.setOnClickListener {
//                    popup.dismiss()
//                }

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
            startActivity(Intent(this@SideBySideConversationActivity, SideBySideConversationActivity::class.java))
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
        val dialog = BottomSheetDialog(this@SideBySideConversationActivity, R.style.CustomBottomSheetDialog)
        val binding = LanguageBottomSheetDialogBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.window?.setDimAmount(0.5f)

        val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        sheet?.apply {
            background = ContextCompat.getDrawable(
                this@SideBySideConversationActivity,
                R.drawable.top_rounded_bg_white
            )
            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        }
        val recycler = binding.langRecycler
        recycler.layoutManager = LinearLayoutManager(this@SideBySideConversationActivity)
        val adapter = LanguageAdapter(fromLang!!.langName,AppLanguages.langNamesForSimple) { selected ->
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

    private fun showLanguageBottomSheetTo(isFromLang: Boolean) {
        val dialog = Dialog(this)
        val binding = LanguageBottomSheetDialogReverseBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)

        // Make dialog full screen width
        dialog.window?.setBackgroundDrawableResource(R.drawable.bottom_rounded_bg_white)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog.window?.decorView?.setPadding(0, 0, 0, 0)

        // Slide from top animation
        dialog.window?.attributes?.windowAnimations = R.style.DialogSlideFromTop

        // Optional: dim background like BottomSheet
        dialog.window?.setDimAmount(0.5f)

        // Setup RecyclerView
        val recycler = binding.langRecycler
        recycler.layoutManager = LinearLayoutManager(this)
        val adapter = LanguageAdapter(toLang!!.langName,AppLanguages.langNamesForSimple) { selected ->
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

        // Show dialog
        dialog.show()
    }



    private fun translateAndAdToDB(value: String) {

        var from = fromLang
        var to = toLang

        if (!isFrom) {
            from = toLang
            to = fromLang
        }

        lifecycleScope.launch {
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
                            this@SideBySideConversationActivity.ShowToastMessage("Something went wrong")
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