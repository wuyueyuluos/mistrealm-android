package com.mistrealm.renderer

/** Platform-neutral message document consumed by the future Android WebView host. */
data class MessageDocument(
    val messageId: String,
    val html: String,
    val css: String? = null,
    val isUserMessage: Boolean = false
)

interface MessageRenderer {
    fun render(document: MessageDocument)
    fun clear()
}
