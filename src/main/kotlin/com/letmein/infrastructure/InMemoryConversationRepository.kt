package com.letmein.infrastructure

import com.letmein.domain.conversation.aggregate.Conversation
import com.letmein.domain.conversation.repository.ConversationRepository

class InMemoryConversationRepository : ConversationRepository {
    private val store = mutableMapOf<String, Conversation>()
    override fun save(conversation: Conversation) { store[conversation.gameId] = conversation }
    override fun findByGameId(gameId: String) = store[gameId]
}
