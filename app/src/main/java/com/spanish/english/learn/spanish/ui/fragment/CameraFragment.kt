package com.spanish.english.learn.spanish.ui.fragment

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.exifinterface.media.ExifInterface
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.adapter.LanguageAdapter
import com.spanish.english.learn.spanish.databinding.FragmentCameraBinding
import com.spanish.english.learn.spanish.databinding.ImageTranslationBottomSheetDialogBinding
import com.spanish.english.learn.spanish.databinding.LanguageBottomSheetDialogBinding
import com.spanish.english.learn.spanish.dialog.LoadingDialog
import com.spanish.english.learn.spanish.extMethod.ShowToastMessage
import com.spanish.english.learn.spanish.model.TranslatorLanguage
import com.spanish.english.learn.spanish.ui.ExpendedTextActivity
import com.spanish.english.learn.spanish.ui.fragment.translation.TranslationState
import com.spanish.english.learn.spanish.ui.fragment.translation.TranslationViewModel
import com.spanish.english.learn.spanish.utils.AppDataStore
import com.spanish.english.learn.spanish.utils.AppLanguages
import com.spanish.english.learn.spanish.utils.Utility.copyTextFromTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import javax.inject.Inject
import kotlin.math.min

@AndroidEntryPoint
class CameraFragment : Fragment(), TextToSpeech.OnInitListener {
    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!
    private lateinit var imageCapture: ImageCapture
    private var cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    private var capturedBitmap: Bitmap? = null
    private var flashMode = ImageCapture.FLASH_MODE_OFF
    private var cameraControl: CameraControl? = null

