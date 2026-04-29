package com.letmein.domain.visitor.vo

data class ArrivalAction(val description: String) {
    init {
        require(description.isNotBlank()) { "도착 행동은 비어있을 수 없습니다" }
    }
}
