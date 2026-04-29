package com.letmein.application.game

import com.letmein.application.FakeConversationRepository
import com.letmein.application.FakeGameRepository
import com.letmein.application.FakeScenarioFactory
import com.letmein.application.FakeVisitorMind
import com.letmein.application.FakeVisitorRepository
import com.letmein.application.visitor.AskVisitorUseCase
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class GetGameSummaryQueryTest {

    private val gameRepo = FakeGameRepository()
    private val visitorRepo = FakeVisitorRepository()
    private val conversationRepo = FakeConversationRepository()

    private val startGame = StartGameUseCase(gameRepo, visitorRepo, conversationRepo, FakeScenarioFactory())
    private val askVisitor = AskVisitorUseCase(gameRepo, visitorRepo, conversationRepo, FakeVisitorMind())
    private val sut = GetGameSummaryQuery(gameRepo, conversationRepo)

    @Test
    fun `게임 요약을 조회할 수 있다`() {
        val gameId = startGame.execute().gameId
        askVisitor.execute(gameId, "누구요?")

        val summary = sut.execute(gameId)

        assertEquals(1, summary.turnCount)
        assertEquals(2, summary.dialogues.size)
    }
}
