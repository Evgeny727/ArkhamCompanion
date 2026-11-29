package com.arkhamcompanion.data.local.meta

import androidx.room3.ColumnInfo

data class FullPackEntity(
    val code: String,
    val cycleCode: String,
    val name: String,
    @ColumnInfo("real_name")
    val realName: String,
    val cycleName: String,
    val position: Int,
    val cyclePosition: Int,
    val official: Boolean,
    val reprint: Boolean,
    val chapter: Int?
)
