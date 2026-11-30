package com.mistrealm.model

data class CharacterCard(
    val id: String,
    val name: String,
    val description: String = "",
    val personality: String = "",
    val scenario: String = "",
    val firstMessage: String = "",
    val avatarUri: String? = null,
    val rawCardData: String? = null
)

data class ChatMessage(
    val id: String,
    val chatId: String,
    val role: MessageRole,
    val content: String,
    val createdAtEpochMillis: Long,
    val swipeIndex: Int = 0,
    val swipeVariants: List<String> = emptyList()
)

enum class MessageRole { SYSTEM, USER, ASSISTANT }
