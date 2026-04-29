package com.letmein.domain.conversation.aggregate

import com.letmein.domain.conversation.vo.ConversationId
import com.letmein.domain.conversation.vo.Dialogue
import com.letmein.domain.conversation.vo.Speaker
import java.util.UUID

class Conversation private constructor(
    val id: ConversationId,
    val gameId: String,
) {
    private val _dialogues: MutableList<Dialogue> = mutableListOf()
    val dialogues: List<Dialogue> get() = _dialogues.toList()

    companion object {
        fun create(gameId: String): Conversation = Conversation(
            id = ConversationId(UUID.randomUUID().toString()),
            gameId = gameId,
        )
    }

    fun addDialogue(speaker: Speaker, message: String) {
        val turnNumber = _dialogues.size + 1
        _dialogues.add(Dialogue(speaker, message, turnNumber))
    }
}
