package com.letmein.infrastructure

import com.letmein.domain.game.aggregate.Game
import com.letmein.domain.game.repository.GameRepository
import com.letmein.domain.game.vo.GameId

class InMemoryGameRepository : GameRepository {
    private val store = mutableMapOf<String, Game>()
    override fun save(game: Game) { store[game.id.value] = game }
    override fun findById(id: GameId) = store[id.value]
}
