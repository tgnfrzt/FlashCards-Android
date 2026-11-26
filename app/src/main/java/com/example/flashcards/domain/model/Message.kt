package com.example.flashcards.domain.model

data class Message(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val priority: MessagePriority = MessagePriority.NORMAL
)

enum class MessagePriority(val value: String) {
    LOW("low"),
    NORMAL("normal"),
    HIGH("high");

    companion object {
        fun fromString(value: String): MessagePriority =
            entries.firstOrNull { it.value == value } ?: NORMAL
    }
}
