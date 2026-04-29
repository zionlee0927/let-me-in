package com.letmein.domain.game.vo

import com.letmein.domain.visitor.vo.DepartureResult
import com.letmein.domain.visitor.vo.VisitorReaction

sealed class ConversationResult {
    data class Continued(val reaction: VisitorReaction) : ConversationResult()
    data class VisitorLeft(val reaction: VisitorReaction, val departure: DepartureResult) : ConversationResult()
}
