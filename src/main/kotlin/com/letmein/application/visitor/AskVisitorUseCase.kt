package com.letmein.application.visitor

import com.letmein.domain.conversation.repository.ConversationRepository
import com.letmein.domain.game.repository.GameRepository
import com.letmein.domain.game.vo.ConversationResult
import com.letmein.domain.game.vo.GameId
import com.letmein.domain.visitor.port.VisitorMindPort
import com.letmein.domain.visitor.repository.VisitorRepository
import com.letmein.domain.visitor.service.VisitorResponder
import com.letmein.domain.visitor.vo.VisitorId

class AskVisitorUseCase(
    private val gameRepo: GameRepository,
    private val visitorRepo: VisitorRepository,
    private val conversationRepo: ConversationRepository,
    private val visitorMind: VisitorMindPort,
) {
    fun execute(gameId: GameId, message: String): AskResult {
        val game = gameRepo.findById(gameId) ?: error("게임을 찾을 수 없습니다")
        val visitor = visitorRepo.findById(VisitorId(game.visitorId)) ?: error("방문자를 찾을 수 없습니다")
        val conversation = conversationRepo.findByGameId(gameId.value) ?: error("대화를 찾을 수 없습니다")

        game.incrementTurn()

        val responder = VisitorResponder(visitorMind)
        val result = responder.respond(visitor, conversation, game.scene.description, message)

        if (visitor.hasLeft) {
            game.visitorLeft()
        }

        gameRepo.save(game)
        visitorRepo.save(visitor)
        conversationRepo.save(conversation)

        return when (result) {
            is ConversationResult.Continued -> AskResult(reaction = result.reaction, departure = null)
            is ConversationResult.VisitorLeft -> AskResult(reaction = result.reaction, departure = result.departure)
        }
    }
}
