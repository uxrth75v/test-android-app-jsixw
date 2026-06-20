package com.just6weeks.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.just6weeks.app.ui.Just6WeeksApp
import com.just6weeks.app.ui.theme.Just6WeeksTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Just6WeeksTheme {
                Just6WeeksApp(viewModel = viewModel)
            }
        }
    }
}
