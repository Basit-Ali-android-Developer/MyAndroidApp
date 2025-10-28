package com.example.typo

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.media.AudioManager
import android.os.Handler
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MyKeyboardService : InputMethodService(), KeyboardView.OnKeyboardActionListener {

    private lateinit var keyboardView: MyKeyboardView
    private lateinit var lowerKeyboard: Keyboard
    private lateinit var upperKeyboard: Keyboard
    private lateinit var symbols1Keyboard: Keyboard
    private lateinit var symbols2Keyboard: Keyboard

    private var isCaps = false
    private var isSymbols = false
    private var isSymbolsPage2 = false
    private var isSoundEnabled = true

    private val repeatHandler = Handler()
    private var repeatRunnable: Runnable? = null
    private val repeatDelay: Long = 100

    private var keyboardTypeface: Typeface = Typeface.DEFAULT
    private var selectedLanguage = "English"

    // Theme variables
    private var themeBgColor: Int = 0
    private var themeKeyColor: Int = 0
    private var themeTextColor: Int = 0
    private var themeKeyShape: String = "round"
    private var themeBackground: String = ""

    override fun onCreateInputView(): View {
        val rootView = layoutInflater.inflate(R.layout.keyboard_view, null)
        keyboardView = rootView.findViewById(R.id.keyboardView)

        rootView.findViewById<ImageView>(R.id.btnSettings).setOnClickListener {
            openSettingsActivity()
        }

        // Load keyboards
        loadKeyboardLayout()
        symbols1Keyboard = Keyboard(this, R.xml.symbols)
        symbols2Keyboard = Keyboard(this, R.xml.symbols_2)
        keyboardView.keyboard = lowerKeyboard
        keyboardView.setOnKeyboardActionListener(this)

        // Load preferences
        val prefs = getSharedPreferences("KeyboardPrefs", MODE_PRIVATE)
        isSoundEnabled = prefs.getBoolean("soundEnabled", true)

        loadThemePreferences(prefs)
        applyThemeToKeyboard()
        applySelectedFont()

        return rootView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)

        val prefs = getSharedPreferences("KeyboardPrefs", MODE_PRIVATE)
        val lang = prefs.getString("language", "English")
        val sound = prefs.getBoolean("soundEnabled", true)
        isSoundEnabled = sound

        if (lang != selectedLanguage) {
            selectedLanguage = lang ?: "English"
            loadKeyboardLayout()
            keyboardView.keyboard = lowerKeyboard
        }

        loadThemePreferences(prefs)
        applyThemeToKeyboard()
        applySelectedFont()
    }

    // ---------------- Load theme ----------------
    private fun loadThemePreferences(prefs: SharedPreferences) {
        themeBgColor = prefs.getInt("bgColor", ContextCompat.getColor(this, R.color.purple))
        themeKeyColor = prefs.getInt("keyColor", ContextCompat.getColor(this, R.color.white))
        themeTextColor = prefs.getInt("textColor", ContextCompat.getColor(this, R.color.black))
        themeKeyShape = prefs.getString("keyShape", "round") ?: "round"
        themeBackground = prefs.getString("background", "bg_gradient_1") ?: "bg_gradient_1"
    }

    private fun applyThemeToKeyboard() {
        // Keyboard background
        keyboardView.background = null
        keyboardView.keyboardBackgroundDrawable = null  // reset

        if (themeBackground.isEmpty()) {
            // Apply solid color background
            keyboardView.setBackgroundColor(themeBgColor)
            keyboardView.backgroundTint = themeBgColor  // ✅ send color to onDraw()
        } else {
            val bgRes = resources.getIdentifier(themeBackground, "drawable", packageName)
            if (bgRes != 0) {
                keyboardView.keyboardBackgroundDrawable = ContextCompat.getDrawable(this, bgRes)
            } else {
                keyboardView.setBackgroundColor(themeBgColor)
                keyboardView.backgroundTint = themeBgColor  // ✅ fallback color
            }
        }


        // Key background shape
        val drawable = when (themeKeyShape) {
            "square" -> ContextCompat.getDrawable(this, R.drawable.shape_square_preview)
            "pill" -> ContextCompat.getDrawable(this, R.drawable.shape_pill_preview)
            else -> ContextCompat.getDrawable(this, R.drawable.shape_round_preview)
        }?.mutate()

        drawable?.setTint(themeKeyColor)
        keyboardView.keyBackgroundDrawable = drawable
        keyboardView.keyColor = themeKeyColor
        keyboardView.keyTextColor = themeTextColor
        keyboardView.invalidate()
    }

    // ---------------- Keyboard Layout ----------------
    private fun loadKeyboardLayout() {
        val prefs = getSharedPreferences("KeyboardPrefs", MODE_PRIVATE)
        val lang = prefs.getString("language", "English")
        selectedLanguage = lang ?: "English"

        when (selectedLanguage) {
            "Urdu" -> lowerKeyboard = Keyboard(this, R.xml.keyboard_urdu)
            "Arabic" -> lowerKeyboard = Keyboard(this, R.xml.keyboard_arabic)
            else -> {
                lowerKeyboard = Keyboard(this, R.xml.qwerty)
                upperKeyboard = Keyboard(this, R.xml.qwerty_uppercase)
            }
        }
    }

    // ---------------- Fonts ----------------
    private fun applySelectedFont() {
        val prefs = getSharedPreferences("KeyboardPrefs", MODE_PRIVATE)
        val fontName = prefs.getString("fontName", "Default") ?: "Default"

        keyboardTypeface = when (fontName) {
            "Pop-Regular" -> ResourcesCompat.getFont(this, R.font.poppins_regular) ?: Typeface.DEFAULT
            "Pop-Medium" -> ResourcesCompat.getFont(this, R.font.poppins_medium) ?: Typeface.DEFAULT
            "Pop-SemiBold" -> ResourcesCompat.getFont(this, R.font.poppins_semi_bold) ?: Typeface.DEFAULT
            "Pop-Bold" -> ResourcesCompat.getFont(this, R.font.poppins_bold) ?: Typeface.DEFAULT
            "Pop-ExtraBold" -> ResourcesCompat.getFont(this, R.font.poppins_extra_bold) ?: Typeface.DEFAULT
            "Pop-Black" -> ResourcesCompat.getFont(this, R.font.poppins_black) ?: Typeface.DEFAULT
            "Pop-Light" -> ResourcesCompat.getFont(this, R.font.poppins_light) ?: Typeface.DEFAULT
            "Pop-Thin" -> ResourcesCompat.getFont(this, R.font.poppins_thin) ?: Typeface.DEFAULT
            "Pop-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_italic) ?: Typeface.DEFAULT
            "Pop-Med-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_medium_italic) ?: Typeface.DEFAULT
            "Pop-SB-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_semi_bold_italic) ?: Typeface.DEFAULT
            "Pop-Bold-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_bold_italic) ?: Typeface.DEFAULT
            "Pop-EB-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_extra_bold_italic) ?: Typeface.DEFAULT
            "Pop-Black-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_black_italic) ?: Typeface.DEFAULT
            "Pop-Light-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_light_italic) ?: Typeface.DEFAULT
            "Pop-ExtraLight" -> ResourcesCompat.getFont(this, R.font.poppins_extra_light) ?: Typeface.DEFAULT
            "Pop-EL-Italic" -> ResourcesCompat.getFont(this, R.font.poppins_extra_light_italic) ?: Typeface.DEFAULT
            else -> Typeface.DEFAULT

        }

        keyboardView.keyTypeface = keyboardTypeface
        keyboardView.invalidate()
    }

    // ---------------- Settings ----------------
    private fun openSettingsActivity() {
        val intent = Intent(this, SettingsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }

    // ---------------- Sound ----------------
    private fun playKeySound(primaryCode: Int) {
        if (!isSoundEnabled) return
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        when (primaryCode) {
            Keyboard.KEYCODE_DELETE -> audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_DELETE)
            Keyboard.KEYCODE_DONE -> audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_RETURN)
            32 -> audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_SPACEBAR)
            else -> audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
        }
    }

    // ---------------- Key Handling ----------------
    override fun onPress(primaryCode: Int) {
        if (primaryCode == Keyboard.KEYCODE_DELETE) {
            repeatRunnable = object : Runnable {
                override fun run() {
                    currentInputConnection?.deleteSurroundingText(1, 0)
                    repeatHandler.postDelayed(this, repeatDelay)
                }
            }
            repeatHandler.postDelayed(repeatRunnable!!, 400)
        }
    }

    override fun onRelease(primaryCode: Int) {
        repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
        repeatRunnable = null
    }

    override fun onKey(primaryCode: Int, keyCodes: IntArray?) {
        val ic: InputConnection = currentInputConnection ?: return
        playKeySound(primaryCode)

        when (primaryCode) {
            Keyboard.KEYCODE_DELETE -> ic.deleteSurroundingText(1, 0)
            Keyboard.KEYCODE_SHIFT -> toggleCaps()
            Keyboard.KEYCODE_MODE_CHANGE -> toggleSymbols()
            Keyboard.KEYCODE_DONE -> sendEnter(ic)
            -10 -> showSymbolsPage2()
            -11 -> showSymbolsPage1()
            -13 -> showEmojiKeyboard()
            else -> if (primaryCode > 0) ic.commitText(primaryCode.toChar().toString(), 1)
        }
    }

    private fun toggleCaps() {
        isCaps = !isCaps
        keyboardView.keyboard = if (isCaps) upperKeyboard else lowerKeyboard
    }

    private fun toggleSymbols() {
        if (!isSymbols) {
            isSymbols = true
            isSymbolsPage2 = false
            keyboardView.keyboard = symbols1Keyboard
        } else {
            isSymbols = false
            isSymbolsPage2 = false
            keyboardView.keyboard = if (isCaps) upperKeyboard else lowerKeyboard
        }
    }

    private fun showSymbolsPage1() {
        isSymbols = true
        isSymbolsPage2 = false
        keyboardView.keyboard = symbols1Keyboard
    }

    private fun showSymbolsPage2() {
        isSymbols = true
        isSymbolsPage2 = true
        keyboardView.keyboard = symbols2Keyboard
    }

    private fun sendEnter(ic: InputConnection) {
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    }

    // ---------------- Emoji Keyboard ----------------
    private fun showEmojiKeyboard() {
        val emojiView = layoutInflater.inflate(R.layout.emoji_keyboard, null)
        val recyclerView = emojiView.findViewById<RecyclerView>(R.id.emojiRecyclerView)
        val btnBack = emojiView.findViewById<View>(R.id.btnBackToKeyboard)
        val btnDelete = emojiView.findViewById<View>(R.id.btnDelete)

        val emojis = listOf(
            "😀","😁","😂","🤣","😃","😄","😅","😆","😉","😊","😋","😎","😍","😘",
            "🥰","😗","😙","😚","🙂","🤗","🤔","😐","😑","😶","🙄","😏","😣","😥",
            "😮","🤐","😯","😪","😫","🥱","😴","😌","😛","😜","🤪","😝","🤤","😒"
        )

        recyclerView.layoutManager = GridLayoutManager(this, 8)
        recyclerView.adapter = EmojiAdapter(emojis) { emoji ->
            currentInputConnection?.commitText(emoji, 1)
        }

        btnBack.setOnClickListener { setInputView(keyboardView.parent as View) }
        btnDelete.setOnClickListener { currentInputConnection?.deleteSurroundingText(1, 0) }

        setInputView(emojiView)
    }

    override fun onText(text: CharSequence?) {}
    override fun swipeLeft() {}
    override fun swipeRight() {}
    override fun swipeDown() {}
    override fun swipeUp() {}
}
