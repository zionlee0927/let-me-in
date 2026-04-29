package com.letmein.domain.visitor.port

import com.letmein.domain.visitor.vo.DepartureResult
import com.letmein.domain.visitor.vo.VisitorContext
import com.letmein.domain.visitor.vo.VisitorReaction

interface VisitorMindPort {
    fun respond(context: VisitorContext): VisitorReaction
    fun generateDepartureAction(context: VisitorContext): DepartureResult
}
