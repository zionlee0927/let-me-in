package com.letmein.domain.conversation.vo

data class Dialogue(
    val speaker: Speaker,
    val message: String,
    val turnNumber: Int,
) {
    init {
        require(message.isNotBlank()) { "메시지는 비어있을 수 없습니다" }
        require(turnNumber > 0) { "턴 번호는 1 이상이어야 합니다" }
    }
}
