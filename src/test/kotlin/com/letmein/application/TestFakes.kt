package com.letmein.application

import com.letmein.domain.conversation.aggregate.Conversation
import com.letmein.domain.conversation.repository.ConversationRepository
import com.letmein.domain.game.aggregate.Game
import com.letmein.domain.game.repository.GameRepository
import com.letmein.domain.game.service.ScenarioFactory
import com.letmein.domain.game.vo.GameId
import com.letmein.domain.game.vo.GameScenario
import com.letmein.domain.game.vo.Scene
import com.letmein.domain.visitor.aggregate.Visitor
import com.letmein.domain.visitor.port.VisitorMindPort
import com.letmein.domain.visitor.repository.VisitorRepository
import com.letmein.domain.visitor.vo.*

class FakeGameRepository : GameRepository {
    private val store = mutableMapOf<String, Game>()
    override fun save(game: Game) { store[game.id.value] = game }
    override fun findById(id: GameId) = store[id.value]
}

class FakeVisitorRepository : VisitorRepository {
    private val store = mutableMapOf<String, Visitor>()
    override fun save(visitor: Visitor) { store[visitor.id.value] = visitor }
    override fun findById(id: VisitorId) = store[id.value]
}

class FakeConversationRepository : ConversationRepository {
    private val store = mutableMapOf<String, Conversation>()
    override fun save(conversation: Conversation) { store[conversation.gameId] = conversation }
    override fun findByGameId(gameId: String) = store[gameId]
}

class FakeVisitorMind : VisitorMindPort {
    override fun respond(context: VisitorContext) =
        VisitorReaction(message = "도와주세요...", appearance = "눈빛이 흔들린다", patienceDelta = -1, alertnessDelta = 0, desperationDelta = 1)

    override fun generateDepartureAction(context: VisitorContext) =
        DepartureResult(description = "조용히 떠났다", consequence = "밖에서 쓰러졌다")
}

class FakeScenarioFactory : ScenarioFactory() {
    override fun generate() = GameScenario(
        scene = Scene("1951년 겨울, 눈보라가 치는 밤"),
        identity = Identity.SOUTH_KOREAN_SOLDIER,
        disguise = Disguise.REFUGEE,
        personality = Personality("겁이 많다"),
        emotionalState = EmotionalState(patience = 7, alertness = 3, desperation = 5),
        firstAppearance = FirstAppearance("누더기를 걸친 사내가"),
        arrivalAction = ArrivalAction("피를 흘리며 문을 두드린다"),
        backstory = Backstory("화천에서 피난 온 농부"),
    )
}
