package com.just6weeks.app.ui

sealed class Destination {
    data object Onboarding : Destination()
    data object Home : Destination()
    data class SessionDetail(val sessionIndex: Int) : Destination()
    data object Program : Destination()
    data object FinalTest : Destination()
    data object Settings : Destination()
}
