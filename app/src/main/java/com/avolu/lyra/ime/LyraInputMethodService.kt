package com.avolu.lyra.ime

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.avolu.lyra.data.LyraPreferences

class LyraInputMethodService : InputMethodService() {
    private var keyboard: LyraKeyboardView? = null
    private var currentInfo: EditorInfo? = null

    override fun onCreateInputView(): View {
        keyboard = LyraKeyboardView(this, this)
        applyWindowAppearance()
        return keyboard!!
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        currentInfo = attribute
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        currentInfo = info
        setCandidatesViewShown(false)
        applyWindowAppearance()
        keyboard?.setEditorInfo(info)
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        keyboard?.refreshSuggestions()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        keyboard?.clearPressedState()
    }

    fun inputConnection(): InputConnection? = currentInputConnection
    fun editorInfo(): EditorInfo? = currentInfo

    fun sendText(text: String) {
        currentInputConnection?.commitText(text, 1)
        keyboard?.refreshSuggestions()
    }

    fun replaceCurrentWord(replacement: String): Boolean {
        val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString() ?: return false
        val word = before.takeLastWhile { it.isLetter() }
        if (word.isEmpty()) return false
        currentInputConnection?.deleteSurroundingText(word.length, 0)
        currentInputConnection?.commitText(replacement, 1)
        keyboard?.refreshSuggestions()
        return true
    }

    fun pressSpace() {
        val connection = currentInputConnection ?: return
        val before = connection.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val word = before.takeLastWhile { it.isLetter() }
        val language = LyraPreferences.language(this)
        if (isAutocorrectAllowed() && LyraPreferences.autocorrectEnabled(this) && word.length >= 3) {
            val correction = com.avolu.lyra.typing.OfflineLexicon.bestCorrection(word, language)
            if (correction != null) {
                connection.deleteSurroundingText(word.length, 0)
                connection.commitText(correction, 1)
            }
        }
        connection.commitText(" ", 1)
        keyboard?.refreshSuggestions()
    }

    fun pressDelete() {
        val connection = currentInputConnection ?: return
        val selected = connection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) connection.commitText("", 1)
        else connection.deleteSurroundingText(1, 0)
        keyboard?.refreshSuggestions()
    }

    fun pressEnter() {
        val options = currentInfo?.imeOptions ?: EditorInfo.IME_NULL
        val action = options and EditorInfo.IME_MASK_ACTION
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED && action != EditorInfo.IME_NULL) {
            currentInputConnection?.performEditorAction(action)
        } else {
            currentInputConnection?.commitText("\n", 1)
        }
    }

    fun isSensitiveField(): Boolean {
        val info = currentInfo ?: return false
        val variation = info.inputType and android.text.InputType.TYPE_MASK_VARIATION
        return variation == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            (info.inputType and android.text.InputType.TYPE_CLASS_NUMBER != 0 &&
                variation == android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    fun shouldShowSuggestions(): Boolean {
        val info = currentInfo ?: return false
        val type = info.inputType
        if (!shouldShowSuggestions()) return false
        return LyraPreferences.autocorrectEnabled(this)
    }

    private fun isAutocorrectAllowed(): Boolean {
        val info = currentInfo ?: return false
        val info = currentInfo ?: return false
        val type = info.inputType
        if ((type and android.text.InputType.TYPE_MASK_CLASS) != android.text.InputType.TYPE_CLASS_TEXT) return false
        if ((type and android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0) return false
        val variation = type and android.text.InputType.TYPE_MASK_VARIATION
        return !isSensitiveField() &&
            variation != android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS &&
            variation != android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS &&
            variation != android.text.InputType.TYPE_TEXT_VARIATION_URI &&
            variation != android.text.InputType.TYPE_TEXT_VARIATION_FILTER
    }

    private fun applyWindowAppearance() {
        val imeWindow = window?.window ?: return
        imeWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val params = imeWindow.attributes
        params.flags = params.flags or WindowManager.LayoutParams.FLAG_DIM_BEHIND
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(WindowManager::class.java)
            val radius = LyraPreferences.blurRadius(this)
            val useSystemBlur = LyraPreferences.blurEnabled(this) &&
                radius > 0 && manager?.isCrossWindowBlurEnabled == true
            params.dimAmount = if (useSystemBlur) 0.12f else 0.22f
            if (useSystemBlur) {
                params.flags = params.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                params.setBlurBehindRadius(radius)
                imeWindow.setBackgroundBlurRadius(radius)
            } else {
                params.flags = params.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
                params.setBlurBehindRadius(0)
                imeWindow.setBackgroundBlurRadius(0)
            }
        } else {
            params.dimAmount = 0.18f
        }
        imeWindow.attributes = params
    }
}
