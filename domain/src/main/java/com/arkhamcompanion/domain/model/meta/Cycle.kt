package com.arkhamcompanion.domain.model.meta

data class Cycle(
    val code: String,
    val realName: String,
    val name: String,
    val position: Int,
    val official: Boolean,
    val chapter: Int?,
)
