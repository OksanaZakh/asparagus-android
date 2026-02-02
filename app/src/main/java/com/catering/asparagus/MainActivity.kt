package com.catering.asparagus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.catering.asparagus.ui.AsparagusAppRoot
import com.catering.asparagus.ui.theme.AsparagusTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            AsparagusTheme {
                AsparagusAppRoot()
            }
        }
    }
}
