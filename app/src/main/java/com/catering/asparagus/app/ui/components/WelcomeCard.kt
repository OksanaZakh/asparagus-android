package com.catering.asparagus.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.theme.GreenDark
import com.catering.asparagus.app.ui.theme.GreenMid

@Composable
fun WelcomeCard(
    userName: String,
    schoolName: String,
    balanceText: String,
    onTopUp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GreenMid, MaterialTheme.shapes.medium)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.welcome_greeting, userName),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            if (schoolName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = schoolName,
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.welcome_balance, balanceText),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Button(
            onClick = onTopUp,
            colors = ButtonDefaults.buttonColors(containerColor = GreenDark)
        ) {
            Text(stringResource(R.string.menu_top_up), color = Color.White)
        }
    }
}
