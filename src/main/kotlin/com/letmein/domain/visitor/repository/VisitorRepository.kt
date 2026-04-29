package com.letmein.domain.visitor.repository

import com.letmein.domain.visitor.aggregate.Visitor
import com.letmein.domain.visitor.vo.VisitorId

interface VisitorRepository {
    fun save(visitor: Visitor)
    fun findById(id: VisitorId): Visitor?
}
