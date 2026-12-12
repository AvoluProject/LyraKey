package com.avolu.lyra.ime

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.media.AudioManager
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import com.avolu.lyra.data.LyraPreferences
import com.avolu.lyra.typing.OfflineLexicon
import kotlin.math.max
import kotlin.math.min

/**
 * Native Canvas IME surface. Settings control its measured key geometry and press animation.
 * Cross-window blur is supplied by Android's IME window, not by the in-app Backdrop layer.
 */
class LyraKeyboardView(context: Context, private val ime: LyraInputMethodService) : View(context) {
    private data class Key(val label: String, val value: String, val weight: Float = 1f, val kind: Kind = Kind.LETTER)
    private enum class Kind { LETTER, SPECIAL, ACTION, CANDIDATE, SPACE }
    private data class Hit(val rect: RectF, val key: Key)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hits = mutableListOf<Hit>()
    private var suggestions = emptyList<String>()
    private var editorInfo: EditorInfo? = null
    private var symbols = false
    private var shifted = true
    private var caps = false
    private var pressed: Hit? = null
    private var pressProgress = 0f
    private var pressAnimator: ValueAnimator? = null
    private var panelBounds = RectF()
    private var density = resources.displayMetrics.density
    private val corner get() = LyraPreferences.keyCorner(context).toFloat() * density
    private val dark get() = LyraPreferences.darkTheme(context)
    private val panelColor: Int
        get() {
            val manager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                context.getSystemService(WindowManager::class.java) else null
            val systemBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                LyraPreferences.blurEnabled(context) && LyraPreferences.blurRadius(context) > 0 &&
                manager?.isCrossWindowBlurEnabled == true
            return when {
                systemBlur && dark -> 0xB82A2C30.toInt()
                systemBlur -> 0xB8E5E6E8.toInt()
                dark -> 0xF12A2C30.toInt()
                else -> 0xF0E5E6E8.toInt()
            }
        }
    private val keyColor get() = if (dark) 0xFF53565D.toInt() else 0xFFFFFFFF.toInt()
    private val specialColor get() = if (dark) 0xFF41444A.toInt() else 0xFFF7F7F8.toInt()
    private val primaryColor = 0xFF3478F6.toInt()
    private val mainText get() = if (dark) 0xFFF8F8FA.toInt() else 0xFF17181B.toInt()
    private val mutedText get() = if (dark) 0xFFB8BBC2.toInt() else 0xFF777A80.toInt()
    private val keyHeight get() = LyraPreferences.keyHeight(context).toFloat() * density
    private val rowGap get() = (LyraPreferences.keyGap(context).toFloat() + 3f) * density
    private var keyRows = listOf<List<Key>>()
    private var suggestionBounds = RectF()

    init { isFocusable = false; setLayerType(LAYER_TYPE_HARDWARE, null) }

    fun setEditorInfo(info: EditorInfo?) {
        editorInfo = info
        val inputClass = info?.inputType?.and(android.text.InputType.TYPE_MASK_CLASS)
        symbols = inputClass == android.text.InputType.TYPE_CLASS_NUMBER ||
            inputClass == android.text.InputType.TYPE_CLASS_PHONE ||
            inputClass == android.text.InputType.TYPE_CLASS_DATETIME
        val flags = info?.inputType ?: 0
        shifted = inputClass == android.text.InputType.TYPE_CLASS_TEXT &&
            (flags and (android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS) != 0)
        refreshSuggestions()
        requestLayout()
        invalidate()
    }

    fun clearPressedState() {
        pressAnimator?.cancel()
        pressAnimator = null
        pressed = null
        pressProgress = 0f
        invalidate()
    }

