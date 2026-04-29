package com.letmein.domain.visitor.vo

data class Personality(val description: String) {
    init {
        require(description.isNotBlank()) { "성격 설명은 비어있을 수 없습니다" }
    }
}
