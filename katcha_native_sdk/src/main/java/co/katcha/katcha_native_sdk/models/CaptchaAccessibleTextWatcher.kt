package co.katcha.katcha_native_sdk.models

import android.content.Context
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.view.accessibility.AccessibilityManager
import android.widget.EditText

class CaptchaAccessibleTextWatcher(
    context: Context,
    private val editText: EditText,
    private val deleteAnnouncement: String = "Deleted",
    private val minIntervalMs: Long = 120
) : TextWatcher {

    private val accessibilityManager =
        context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager

    private var lastText = ""
    private var lastAnnounceTime = 0L

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(s: Editable?) {
        if (!isTalkBackEnabled()) return
        if (s == null) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastAnnounceTime < minIntervalMs) return

        val newText = s.toString()
        if (newText == lastText) return

        when {
            newText.length < lastText.length -> {
                editText.announceForAccessibility(deleteAnnouncement)
                lastAnnounceTime = now
            }

            newText.length > lastText.length -> {
                val lastChar = newText.last()

                if (lastChar.isWhitespace()) {
                    announceLastWord(newText)
                } else if (isRtlChar(lastChar)) {
                    editText.announceForAccessibility(lastChar.toString())
                }
            }
        }

        lastText = newText
    }

    private fun announceLastWord(text: String) {
        val word = text.trim().split("\\s+".toRegex()).lastOrNull()
        if (!word.isNullOrEmpty()) {
            editText.announceForAccessibility(word)
        }
    }

    private fun isTalkBackEnabled(): Boolean {
        return accessibilityManager.isEnabled &&
                accessibilityManager.isTouchExplorationEnabled
    }

    private fun isRtlChar(char: Char): Boolean {
        return when (Character.getDirectionality(char)) {
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> true
            else -> false
        }
    }
}
