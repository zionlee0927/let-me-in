package com.letmein.domain.game.aggregate

import com.letmein.domain.game.vo.Decision
import com.letmein.domain.game.vo.GameId
import com.letmein.domain.game.vo.GameStatus
import com.letmein.domain.game.vo.Judgment
import com.letmein.domain.game.vo.Result
import com.letmein.domain.game.vo.Scene
import java.util.UUID

class Game private constructor(
    val id: GameId,
    val visitorId: String,
    val scene: Scene,
    status: GameStatus,
) {
    var status: GameStatus = status
        private set

    var decision: Decision? = null
        private set

    var turnCount: Int = 0
        private set

    var result: Result? = null
        private set
    companion object {
        fun start(visitorId: String, scene: Scene): Game = Game(
            id = GameId(UUID.randomUUID().toString()),
            visitorId = visitorId,
            scene = scene,
            status = GameStatus.ONGOING,
        )
    }

    fun decide(decision: Decision) {
        check(status == GameStatus.ONGOING) { "게임이 진행 중일 때만 결정할 수 있습니다" }
        check(turnCount >= 1) { "최소 1턴 대화 후 결정할 수 있습니다" }
        this.decision = decision
        status = GameStatus.DECIDED
    }

    fun incrementTurn() {
        check(status == GameStatus.ONGOING) { "게임이 진행 중일 때만 턴을 진행할 수 있습니다" }
        turnCount++
    }

    fun visitorLeft() {
        check(status == GameStatus.ONGOING) { "게임이 진행 중일 때만 방문자가 떠날 수 있습니다" }
        status = GameStatus.VISITOR_LEFT
    }

    fun resolve(judgment: Judgment): Result {
        check(status == GameStatus.DECIDED) { "결정된 게임에서만 결과를 산출할 수 있습니다" }
        val r = when (decision) {
            Decision.OPEN -> if (judgment.isFriendly) Result.SAFE_OPEN else Result.DANGEROUS_OPEN
            Decision.REFUSE -> if (judgment.isFriendly) Result.GUILTY_REFUSE else Result.SAFE_REFUSE
            null -> error("결정이 기록되지 않았습니다")
        }
        result = r
        return r
    }
}
