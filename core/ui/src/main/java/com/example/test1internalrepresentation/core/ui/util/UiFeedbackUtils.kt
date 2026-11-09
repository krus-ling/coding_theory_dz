package com.example.test1internalrepresentation.core.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Утилиты для предоставления тактильной обратной связи (Haptics)
 * и быстрого копирования текста в буфер обмена с всплывающим уведомлением.
 */
object UiFeedbackUtils {

    fun copyToClipboard(
        context: Context,
        text: String,
        label: String = "copied_text",
        toastMessage: String = "Скопировано в буфер обмена",
        hapticFeedback: HapticFeedback? = null
    ) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard?.setPrimaryClip(clip)
        hapticFeedback?.performHapticFeedback(HapticFeedbackType.LongPress)
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }
}
