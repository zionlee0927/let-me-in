package com.letmein.domain.conversation.repository

import com.letmein.domain.conversation.aggregate.Conversation

interface ConversationRepository {
    fun save(conversation: Conversation)
    fun findByGameId(gameId: String): Conversation?
}
