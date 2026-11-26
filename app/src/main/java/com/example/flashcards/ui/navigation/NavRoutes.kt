package com.example.flashcards.ui.navigation

import android.net.Uri

object NavRoutes {
    const val HOME = "home"
    const val IMPORT = "import"
    const val REVIEW_IMPORT = "review_import/{groupName}"
    const val FLASHCARD_LIST = "flashcard_list/{groupId}"
    const val EDIT_FLASHCARD = "edit_flashcard/{groupId}?cardId={cardId}"
    const val QUIZ = "quiz/{groupId}"
    const val QUIZ_RESULT = "quiz_result/{sessionId}/{groupId}"
    const val STATS = "stats/{groupId}"
    const val SETTINGS = "settings"
    const val MESSAGES = "messages"
    const val MANAGE_GROUPS = "manage_groups"

    fun reviewImport(groupName: String) = "review_import/${Uri.encode(groupName.ifBlank { "Grup nou" })}"
    fun flashcardList(groupId: Long) = "flashcard_list/$groupId"
    fun editFlashcard(groupId: Long, cardId: Long? = null) =
        "edit_flashcard/$groupId?cardId=${cardId ?: -1}"
    fun quiz(groupId: Long) = "quiz/$groupId"
    fun quizMulti(groupIds: List<Long>) = "quiz/${groupIds.joinToString(",")}"
    fun quizResult(sessionId: Long, groupId: Long) = "quiz_result/$sessionId/$groupId"
    fun stats(groupId: Long) = "stats/$groupId"
    fun manageGroups() = "manage_groups"
}
