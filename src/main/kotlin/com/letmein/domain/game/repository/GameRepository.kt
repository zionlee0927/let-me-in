package com.letmein.domain.game.repository

import com.letmein.domain.game.aggregate.Game
import com.letmein.domain.game.vo.GameId

interface GameRepository {
    fun save(game: Game)
    fun findById(id: GameId): Game?
}
