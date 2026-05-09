package com.catering.asparagus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.catering.asparagus.app.ui.AsparagusAppRoot
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AsparagusTheme {
                AsparagusAppRoot()
            }
        }
    }
}
