package com.example.typo

import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.example.typo.databinding.ActivityThemesBinding

class ThemesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThemesBinding
    private lateinit var prefs: SharedPreferences

    // Variables to store selected options
    private var selectedBgColor: Int = 0
    private var selectedKeyColor: Int = 0
    private var selectedTextColor: Int = 0
    private var selectedShape = "round"
    private var selectedBackground: String = "bg_gradient_2" // default image

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        window.statusBarColor = Color.TRANSPARENT

        binding = DataBindingUtil.setContentView(this, R.layout.activity_themes)
        binding.activity = this

        // Set section titles manually
//        binding.colorHeader.findViewById<TextView>(R.id.sectionTitle).text = "Colors"
//        binding.shapeHeader.findViewById<TextView>(R.id.sectionTitle).text = "Key Shape"
//        binding.bgHeader.findViewById<TextView>(R.id.sectionTitle).text = "Backgrounds"
//        binding.previewHeader.findViewById<TextView>(R.id.sectionTitle).text = "Live Preview"
//


        prefs = getSharedPreferences("KeyboardPrefs", MODE_PRIVATE)

        // Set default colors
        selectedBgColor = ContextCompat.getColor(this, R.color.purple)
        selectedKeyColor = ContextCompat.getColor(this, R.color.white)
        selectedTextColor = ContextCompat.getColor(this, R.color.black)

        setupColorOptions()
        setupShapeOptions()
        setupBackgroundOptions()
        setupApplyButton()
        updatePreview()
    }

    // ---------------- Colors ----------------
    private fun setupColorOptions() {
        // Background colors
        addColorOptions(binding.bgColorContainer, listOf(
            R.color.purple, R.color.orange, R.color.light_blue, R.color.green, R.color.pink,R.color.white,R.color.black,R.color.yellow
        )) { colorInt ->
            selectedBgColor = colorInt
            selectedBackground = "" // remove background image
            updatePreview()
        }

        // Key colors
        addColorOptions(binding.keyColorContainer, listOf(
            R.color.white, R.color.grey_light, R.color.grey_medium, R.color.grey_dark, R.color.black, R.color.purple, R.color.orange, R.color.light_blue, R.color.green, R.color.pink,R.color.yellow
        )) { colorInt ->
            selectedKeyColor = colorInt
            updatePreview()
        }

        // Text colors
        addColorOptions(binding.textColorContainer, listOf(
            R.color.purple, R.color.orange, R.color.light_blue, R.color.green, R.color.pink,R.color.white,R.color.black,R.color.yellow
        )) { colorInt ->
            selectedTextColor = colorInt
            updatePreview()
        }
    }

    private fun addColorOptions(container: LinearLayout, colorResIds: List<Int>, onColorSelected: (Int) -> Unit) {
        container.removeAllViews()
        for (colorRes in colorResIds) {
            val colorView = ImageView(this)
            val params = LinearLayout.LayoutParams(80, 80)
            params.setMargins(10, 10, 10, 10)
            colorView.layoutParams = params

            val colorInt = ContextCompat.getColor(this, colorRes)
            colorView.setBackgroundColor(colorInt)

            colorView.setOnClickListener {
                onColorSelected(colorInt)
            }
            container.addView(colorView)
        }
    }

    // ---------------- Shapes ----------------
    private fun setupShapeOptions() {
        binding.shapeSquare.setOnClickListener {
            selectedShape = "square"
            updatePreview()
        }

        binding.shapeRound.setOnClickListener {
            selectedShape = "round"
            updatePreview()
        }

        binding.shapePill.setOnClickListener {
            selectedShape = "pill"
            updatePreview()
        }
    }

    // ---------------- Backgrounds ----------------
    private fun setupBackgroundOptions() {
        val backgrounds = listOf(
            Pair(binding.bgGradient1, "bg_gradient_1"),
            Pair(binding.bgGradient2, "bg_gradient_2"),
            Pair(binding.bgImage1, "bg_image_1"),
            Pair(binding.bgImage2, "bg_image_2")
        )

        backgrounds.forEach { (view, name) ->
            view.setOnClickListener {
                selectedBackground = name
                updatePreview()
            }
        }
    }

    // ---------------- Preview Update ----------------
    private fun updatePreview() {
        // Background: use selected color if no image, else image
        if (selectedBackground.isEmpty()) {
            binding.keyboardPreview.setBackgroundColor(selectedBgColor)
        } else {
            val bgRes = resources.getIdentifier(selectedBackground, "drawable", packageName)
            binding.keyboardPreview.setBackgroundResource(bgRes)
        }

        // Text color
        binding.previewText.setTextColor(selectedTextColor)

        // Key shape and color
        val shapeDrawable = when (selectedShape) {
            "square" -> ContextCompat.getDrawable(this, R.drawable.shape_square_preview)!!.mutate()
            "round" -> ContextCompat.getDrawable(this, R.drawable.shape_round_preview)!!.mutate()
            "pill" -> ContextCompat.getDrawable(this, R.drawable.shape_pill_preview)!!.mutate()
            else -> null
        }

        shapeDrawable?.setTint(selectedKeyColor)
        binding.previewText.background = shapeDrawable
    }

    // ---------------- Apply Button ----------------
    private fun setupApplyButton() {
        binding.btnApplyTheme.setOnClickListener {
            val editor = prefs.edit()

            // If user selected a background image
            if (selectedBackground.isEmpty()) {
                editor.putInt("bgColor", selectedBgColor)
                editor.putString("background", "") // clear any image background
            } else {
                // If user selected an image background
                editor.putInt("bgColor", 0) // clear color background
                editor.putString("background", selectedBackground)
            }


            editor.putInt("keyColor", selectedKeyColor)
            editor.putInt("textColor", selectedTextColor)
            editor.putString("keyShape", selectedShape)

            editor.commit() // synchronous write
            Toast.makeText(this, "Theme applied successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }


    fun onbackClick() {
        onBackPressedDispatcher.onBackPressed()
    }
}
