package com.example.sentry.ui.check

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CheckScreen(
    modifier: Modifier = Modifier,
    onOpenDetail: (String) -> Unit,
    viewModel: CheckViewModel = viewModel(factory = CheckViewModel.Factory)
) {
    val email by viewModel.email.collectAsState()
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Email auf Datenlecks prüfen",
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = email,
            onValueChange = viewModel::onEmailChange,
            label = { Text("Email-Adresse") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            )
        )

        Button(
            onClick = viewModel::check,
            enabled = state !is CheckUiState.Loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Prüfen")
        }

        Spacer(Modifier.height(8.dp))

        ResultArea(state = state, onOpenDetail = onOpenDetail)
    }
}

@Composable
private fun ResultArea(state: CheckUiState, onOpenDetail: (String) -> Unit) {
    when (state) {
        CheckUiState.Idle -> Unit

        CheckUiState.Loading -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }

        CheckUiState.Clean -> ResultCard(
            color = Color(0xFF1B5E20),
            title = "Keine Lecks gefunden",
            subtitle = "Diese Email erscheint in keinem bekannten Leak."
        )

        is CheckUiState.Found -> ResultCard(
            color = Color(0xFFB71C1C),
            title = "${state.breaches.size} Leck(s) gefunden",
            subtitle = "Tippe für Details",
            onClick = { onOpenDetail(state.email) }
        )

        is CheckUiState.Error -> ResultCard(
            color = Color(0xFF6D4C00),
            title = "Konnte nicht prüfen",
            subtitle = state.message
        )
    }
}

@Composable
private fun ResultCard(
    color: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    val baseModifier = Modifier.fillMaxWidth()
    val clickable = if (onClick != null) baseModifier.clickable(onClick = onClick) else baseModifier
    Card(
        modifier = clickable,
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, color = Color.White)
        }
    }
}
