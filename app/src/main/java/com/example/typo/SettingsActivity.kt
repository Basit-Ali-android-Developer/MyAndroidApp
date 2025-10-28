package com.example.typo

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.example.typo.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        window.statusBarColor = Color.TRANSPARENT

        binding = DataBindingUtil.setContentView(this, R.layout.activity_settings)
        binding.activity = this

        prefs = getSharedPreferences("KeyboardPrefs", MODE_PRIVATE)

        setupFontSpinner()
        setupLanguageSpinner()
        setupToggles()




    }

    // ---------------- Font Spinner ----------------
    private fun setupFontSpinner() {
        val fonts = listOf(
            "Default",
            "Pop-Regular",
            "Pop-Medium",
            "Pop-SemiBold",
            "Pop-Bold",
            "Pop-ExtraBold",
            "Pop-Black",
            "Pop-Light",
            "Pop-Thin",
            "Pop-Italic",
            "Pop-Med-Italic",
            "Pop-SB-Italic",
            "Pop-Bold-Italic",
            "Pop-EB-Italic",
            "Pop-Black-Italic",
            "Pop-Light-Italic",
            "Pop-ExtraLight",
            "Pop-EL-Italic"
        )

        val adapter = ArrayAdapter(this, R.layout.spinner_item, fonts)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        binding.fontSpinner.adapter = adapter

        // Restore saved font
        val savedFont = prefs.getString("fontName", "Default")
        val savedPosition = fonts.indexOf(savedFont)
        if (savedPosition >= 0) binding.fontSpinner.setSelection(savedPosition)

        // Spinner listener
        binding.fontSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedFont = fonts[position]
                prefs.edit().putString("fontName", selectedFont).apply()
                Toast.makeText(applicationContext, "Font: $selectedFont selected", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // ---------------- Language Spinner ----------------
    private fun setupLanguageSpinner() {
        val languages = listOf("English", "Urdu", "Arabic")
        val adapter = ArrayAdapter(this, R.layout.spinner_item, languages)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        binding.languageSpinner.adapter = adapter

        val savedLang = prefs.getString("language", "English")
        val savedLangPosition = languages.indexOf(savedLang)
        if (savedLangPosition >= 0) binding.languageSpinner.setSelection(savedLangPosition)

        binding.languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedLang = languages[position]
                prefs.edit().putString("language", selectedLang).apply()
                Toast.makeText(applicationContext, "Language: $selectedLang selected", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // ---------------- Toggles ----------------
    private fun setupToggles() {
        val soundEnabled = prefs.getBoolean("soundEnabled", true)
        val translatorEnabled = prefs.getBoolean("translatorEnabled", false)

        binding.switchSound.isChecked = soundEnabled
        binding.switchTranslator.isChecked = translatorEnabled

        // 🔊 SOUND SWITCH
        binding.switchSound.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("soundEnabled", isChecked).apply()
            Toast.makeText(this, "Key sound ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }

        // 🌐 TRANSLATOR SWITCH
        binding.switchTranslator.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("translatorEnabled", isChecked).apply()
            Toast.makeText(this, "Translator ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
    }

    // ---------------- Buttons ----------------
    fun onthemeClick() {
        val intent = Intent(this, ThemesActivity::class.java)
        startActivity(intent)
    }



    // ---------------- Back Button ----------------
    fun onbackClick() {
        onBackPressedDispatcher.onBackPressed()
    }
}
