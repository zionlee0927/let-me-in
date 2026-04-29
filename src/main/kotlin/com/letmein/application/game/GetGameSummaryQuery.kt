package com.letmein.application.game

import com.letmein.domain.conversation.repository.ConversationRepository
import com.letmein.domain.game.repository.GameRepository
import com.letmein.domain.game.vo.GameId

class GetGameSummaryQuery(
    private val gameRepo: GameRepository,
    private val conversationRepo: ConversationRepository,
) {
    fun execute(gameId: GameId): GameSummary {
        val game = gameRepo.findById(gameId) ?: error("게임을 찾을 수 없습니다")
        val conversation = conversationRepo.findByGameId(gameId.value)
        val dialogues = conversation?.dialogues?.map { "${it.speaker}: ${it.message}" } ?: emptyList()
        return GameSummary(turnCount = game.turnCount, dialogues = dialogues)
    }
}

data class GameSummary(val turnCount: Int, val dialogues: List<String>)
