package com.letmein.domain.visitor.aggregate

import com.letmein.domain.game.vo.Judgment
import com.letmein.domain.visitor.vo.*
import java.util.UUID

class Visitor private constructor(
    val id: VisitorId,
    val identity: Identity,
    val disguise: Disguise,
    val personality: Personality,
    val arrivalAction: ArrivalAction,
    val backstory: Backstory,
    emotionalState: EmotionalState,
) {
    var emotionalState: EmotionalState = emotionalState
        private set

    var hasLeft: Boolean = false
        private set

    companion object {
        fun create(
            identity: Identity,
            disguise: Disguise,
            personality: Personality,
            emotionalState: EmotionalState,
            arrivalAction: ArrivalAction,
            backstory: Backstory,
        ): Visitor {
            require(emotionalState.patience >= 5) { "방문자의 초기 인내심은 5 이상이어야 합니다" }
            return Visitor(
                id = VisitorId(UUID.randomUUID().toString()),
                identity = identity,
                disguise = disguise,
                personality = personality,
                arrivalAction = arrivalAction,
                backstory = backstory,
                emotionalState = emotionalState,
            )
        }
    }

    private fun checkPatience() {
        if (emotionalState.patience <= 0) hasLeft = true
    }

    fun applyEmotionChange(patienceDelta: Int, alertnessDelta: Int, desperationDelta: Int) {
        check(!hasLeft) { "이미 떠난 방문자는 감정 변화가 불가합니다" }
        emotionalState = emotionalState.withDelta(patienceDelta, alertnessDelta, desperationDelta)
        checkPatience()
    }

    fun revealIdentity(): Judgment {
        val isFriendly = identity in listOf(Identity.SOUTH_KOREAN_SOLDIER, Identity.REFUGEE)
        return Judgment(isFriendly)
    }

    fun prepareContext(
        sceneDescription: String,
        dialogueHistory: List<String>,
        playerMessage: String,
    ): VisitorContext {
        return VisitorContext(
            identity = identity,
            disguise = disguise,
            backstory = backstory,
            personality = personality,
            emotionalState = emotionalState,
            sceneDescription = sceneDescription,
            dialogueHistory = dialogueHistory,
            playerMessage = playerMessage,
        )
    }

    fun react(patienceDelta: Int, alertnessDelta: Int, desperationDelta: Int) {
        applyEmotionChange(patienceDelta, alertnessDelta, desperationDelta)
    }
}
