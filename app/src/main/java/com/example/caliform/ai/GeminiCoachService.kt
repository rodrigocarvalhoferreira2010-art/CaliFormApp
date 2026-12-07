package com.example.caliform.ai

import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Facade de compatibilidade encaminhada estritamente para UserCoachAiService
 * (sem cache antigo, temperature = 0.0f e zero acesso a dados administrativos).
 */
object GeminiCoachService {

    fun streamCoachResponse(
        userMessage: String,
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage> = emptyList(),
        language: AppLanguage = AppLanguage.PT
    ): Flow<ChatMessage> = UserCoachAiService.streamCoachResponse(
        userMessage = userMessage,
        currentUser = currentUser,
        historyList = historyList,
        chatHistory = chatHistory,
        language = language,
        allowCloudModel = true
    )

    suspend fun getCoachResponse(
        userMessage: String,
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage> = emptyList(),
        language: AppLanguage = AppLanguage.PT
    ): ChatMessage = UserCoachAiService.getCoachResponse(
        userMessage = userMessage,
        currentUser = currentUser,
        historyList = historyList,
        chatHistory = chatHistory,
        language = language,
        allowCloudModel = true
    )
}
