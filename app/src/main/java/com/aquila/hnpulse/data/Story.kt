package com.aquila.hnpulse.data

import kotlinx.serialization.Serializable

@Serializable
data class Story(
    val id: Int,
    val title: String = "",
    val by: String? = null,
    val score: Int = 0,
    val url: String? = null,
    val time: Long = 0L,
    val descendants: Int = 0,
)
