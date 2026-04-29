package com.letmein.domain.visitor.service

import com.letmein.domain.conversation.aggregate.Conversation
import com.letmein.domain.conversation.vo.Speaker
import com.letmein.domain.game.vo.ConversationResult
import com.letmein.domain.visitor.aggregate.Visitor
import com.letmein.domain.visitor.port.VisitorMindPort

class VisitorResponder(
    private val visitorMind: VisitorMindPort,
) {
    fun respond(
        visitor: Visitor,
        conversation: Conversation,
        sceneDescription: String,
        question: String,
    ): ConversationResult {
        conversation.addDialogue(Speaker.RESIDENT, question)

        val dialogueHistory = conversation.dialogues.map { "${it.speaker}: ${it.message}" }
        val context = visitor.prepareContext(sceneDescription, dialogueHistory, question)
        val reaction = visitorMind.respond(context)

        visitor.react(reaction.patienceDelta, reaction.alertnessDelta, reaction.desperationDelta)

        return if (visitor.hasLeft) {
            val departure = visitorMind.generateDepartureAction(context.copy(emotionalState = visitor.emotionalState))
            ConversationResult.VisitorLeft(reaction, departure)
        } else {
            conversation.addDialogue(Speaker.VISITOR, reaction.message)
            ConversationResult.Continued(reaction)
        }
    }
}
