package com.karasu256.karasulab.tools

import com.karasu256.karasulab.tools.urlcleaner.UrlCleanerTool
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ToolRepository @Inject constructor(urlCleaner: UrlCleanerTool) {
    val tools: List<ToolDefinition> = listOf(urlCleaner)
}
