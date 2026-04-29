package com.letmein.application.game

import com.letmein.domain.game.vo.GameId
import com.letmein.domain.game.vo.Scene
import com.letmein.domain.visitor.vo.ArrivalAction
import com.letmein.domain.visitor.vo.FirstAppearance

data class StartGameResult(
    val gameId: GameId,
    val scene: Scene,
    val firstAppearance: FirstAppearance,
    val arrivalAction: ArrivalAction,
)
