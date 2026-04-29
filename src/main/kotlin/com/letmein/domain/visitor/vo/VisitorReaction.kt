package com.letmein.domain.visitor.vo

data class VisitorReaction(
    val message: String,
    val appearance: String,
    val patienceDelta: Int,
    val alertnessDelta: Int,
    val desperationDelta: Int,
)
