package com.karasu256.karasulab.tools.urlcleaner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import com.karasu256.karasulab.R
import com.karasu256.karasulab.tools.ToolDefinition
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UrlCleanerTool @Inject constructor(@ApplicationContext private val context: Context) :
    ToolDefinition {
    override val title = R.string.url_cleaner_title
    override val icon
        get() = Icons.Filled.Link

    fun copy(text: String) {
        val result = UrlCleaner.clean(text)
        val message =
            if (result == null) {
                R.string.url_cleaner_invalid
            } else {
                try {
                    val clipboard =
                        checkNotNull(context.getSystemService(ClipboardManager::class.java))
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText(context.getString(title), result.url),
                    )
                    if (result.changed) R.string.url_cleaner_cleaned
                    else R.string.url_cleaner_copied
                } catch (_: RuntimeException) {
                    R.string.url_cleaner_failed
                }
            }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
