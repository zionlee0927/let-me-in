package com.letmein.application.game

import com.letmein.domain.game.repository.GameRepository
import com.letmein.domain.game.service.GameJudge
import com.letmein.domain.game.vo.Decision
import com.letmein.domain.game.vo.GameId
import com.letmein.domain.game.vo.Result
import com.letmein.domain.visitor.repository.VisitorRepository
import com.letmein.domain.visitor.vo.VisitorId

class DecideUseCase(
    private val gameRepo: GameRepository,
    private val visitorRepo: VisitorRepository,
    private val gameJudge: GameJudge = GameJudge(),
) {
    fun execute(gameId: GameId, decision: Decision): Result {
        val game = gameRepo.findById(gameId) ?: error("게임을 찾을 수 없습니다")
        val visitor = visitorRepo.findById(VisitorId(game.visitorId)) ?: error("방문자를 찾을 수 없습니다")
        game.decide(decision)
        val result = gameJudge.judge(game, visitor)
        gameRepo.save(game)
        return result
    }
}
