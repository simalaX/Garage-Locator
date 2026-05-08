package com.garagelocator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Simple in-memory user session.
 * RegisterScreen writes to this on sign-up; HomeScreen and ProfileScreen read from it.
 * Resets when the process is killed (i.e. after logout).
 */
object UserSession {
    var fullName: String by mutableStateOf("")
    var email:    String by mutableStateOf("")
    var phone:    String by mutableStateOf("")

    /** Initials for the avatar, e.g. "Simala Watts" → "SW" */
    val initials: String
        get() = fullName
            .trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "?" }

    /** First name only, for the greeting */
    val firstName: String
        get() = fullName.trim().split(" ").firstOrNull() ?: fullName

    fun clear() {
        fullName = ""
        email    = ""
        phone    = ""
    }
}