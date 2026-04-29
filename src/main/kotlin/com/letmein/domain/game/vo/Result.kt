package com.letmein.domain.game.vo

enum class Result {
    SAFE_OPEN,      // 아군 열어줌 → 성공
    DANGEROUS_OPEN, // 적군 열어줌 → 위험
    GUILTY_REFUSE,  // 아군 거부 → 죄책감
    SAFE_REFUSE,    // 적군 거부 → 생존
}
