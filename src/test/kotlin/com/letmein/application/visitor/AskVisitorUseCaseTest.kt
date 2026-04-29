package com.letmein.application.visitor

import com.letmein.application.FakeConversationRepository
import com.letmein.application.FakeGameRepository
import com.letmein.application.FakeScenarioFactory
import com.letmein.application.FakeVisitorMind
import com.letmein.application.FakeVisitorRepository
import com.letmein.application.game.StartGameUseCase
import com.letmein.domain.game.vo.GameStatus
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AskVisitorUseCaseTest {

    private val gameRepo = FakeGameRepository()
    private val visitorRepo = FakeVisitorRepository()
    private val conversationRepo = FakeConversationRepository()
    private val visitorMind = FakeVisitorMind()

    private val startGame = StartGameUseCase(gameRepo, visitorRepo, conversationRepo, FakeScenarioFactory())
    private val sut = AskVisitorUseCase(gameRepo, visitorRepo, conversationRepo, visitorMind)

    @Test
    fun `플레이어가 질문하면 대화 기록되고 방문자 응답이 돌아온다`() {
        val gameId = startGame.execute().gameId

        val askResult = sut.execute(gameId, "누구요?")

        assertEquals("도와주세요...", askResult.reaction.message)
        val conversation = conversationRepo.findByGameId(gameId.value)!!
        assertEquals(2, conversation.dialogues.size)
        assertEquals("누구요?", conversation.dialogues[0].message)
        assertEquals("도와주세요...", conversation.dialogues[1].message)
    }

    @Test
    fun `방문자 인내심이 0이 되면 게임이 자동 종료된다`() {
        val gameId = startGame.execute().gameId

        var lastResult: AskResult? = null
        repeat(7) { lastResult = sut.execute(gameId, "질문 ${it + 1}") }

        val game = gameRepo.findById(gameId)!!
        assertEquals(GameStatus.VISITOR_LEFT, game.status)
        assertNotNull(lastResult?.departure)
        assertEquals("조용히 떠났다", lastResult?.departure?.description)
    }
}
