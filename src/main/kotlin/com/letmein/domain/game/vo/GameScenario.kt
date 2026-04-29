package com.letmein.domain.game.vo

import com.letmein.domain.game.vo.Scene
import com.letmein.domain.visitor.vo.*

data class GameScenario(
    val scene: Scene,
    val identity: Identity,
    val disguise: Disguise,
    val personality: Personality,
    val emotionalState: EmotionalState,
    val firstAppearance: FirstAppearance,
    val arrivalAction: ArrivalAction,
    val backstory: Backstory,
)
