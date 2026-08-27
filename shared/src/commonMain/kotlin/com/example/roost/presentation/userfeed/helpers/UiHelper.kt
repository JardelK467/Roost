package com.example.roost.presentation.userfeed.helpers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

fun timeAgo(instant: Instant, now: Instant = Clock.System.now()): String {
    val elapsed = now - instant
    if (elapsed.isNegative()) return "just now"

    val seconds = elapsed.inWholeSeconds
    val minutes = elapsed.inWholeMinutes
    val hours = elapsed.inWholeHours
    val days = elapsed.inWholeDays
    val weeks = days / 7
    val months = days / 30
    val years = days / 365

    return when {
        seconds < 60 -> "just now"
        minutes < 60 -> "${minutes}${if (minutes == 1L) " minute" else " minutes"} ago"
        hours < 24 -> "${hours}${if (hours == 1L) " hour" else " hours"} ago"
        days < 7 -> "${days}${if (days == 1L) " day" else " days"} ago"
        weeks < 5 -> "${weeks}${if (weeks == 1L) " week" else " weeks"} ago"
        months < 12 -> "${months}${if (months == 1L) " month" else " months"} ago"
        else -> "${years}${if (years == 1L) " year" else " years"} ago"
    }
}


@Composable
fun rememberTimeAgo(instant: Instant, tickInterval: kotlin.time.Duration = 30.seconds): String {
    val text by produceState(initialValue = timeAgo(instant), instant) {
        while (true) {
            value = timeAgo(instant)
            delay(tickInterval)
        }
    }
    return text
}

val NAME_REGEX = Regex("^[A-Za-zÀ-ÖØ-öø-ÿ'’-]+(?:\\s[A-Za-zÀ-ÖØ-öø-ÿ'’-]+)*$")
val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

val TWO_PANE_BREAKPOINT = 840.dp
val CONTENT_MAX_WIDTH = 1100.dp
fun validateName(name: String): String? = when {
    name.isBlank() -> "Name is required"
    name.trim().length < 2 -> "Name is too short"
    !NAME_REGEX.matches(name.trim()) -> "Use letters, spaces, or hyphens only"
    else -> null
}

fun validateEmail(email: String): String? = when {
    email.isBlank() -> "Email is required"
    !EMAIL_REGEX.matches(email.trim()) -> "Enter a valid email address"
    else -> null
}
