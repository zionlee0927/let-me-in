package com.letmein.domain.visitor.vo

@JvmInline
value class Backstory(val value: String) {
    init {
        require(value.isNotBlank()) { "배경 스토리는 비어있을 수 없습니다" }
    }
}
