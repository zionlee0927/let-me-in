package com.letmein.domain.visitor

import com.letmein.domain.visitor.aggregate.Visitor
import com.letmein.domain.visitor.vo.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VisitorTest {

    private fun createVisitor(
        identity: Identity = Identity.SOUTH_KOREAN_SOLDIER,
        disguise: Disguise = Disguise.REFUGEE,
        personality: Personality = Personality("겁이 많다"),
        emotionalState: EmotionalState = EmotionalState(patience = 7, alertness = 3, desperation = 5),
        arrivalAction: ArrivalAction = ArrivalAction("피를 흘리며 문을 두드린다"),
        backstory: Backstory = Backstory("화천에서 피난 온 농부"),
    ) = Visitor.create(identity, disguise, personality, emotionalState, arrivalAction, backstory)

    @Test
    fun `방문자를 생성하면 정체, 위장, 성격, 감정상태를 가진다`() {
        val visitor = createVisitor(
            identity = Identity.SOUTH_KOREAN_SOLDIER,
            disguise = Disguise.REFUGEE,
        )

        assertEquals(Identity.SOUTH_KOREAN_SOLDIER, visitor.identity)
        assertEquals(Disguise.REFUGEE, visitor.disguise)
        assertFalse(visitor.hasLeft)
    }

    @Test
    fun `초기 인내심이 5 미만이면 생성 실패한다`() {
        assertThrows<IllegalArgumentException> {
            createVisitor(emotionalState = EmotionalState(patience = 4, alertness = 3, desperation = 5))
        }
    }

    @Test
    fun `감정 변화 후 인내심이 0 이하면 떠남 처리된다`() {
        val visitor = createVisitor(
            emotionalState = EmotionalState(patience = 5, alertness = 3, desperation = 5),
        )

        visitor.applyEmotionChange(patienceDelta = -6, alertnessDelta = 0, desperationDelta = 0)

        assertTrue(visitor.hasLeft)
    }

    @Test
    fun `이미 떠난 방문자는 감정 변화 불가`() {
        val visitor = createVisitor(
            emotionalState = EmotionalState(patience = 5, alertness = 3, desperation = 5),
        )
        visitor.applyEmotionChange(patienceDelta = -6, alertnessDelta = 0, desperationDelta = 0)

        assertThrows<IllegalStateException> {
            visitor.applyEmotionChange(patienceDelta = 1, alertnessDelta = 0, desperationDelta = 0)
        }
    }

    @Test
    fun `국군 탈출병은 아군이다`() {
        val visitor = createVisitor(identity = Identity.SOUTH_KOREAN_SOLDIER, disguise = Disguise.SOUTH_KOREAN_SOLDIER)
        assertTrue(visitor.revealIdentity().isFriendly)
    }

    @Test
    fun `피난민은 아군이다`() {
        val visitor = createVisitor(identity = Identity.REFUGEE)
        assertTrue(visitor.revealIdentity().isFriendly)
    }

    @Test
    fun `인민군 위장은 적군이다`() {
        val visitor = createVisitor(identity = Identity.NORTH_KOREAN_DISGUISED)
        assertFalse(visitor.revealIdentity().isFriendly)
    }

    @Test
    fun `빨치산은 적군이다`() {
        val visitor = createVisitor(identity = Identity.PARTISAN)
        assertFalse(visitor.revealIdentity().isFriendly)
    }

    @Test
    fun `중공군 낙오병은 적군이다`() {
        val visitor = createVisitor(identity = Identity.CHINESE_STRAGGLER)
        assertFalse(visitor.revealIdentity().isFriendly)
    }
}
