package com.letmein.application.visitor

import com.letmein.domain.visitor.vo.DepartureResult
import com.letmein.domain.visitor.vo.VisitorReaction

data class AskResult(
    val reaction: VisitorReaction,
    val departure: DepartureResult? = null,
)
