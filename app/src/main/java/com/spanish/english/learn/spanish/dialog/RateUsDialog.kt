package com.spanish.english.learn.spanish.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.DialogFragment
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.databinding.RateUsDialogBinding

class RateUsDialog : DialogFragment() {

    private var _binding: RateUsDialogBinding? = null
    private val binding get() = _binding!!

    private var selectedStars = 0
    private var callback: ((Int) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        _binding = RateUsDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupStars()
        setupClicks()
    }


    private fun setupStars() {
        val stars = listOf(
            binding.star1,
            binding.star2,
            binding.star3,
            binding.star4,
            binding.star5
        )

        stars.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                selectedStars = index + 1
                updateStars(stars, selectedStars)
            }
        }
    }

    private fun updateStars(stars: List<View>, count: Int) {
        stars.forEachIndexed { index, view ->
            val drawable = if (index < count)
                R.drawable.star_selected_icon
            else
                R.drawable.star_not_selected_icon

            (view as androidx.appcompat.widget.AppCompatImageView)
                .setImageResource(drawable)
        }
    }

    private fun setupClicks() = with(binding) {
        rateNowBtn.setOnClickListener {
            callback?.invoke(selectedStars)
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


    fun setOnRateCallback(callback: (stars: Int) -> Unit) {
        this.callback = callback
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
