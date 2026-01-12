package com.spanish.english.learn.spanish.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.spanish.english.learn.spanish.R
import com.spanish.english.learn.spanish.databinding.ActivityMainBinding
import com.spanish.english.learn.spanish.dialog.ExitDialog
import com.spanish.english.learn.spanish.dialog.RateUsDialog
import com.spanish.english.learn.spanish.ui.fragment.CameraFragment
import com.spanish.english.learn.spanish.ui.fragment.conversation.ConversationFragment
import com.spanish.english.learn.spanish.ui.fragment.translation.TranslateFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadFragment(TranslateFragment())
        highlightTab(binding.tabTranslate)

        binding.tabTranslate.setOnClickListener {
            loadFragment(TranslateFragment())
            highlightTab(it)
        }

        binding.tabCamera.setOnClickListener {
            loadFragment(CameraFragment())
            highlightTab(it)
        }

        binding.tabConversation.setOnClickListener {
            loadFragment(ConversationFragment())
            highlightTab(it)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentFragment = supportFragmentManager.findFragmentById(R.id.navHostFragment)
                if (currentFragment !is TranslateFragment) {
                    loadFragment(TranslateFragment())
                    highlightTab(binding.tabTranslate)
                } else {
                    ExitDialog().apply {
                            setActionCallback { isExit ->
                                if (isExit){
                                    finish()
                                }
                            }
                        }.show(supportFragmentManager, "ExitDialog")

                }
            }
        })
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.navHostFragment, fragment)
            .commit()
    }

    private fun highlightTab(view: View) {
        val tabs = listOf(binding.tabTranslate, binding.tabCamera, binding.tabConversation)

        val defaultColor = ContextCompat.getColor(this, R.color.black)
        val selectedColor = ContextCompat.getColor(this, R.color.white)

        tabs.forEach {
            it.background = null
            when (it.id) {
                R.id.tabTranslate -> {
                    binding.textTranslate.setTextColor(defaultColor)
                    binding.iconTranslate.setColorFilter(defaultColor)
                }
                R.id.tabCamera -> {
                    binding.textCamera.setTextColor(defaultColor)
                    binding.iconCamera.setColorFilter(defaultColor)
                }
                R.id.tabConversation -> {
                    binding.textConversation.setTextColor(defaultColor)
                    binding.iconConversation.setColorFilter(defaultColor)
                }
            }
        }

        view.background = ContextCompat.getDrawable(this, R.drawable.bg_nav_selected)
        when (view.id) {
            R.id.tabTranslate -> {
                binding.textTranslate.setTextColor(selectedColor)
                binding.iconTranslate.setColorFilter(selectedColor)
            }
            R.id.tabCamera -> {
                binding.textCamera.setTextColor(selectedColor)
                binding.iconCamera.setColorFilter(selectedColor)
            }
            R.id.tabConversation -> {
                binding.textConversation.setTextColor(selectedColor)
                binding.iconConversation.setColorFilter(selectedColor)
            }
        }
    }



}
