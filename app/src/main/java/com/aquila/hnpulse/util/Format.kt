package com.aquila.hnpulse.util

import java.net.URI

fun timeAgo(epochSec: Long, nowSec: Long = System.currentTimeMillis() / 1000): String {
    val d = (nowSec - epochSec).coerceAtLeast(0)
    return when {
        d < 60 -> "just now"
        d < 3600 -> "${d / 60}m ago"
        d < 86400 -> "${d / 3600}h ago"
        else -> "${d / 86400}d ago"
    }
}

fun hostOf(url: String?): String? =
    url?.let { runCatching { URI(it).host }.getOrNull()?.removePrefix("www.") }
