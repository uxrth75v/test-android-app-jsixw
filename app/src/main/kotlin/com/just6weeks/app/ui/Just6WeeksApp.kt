package com.just6weeks.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.just6weeks.app.AppViewModel
import com.just6weeks.app.ui.screens.FinalTestScreen
import com.just6weeks.app.ui.screens.HomeScreen
import com.just6weeks.app.ui.screens.OnboardingScreen
import com.just6weeks.app.ui.screens.ProgramScreen
import com.just6weeks.app.ui.screens.SessionScreen
import com.just6weeks.app.ui.screens.SettingsScreen

@Composable
fun Just6WeeksApp(viewModel: AppViewModel) {
    val progress by viewModel.progress.collectAsState()
    val sessions by viewModel.sessions.collectAsState()

    var destination by rememberSaveable(stateSaver = DestinationSaver) {
        mutableStateOf<Destination>(Destination.Home)
    }

    if (!progress.onboarded) {
        OnboardingScreen(
            onSubmit = { max ->
                viewModel.submitInitialMax(max)
            }
        )
        return
    }

    when (val dest = destination) {
        is Destination.Home -> HomeScreen(
            progress = progress,
            sessions = sessions,
            onStartNext = { session ->
                destination = Destination.SessionDetail(session.index)
            },
            onOpenProgram = { destination = Destination.Program },
            onOpenSettings = { destination = Destination.Settings },
            onOpenFinalTest = { destination = Destination.FinalTest }
        )

        is Destination.SessionDetail -> {
            val session = sessions.firstOrNull { it.index == dest.sessionIndex }
            if (session == null) {
                destination = Destination.Home
            } else {
                SessionScreen(
                    session = session,
                    onFinished = { reps ->
                        viewModel.completeSession(session.index, reps)
                        destination = Destination.Home
                    },
                    onCancel = { destination = Destination.Home }
                )
            }
        }

        is Destination.Program -> ProgramScreen(
            sessions = sessions,
            progress = progress,
            onBack = { destination = Destination.Home },
            onSelectSession = { idx -> destination = Destination.SessionDetail(idx) }
        )

        is Destination.FinalTest -> FinalTestScreen(
            existingResult = progress.finalTestReps,
            onSubmit = { reps ->
                viewModel.submitFinalTest(reps)
                destination = Destination.Home
            },
            onBack = { destination = Destination.Home }
        )

        is Destination.Settings -> SettingsScreen(
            progress = progress,
            onReset = {
                viewModel.resetProgram()
                destination = Destination.Home
            },
            onBack = { destination = Destination.Home }
        )

        is Destination.Onboarding -> OnboardingScreen(onSubmit = { viewModel.submitInitialMax(it) })
    }
}

private val DestinationSaver = androidx.compose.runtime.saveable.Saver<Destination, String>(
    save = { dest ->
        when (dest) {
            is Destination.Home -> "home"
            is Destination.Program -> "program"
            is Destination.FinalTest -> "final"
            is Destination.Settings -> "settings"
            is Destination.Onboarding -> "onboarding"
            is Destination.SessionDetail -> "session:${dest.sessionIndex}"
        }
    },
    restore = { raw ->
        when {
            raw == "home" -> Destination.Home
            raw == "program" -> Destination.Program
            raw == "final" -> Destination.FinalTest
            raw == "settings" -> Destination.Settings
            raw == "onboarding" -> Destination.Onboarding
            raw.startsWith("session:") -> Destination.SessionDetail(raw.substringAfter(":").toInt())
            else -> Destination.Home
        }
    }
)
