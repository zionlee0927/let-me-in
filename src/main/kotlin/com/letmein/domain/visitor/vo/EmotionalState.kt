package com.letmein.domain.visitor.vo

data class EmotionalState(
    val patience: Int,
    val alertness: Int,
    val desperation: Int,
) {
    init {
        require(patience in 0..10) { "인내심은 0~10 사이여야 합니다" }
        require(alertness in 1..10) { "경계심은 1~10 사이여야 합니다" }
        require(desperation in 1..10) { "절박함은 1~10 사이여야 합니다" }
    }

    fun withDelta(patienceDelta: Int, alertnessDelta: Int, desperationDelta: Int): EmotionalState =
        EmotionalState(
            patience = (patience + patienceDelta).coerceIn(0, 10),
            alertness = (alertness + alertnessDelta).coerceIn(1, 10),
            desperation = (desperation + desperationDelta).coerceIn(1, 10),
        )
}