    fun refreshSuggestions() {
        if (!ime.shouldShowSuggestions() || !LyraPreferences.suggestionsEnabled(context)) {
            suggestions = emptyList()
            invalidate()
            return
        }
        val before = ime.inputConnection()?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val word = before.takeLastWhile { it.isLetter() }
        suggestions = if (word.isBlank()) emptyList()
            else OfflineLexicon.suggest(word, LyraPreferences.language(context), 3)
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val rows = 4 + if (LyraPreferences.numberRowEnabled(context) && !symbols) 1 else 0
        val suggestionHeight = if (LyraPreferences.suggestionsEnabled(context) && ime.shouldShowSuggestions()) 38f * density else 0f
        val desired = (10f * density + suggestionHeight + rows * keyHeight + (rows - 1) * rowGap).toInt()
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = resolveSize(desired, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val width = width.toFloat()
        val height = height.toFloat()
        if (width <= 0f || height <= 0f) return

        panelBounds.set(0f, 0f, width, height)
        paint.style = Paint.Style.FILL
        paint.color = panelColor
        canvas.drawRoundRect(panelBounds, 22f * density, 22f * density, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.8f * density
        paint.color = if (dark) 0x35FFFFFF else 0x65FFFFFF
        canvas.drawRoundRect(panelBounds, 22f * density, 22f * density, paint)
        paint.style = Paint.Style.FILL

        hits.clear()
        var y = 10f * density
        val showSuggestions = LyraPreferences.suggestionsEnabled(context) && !ime.isSensitiveField()
        if (showSuggestions) {
            drawSuggestionBar(canvas, y, width)
            y += 38f * density
        }

        if (LyraPreferences.numberRowEnabled(context) && !symbols) {
            drawRow(canvas, numberRow(), y, width)
            y += keyHeight + rowGap
        }
        val rows = if (symbols) symbolRows() else letterRows()
        rows.forEachIndexed { index, row ->
            drawRow(canvas, row, y, width, inset = if (index == 1) 0.5f else 0f)
            y += keyHeight + rowGap
        }
        drawBottomRow(canvas, y, width)
    }

    private fun drawSuggestionBar(canvas: Canvas, y: Float, width: Float) {
        suggestionBounds = RectF(8f * density, y, width - 8f * density, y + 34f * density)
        val values = if (suggestions.isEmpty()) listOf("LYRA", "English", "•••") else suggestions
        val third = suggestionBounds.width() / 3f
        values.take(3).forEachIndexed { i, text ->
            val x = suggestionBounds.left + third * i
            if (i > 0) {
                paint.color = if (dark) 0x445D6068 else 0x332D3035
                paint.strokeWidth = density
                canvas.drawLine(x, y + 8f * density, x, y + 27f * density, paint)
            }
            drawText(canvas, text, x + third / 2f, y + 22f * density, 15f, mutedText, true)
            if (suggestions.isNotEmpty()) {
                hits.add(Hit(RectF(x, y, x + third, y + 35f * density), Key(text, text, 1f, Kind.CANDIDATE)))
            }
        }
    }

    private fun letterRows(): List<List<Key>> {
        fun letters(value: String) = value.map { Key(if (shifted || caps) it.uppercase() else it.lowercase(), it.toString(), 1f) }
        return listOf(
            letters("qwertyuiop"),
            letters("asdfghjkl"),
            listOf(Key("⇧", "shift", 1.35f, Kind.SPECIAL)) +
                letters("zxcvbnm") + Key("⌫", "delete", 1.35f, Kind.SPECIAL)
        )
    }

    private fun symbolRows() = listOf(
        "1234567890".map { Key(it.toString(), it.toString()) },
        "@#$%&-*+/".map { Key(it.toString(), it.toString()) },
        listOf(Key("=\\<", "symbol", 1.35f, Kind.SPECIAL)) +
            "!?'\"():;".map { Key(it.toString(), it.toString()) } +
            Key("⌫", "delete", 1.35f, Kind.SPECIAL)
    )

    private fun numberRow() = "1234567890".map { Key(it.toString(), it.toString()) }

    private fun drawRow(canvas: Canvas, row: List<Key>, y: Float, width: Float, inset: Float = 0f) {
        val horizontal = 5f * density + inset * 17f * density
        val available = width - horizontal * 2
        val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
        val keyGap = LyraPreferences.keyGap(context).toFloat() * density
        val usable = available - keyGap * (row.size - 1)
        var x = horizontal
        row.forEach { key ->
            val keyWidth = usable * key.weight / totalWeight
            drawKey(canvas, RectF(x, y, x + keyWidth, y + keyHeight), key)
            x += keyWidth + keyGap
        }
    }

    private fun drawBottomRow(canvas: Canvas, y: Float, width: Float) {
        val gap = LyraPreferences.keyGap(context).toFloat() * density
        val margin = 5f * density
        val weights = listOf(1.3f, .8f, 3.8f, 1.25f)
        val keys = listOf(
            Key(if (symbols) "ABC" else "?123", "symbols", 1.3f, Kind.SPECIAL),
            Key(",", ",", .8f, Kind.SPECIAL),
            Key("English · ID", "space", 3.8f, Kind.SPACE),
            Key(actionLabel(), "enter", 1.25f, Kind.ACTION)
        )
        val usable = width - margin * 2 - gap * (keys.size - 1)
        var x = margin
        keys.forEachIndexed { index, key ->
            val keyWidth = usable * weights[index] / weights.sum()
            drawKey(canvas, RectF(x, y, x + keyWidth, y + keyHeight), key)
            x += keyWidth + gap
        }
    }

    private fun drawKey(canvas: Canvas, rect: RectF, key: Key) {
        val color = when (key.kind) {
            Kind.ACTION -> primaryColor
            Kind.SPECIAL -> specialColor
            else -> keyColor
        }
        val isPressed = pressed?.key == key
        val face = RectF(rect)
        if (isPressed && LyraPreferences.keyAnimationEnabled(context)) {
            val inset = 2.3f * density * pressProgress
            face.inset(inset, inset)
        }
        paint.style = Paint.Style.FILL
        paint.color = if (isPressed) blend(color, if (dark) 0xFF9AA0AA.toInt() else 0xFFB9C7DC.toInt()) else color
        canvas.drawRoundRect(face, corner, corner, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.7f * density
        paint.color = if (dark) 0x20FFFFFF else 0x70FFFFFF
        canvas.drawRoundRect(face, corner, corner, paint)
        paint.style = Paint.Style.FILL

        paint.color = if (key.kind == Kind.ACTION) 0xFFFFFFFF.toInt() else mainText
        val size = when (key.kind) {
            Kind.SPACE -> 12f
            Kind.ACTION -> 22f
            Kind.SPECIAL -> if (key.label.length > 2) 13f else 20f
            else -> 23f
        }
        drawText(canvas, key.label, face.centerX(), face.centerY() + size * density * .34f, size, paint.color, false)
        hits.add(Hit(RectF(rect), key))
    }

    private fun drawText(canvas: Canvas, text: String, x: Float, y: Float, sp: Float, color: Int, medium: Boolean) {
        paint.color = color
        paint.textSize = sp * density
        paint.typeface = if (medium) android.graphics.Typeface.create("sans-serif-medium", 0)
            else android.graphics.Typeface.create("sans-serif", 0)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(text, x, y, paint)
    }

    private fun actionLabel(): String {
        val action = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        return when (action) {
            EditorInfo.IME_ACTION_GO -> "↗"
            EditorInfo.IME_ACTION_SEARCH -> "⌕"
            EditorInfo.IME_ACTION_SEND -> "➤"
            EditorInfo.IME_ACTION_NEXT -> "→"
            EditorInfo.IME_ACTION_DONE -> "✓"
            else -> "↵"
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                pressed = hits.lastOrNull { it.rect.contains(event.x, event.y) }
                animatePress(1f)
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                animatePress(0f)
                return true
            }
            MotionEvent.ACTION_UP -> {
                val down = pressed
                val hit = hits.lastOrNull { it.rect.contains(event.x, event.y) }
                if (down != null && hit?.key == down.key) handleKey(down.key)
                animatePress(0f)
                return true
            }
        }
        return true
    }

    private fun animatePress(target: Float) {
        if (!LyraPreferences.keyAnimationEnabled(context) || LyraPreferences.motionSpeed(context) == 0) {
            pressAnimator?.cancel()
            pressProgress = 0f
            pressed = null
            invalidate()
            return
        }
        pressAnimator?.cancel()
        val speed = LyraPreferences.motionSpeed(context)
        val baseDuration = if (target > pressProgress) 90L else 190L
        val durationScale = 1.5f - speed / 200f
        pressAnimator = ValueAnimator.ofFloat(pressProgress, target).apply {
            duration = (baseDuration * durationScale).toLong().coerceAtLeast(45L)
            interpolator = if (target > pressProgress) DecelerateInterpolator(1.8f) else OvershootInterpolator(1.25f)
            addUpdateListener {
                pressProgress = it.animatedValue as Float
                invalidate()
            }
            if (target == 0f) {
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        if (pressProgress <= 0.02f) {
                            pressed = null
                            invalidate()
                        }
                    }
                })
            }
            start()
        }
    }

    private fun handleKey(key: Key) {
        if (LyraPreferences.hapticsEnabled(context)) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (LyraPreferences.soundEnabled(context)) {
            (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                .playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.45f)
        }
        when (key.value) {
            "shift" -> { if (shifted) caps = !caps else shifted = true; invalidate() }
            "delete" -> ime.pressDelete()
            "space" -> ime.pressSpace()
            "enter" -> ime.pressEnter()
            "symbols" -> { symbols = !symbols; requestLayout(); invalidate() }
            "symbol" -> { symbols = false; invalidate() }
            else -> {
                if (key.kind == Kind.CANDIDATE) {
                    ime.replaceCurrentWord(key.value)
                } else {
                    ime.sendText(if (key.value.length == 1 && key.value[0].isLetter() && (shifted || caps)) key.value.uppercase() else key.value)
                    if (shifted && !caps) shifted = false
                }
                refreshSuggestions()
            }
        }
    }

    private fun blend(a: Int, b: Int): Int {
        val r = (android.graphics.Color.red(a) * .78f + android.graphics.Color.red(b) * .22f).toInt()
        val g = (android.graphics.Color.green(a) * .78f + android.graphics.Color.green(b) * .22f).toInt()
        val bl = (android.graphics.Color.blue(a) * .78f + android.graphics.Color.blue(b) * .22f).toInt()
        return android.graphics.Color.rgb(r, g, bl)
    }
}
