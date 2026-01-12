package com.spanish.english.learn.spanish.ui

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.databinding.ActivityExpendedTextBinding
import com.spanish.english.learn.spanish.databinding.ActivityMainBinding
import com.spanish.english.learn.spanish.ui.fragment.CameraFragment
import com.spanish.english.learn.spanish.ui.fragment.conversation.ConversationFragment
import com.spanish.english.learn.spanish.ui.fragment.translation.TranslateFragment

class ExpendedTextActivity : AppCompatActivity() {
    private lateinit var binding: ActivityExpendedTextBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityExpendedTextBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val text = intent.getStringExtra("TEXT_DATA") ?: ""
        binding.textTV.text=text
        binding.minimizeIV.setOnClickListener {
            finish()
        }
    }
}