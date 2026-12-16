package com.karasu256.karasulab.tools.urlcleaner

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class UrlCleanerShareActivity : ComponentActivity() {
    @Inject lateinit var tool: UrlCleanerTool

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (
                savedInstanceState == null &&
                    intent.action == Intent.ACTION_SEND &&
                    intent.type == "text/plain"
            ) {
                val text =
                    intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
                        ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text
                tool.copy(text?.toString().orEmpty())
            }
        } finally {
            finish()
        }
    }
}
