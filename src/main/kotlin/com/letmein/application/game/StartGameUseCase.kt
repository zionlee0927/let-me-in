package com.letmein.application.game

import com.letmein.domain.conversation.aggregate.Conversation
import com.letmein.domain.conversation.repository.ConversationRepository
import com.letmein.domain.game.aggregate.Game
import com.letmein.domain.game.repository.GameRepository
import com.letmein.domain.game.service.ScenarioFactory
import com.letmein.domain.visitor.aggregate.Visitor
import com.letmein.domain.visitor.repository.VisitorRepository

class StartGameUseCase(
    private val gameRepo: GameRepository,
    private val visitorRepo: VisitorRepository,
    private val conversationRepo: ConversationRepository,
    private val scenarioFactory: ScenarioFactory = ScenarioFactory(),
) {
    fun execute(): StartGameResult {
        val scenario = scenarioFactory.generate()
        val visitor = Visitor.create(
            scenario.identity, scenario.disguise, scenario.personality, scenario.emotionalState,
            arrivalAction = scenario.arrivalAction,
            backstory = scenario.backstory,
        )
        val game = Game.start(visitorId = visitor.id.value, scene = scenario.scene)
        val conversation = Conversation.create(gameId = game.id.value)

        gameRepo.save(game)
        visitorRepo.save(visitor)
        conversationRepo.save(conversation)

        return StartGameResult(
            gameId = game.id,
            scene = scenario.scene,
            firstAppearance = scenario.firstAppearance,
            arrivalAction = scenario.arrivalAction,
        )
    }
}
