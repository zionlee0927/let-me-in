package com.letmein.infrastructure

import com.letmein.domain.visitor.aggregate.Visitor
import com.letmein.domain.visitor.repository.VisitorRepository
import com.letmein.domain.visitor.vo.VisitorId

class InMemoryVisitorRepository : VisitorRepository {
    private val store = mutableMapOf<String, Visitor>()
    override fun save(visitor: Visitor) { store[visitor.id.value] = visitor }
    override fun findById(id: VisitorId) = store[id.value]
}
