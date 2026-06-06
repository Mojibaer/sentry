package com.example.sentry.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sentry.sensor.ShakeEffect
import java.text.DateFormat
import java.util.Date

@Composable
fun DetailScreen(
    email: String,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.factory(email))
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    ShakeEffect(enabled = state is DetailUiState.Loaded) {
        viewModel.refresh()
        android.widget.Toast.makeText(context, "Aktualisiere...", android.widget.Toast.LENGTH_SHORT).show()
    }

    when (val s = state) {
        is DetailUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is DetailUiState.Error -> Box(
            modifier = modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(s.message, color = MaterialTheme.colorScheme.error)
        }

        is DetailUiState.Loaded -> LoadedContent(modifier = modifier, state = s)
    }
}

@Composable
private fun LoadedContent(modifier: Modifier, state: DetailUiState.Loaded) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Header(email = state.email, checkedAt = state.checkedAt, isRefreshing = state.isRefreshing)
        Spacer(Modifier.height(16.dp))

        if (state.breaches.isEmpty()) {
            Text(
                text = "Keine Lecks gefunden — die Email ist sauber.",
                color = Color(0xFF1B5E20),
                fontWeight = FontWeight.SemiBold
            )
            return@Column
        }

        Text(
            text = "${state.breaches.size} betroffene Dienste",
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.breaches) { breach ->
                BreachRow(name = breach)
            }
        }
    }
}

@Composable
private fun Header(email: String, checkedAt: Long, isRefreshing: Boolean) {
    Column {
        Text(text = email, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            text = "Geprüft: ${formatDate(checkedAt)}",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "Schütteln aktualisiert die Daten",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )
        if (isRefreshing) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Aktualisiere...", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun BreachRow(name: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = logoUrlFor(name),
                contentDescription = name,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(text = name, fontWeight = FontWeight.Medium)
        }
    }
}

private fun logoUrlFor(breachName: String): String {
    val slug = breachName.lowercase()
        .replace(" ", "")
        .replace("-", "")
        .replace("_", "")
    return "https://logo.clearbit.com/$slug.com"
}

private fun formatDate(timestamp: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(timestamp))
