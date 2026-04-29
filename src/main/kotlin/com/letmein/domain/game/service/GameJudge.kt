package com.letmein.domain.game.service

import com.letmein.domain.game.aggregate.Game
import com.letmein.domain.game.vo.Result
import com.letmein.domain.visitor.aggregate.Visitor

class GameJudge {
    fun judge(game: Game, visitor: Visitor): Result {
        val judgment = visitor.revealIdentity()
        return game.resolve(judgment)
    }
}