    private var fromLang: TranslatorLanguage? = null
    private var toLang: TranslatorLanguage? = null
    private val translationViewModel: TranslationViewModel by viewModels()
    private lateinit var loadingDialog: LoadingDialog
    private var textToSpeech: TextToSpeech? = null
    @Inject
    lateinit var appDataStore: AppDataStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (hasPermission()) startCamera()
        else requestPermission.launch(Manifest.permission.CAMERA)
        setUp()
        setListener()
    }

    private fun setListener() {
        binding.btnCapture.setOnClickListener { takePhoto() }
        binding.btnSwitch.setOnClickListener { switchCamera() }
        binding.btnFlash.setOnClickListener {
            flashMode = when (flashMode) {
                ImageCapture.FLASH_MODE_OFF -> {
                    binding.btnFlash.setImageResource(R.drawable.flash_icon_on)
                    ImageCapture.FLASH_MODE_ON
                }
                ImageCapture.FLASH_MODE_ON -> {
                    binding.btnFlash.setImageResource(R.drawable.flash_icon_on)
                    ImageCapture.FLASH_MODE_AUTO
                }
                ImageCapture.FLASH_MODE_AUTO -> {
                    binding.btnFlash.setImageResource(R.drawable.flash_icon_off)
                    ImageCapture.FLASH_MODE_OFF
                }
                else -> ImageCapture.FLASH_MODE_OFF
            }

            imageCapture.flashMode = flashMode
        }
        binding.btnGallery.setOnClickListener { galleryLauncher.launch("image/*") }

        binding.fromLL.setOnClickListener { anchor ->
            showLanguageBottomSheet(true)
        }
        binding.toLL.setOnClickListener { anchor ->
            showLanguageBottomSheet(false)
        }
        binding.swapIV.setOnClickListener {
            binding.swapIV.animate()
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
        recycler.adapter = adapter;
        binding.searchLang.addTextChangedListener {
            adapter.filter(it.toString())
        }
        dialog.show()
    }
    private fun setUp() {
        textToSpeech = TextToSpeech(requireContext(), this)
        loadingDialog = LoadingDialog(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            appDataStore.getFromLangDataStore.collect {
                fromLang = it
                binding.fromLangNameTV.text = fromLang?.langName
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            appDataStore.getToLangDataStore.collect {
                toLang = it
                binding.toLangNameTV.text = toLang?.langName
            }
        }
    }
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bitmap: Bitmap = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(requireContext().contentResolver, it)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    // Modern alternative for older devices
                    requireContext().contentResolver.openInputStream(it)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    } ?: return@let
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return@let
            }

            detectTextFromBitmap(bitmap)
        }
    }


    private fun hasPermission() =
        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) startCamera()
        }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(requireContext())
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(ImageCapture.FLASH_MODE_OFF) // default OFF
                .build()
            provider.unbindAll()
            provider.bindToLifecycle(
                viewLifecycleOwner,
                cameraSelector,
                preview,
                imageCapture,
            ).also { camera ->
                cameraControl = camera.cameraControl
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun switchCamera() {
        cameraSelector =
            if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                CameraSelector.DEFAULT_FRONT_CAMERA
            else CameraSelector.DEFAULT_BACK_CAMERA
        startCamera()
    }

    private fun takePhoto() {
        val file = File(requireContext().cacheDir, "temp.jpg")
        val options = ImageCapture.OutputFileOptions.Builder(file).build()
        imageCapture.takePicture(
            options,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    capturedBitmap = fixRotation(bitmap, file.absolutePath)
                    capturedBitmap = cropSquare(capturedBitmap!!)
                    capturedBitmap?.let {
                        detectTextFromBitmap(it)
                    }
                }
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CameraX", "Capture error", exc)
                }
            }
        )
    }


    private fun showRoundedBottomSheet(detectedText: String, bitmap: Bitmap) {
        var translatedText=""
        var isActualText=true

        val dialog = BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialog)
        val binding = ImageTranslationBottomSheetDialogBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.window?.setDimAmount(0.5f)
        val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        sheet?.apply {
            background = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.top_rounded_bg_white
            )
            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
            val behavior = BottomSheetBehavior.from(sheet)
            behavior.isDraggable = false
            behavior.isFitToContents = true
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
        }
        val shapeDrawable = MaterialShapeDrawable().apply {
            shapeAppearanceModel = ShapeAppearanceModel.builder()
                .setAllCornerSizes(50f)
                .build()
        }
        binding.captureIV.background = shapeDrawable
        binding.captureIV.clipToOutline = true
        binding.textTV.text = detectedText
        binding.captureIV.setImageBitmap(bitmap)
        binding.btnRetake.setOnClickListener { dialog.dismiss() }
        binding.swapIV.setOnClickListener {
            binding.swapIV.animate()
                .rotationBy(360f)
                .setDuration(300)
                .start()
            if(isActualText){
                binding.textTV.text = translatedText
                binding.titleDesTV.text="Translated Text"
                isActualText=false
            }else{
                binding.textTV.text = detectedText
                binding.titleDesTV.text="Actual Text"
                isActualText=true
            }
        }
        binding.playIV.setOnClickListener {
            if (binding.textTV.text.toString().isNotEmpty())
                speakOut(binding.textTV.text.toString())
            else
                requireContext().ShowToastMessage("Nothing to Show")
        }
        binding.maximizeIV.setOnClickListener {
            if (binding.textTV.text.toString().isNotEmpty()){
                val intent = Intent(requireContext(), ExpendedTextActivity::class.java)
                intent.putExtra("TEXT_DATA", binding.textTV.text.toString())
                startActivity(intent)
            }
            else
                requireContext().ShowToastMessage("Nothing to Speak")

        }
        binding.copyIV.setOnClickListener {
            if (binding.textTV.text.toString().isNotEmpty())
                copyTextFromTextView(requireContext(), binding.textTV.text.toString())
            else
                requireContext().ShowToastMessage("Nothing to Copy")
        }

        if (detectedText.isNotEmpty()) {
        viewLifecycleOwner.lifecycleScope.launch {
            translationViewModel.translateText(
                detectedText,
                toLang!!.langCode,
                fromLang!!.langCode
            ).collect { state ->
                state.let {
                    when (state) {
                        is TranslationState.Error -> {
                            binding.lottieTV.visibility= View.GONE
                            Log.e("DEV TAG", "observeData: ${state.error}")
                            requireContext().ShowToastMessage("Something went wrong")
                        }
                        TranslationState.Loading -> {
                            binding.lottieTV.visibility= View.VISIBLE
                            loadingDialog.show()
                        }
                        is TranslationState.Success -> {
                            binding.lottieTV.visibility= View.GONE
                            loadingDialog.hide()
                            Log.e("DEV TAG", "observeData: Success ${state.data}}")
                            translatedText = state.data

                        }
                        else -> {}
                    }
                }
            }
        }

        }

        dialog.setOnDismissListener {
            textToSpeech?.stop()
        }
        dialog.show()

    }

    private fun speakOut(textToSpeechText: String) {
        textToSpeech?.speak(textToSpeechText, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    private fun fixRotation(bitmap: Bitmap, path: String): Bitmap {
        val exif = ExifInterface(path)
        val rotation = when (
            exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }

        val matrix = Matrix()
        matrix.postRotate(rotation.toFloat())
        return Bitmap.createBitmap(
            bitmap, 0, 0,
            bitmap.width, bitmap.height,
            matrix, true
        )
    }


    private fun cropSquare(bitmap: Bitmap): Bitmap {
        val size = min(bitmap.width, bitmap.height)
        val x = (bitmap.width - size) / 2
        val y = (bitmap.height - size) / 2
        return Bitmap.createBitmap(bitmap, x, y, size, size)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun detectTextFromBitmap(bitmap: Bitmap) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val detectedText = visionText.text
//                Toast.makeText(requireContext(), detectedText, Toast.LENGTH_LONG).show()
                showRoundedBottomSheet(detectedText, bitmap)
            }
            .addOnFailureListener {
            }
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

