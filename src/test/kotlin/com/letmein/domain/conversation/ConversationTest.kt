package com.letmein.domain.conversation

import com.letmein.domain.conversation.aggregate.Conversation
import com.letmein.domain.conversation.vo.Speaker
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConversationTest {

    @Test
    fun `대화를 생성하면 GameId를 가지고 비어있다`() {
        val conversation = Conversation.create(gameId = "game-1")

        assertEquals("game-1", conversation.gameId)
        assertTrue(conversation.dialogues.isEmpty())
    }

    @Test
    fun `대화를 추가하면 시간순으로 기록된다`() {
        val conversation = Conversation.create(gameId = "game-1")

        conversation.addDialogue(Speaker.RESIDENT, "누구요?")
        conversation.addDialogue(Speaker.VISITOR, "도와주세요...")

        assertEquals(2, conversation.dialogues.size)
        assertEquals(1, conversation.dialogues[0].turnNumber)
        assertEquals(2, conversation.dialogues[1].turnNumber)
        assertEquals(Speaker.RESIDENT, conversation.dialogues[0].speaker)
        assertEquals(Speaker.VISITOR, conversation.dialogues[1].speaker)
    }

    @Test
    fun `빈 메시지는 추가할 수 없다`() {
        val conversation = Conversation.create(gameId = "game-1")

        assertThrows<IllegalArgumentException> {
            conversation.addDialogue(Speaker.RESIDENT, "")
        }
        assertThrows<IllegalArgumentException> {
            conversation.addDialogue(Speaker.RESIDENT, "   ")
        }
    }
}
