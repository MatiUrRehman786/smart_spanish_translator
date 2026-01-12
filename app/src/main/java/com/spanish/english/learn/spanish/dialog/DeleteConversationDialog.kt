package com.spanish.english.learn.spanish.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.DialogFragment
import com.spanish.english.learn.spanish.databinding.ClearConversationDialogBinding
class DeleteConversationDialog : DialogFragment() {

    private var _binding: ClearConversationDialogBinding? = null
    private val binding get() = _binding!!

    private var callback: ((Boolean) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        _binding = ClearConversationDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClicks()
    }



    private fun setupClicks() = with(binding) {
        noBtn.setOnClickListener {
            callback?.invoke(false)
            dismiss()
        }
        yesBtn.setOnClickListener {
            callback?.invoke(true)
            dismiss()
        }
    }

    override fun onStart() {
        super.onStart()

        dialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }


    fun setActionCallback(callback: (isExit: Boolean) -> Unit) {
        this.callback = callback
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
