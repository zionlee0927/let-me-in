package com.letmein.domain.game.vo

data class Scene(val description: String) {
    init {
        require(description.isNotBlank()) { "장면 설명은 비어있을 수 없습니다" }
    }
}
