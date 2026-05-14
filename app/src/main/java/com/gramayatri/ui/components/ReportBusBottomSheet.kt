package com.gramayatri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gramayatri.R
import com.gramayatri.data.model.StopUiState
import com.gramayatri.ui.theme.*

/**
 * Bottom sheet that lets the user:
 *  1. Confirm/set their display name (persisted via DataStore).
 *  2. Pick which stop the bus is currently at.
 *  3. Submit the live ping.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBusBottomSheet(
    stops: List<StopUiState>,
    savedUsername: String,
    onDismiss: () -> Unit,
    onSubmit: (atStopId: String, username: String) -> Unit
) {
    var name by remember { mutableStateOf(savedUsername) }
    var selectedStopId by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BlackHero,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 32.dp)) {

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DirectionsBus,
                    contentDescription = null,
                    tint = Orange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.report_bus_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = CardWhite,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            // Username field
            Text(
                text = stringResource(R.string.your_name_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextGhost
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.name_placeholder), color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null, tint = TextGhost)
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Orange,
                    unfocusedBorderColor = BorderLight,
                    focusedTextColor     = CardWhite,
                    unfocusedTextColor   = CardWhite,
                    cursorColor          = Orange
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            // Stop picker
            Text(
                text = stringResource(R.string.select_stop_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextGhost
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(stops) { s ->
                    val selected = s.stopId == selectedStopId
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) Orange.copy(alpha = 0.12f) else AppSurface.copy(alpha = 0.1f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedStopId = s.stopId }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = s.stop.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) Orange else CardWhite,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Orange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Submit button
            Button(
                onClick = {
                    val stopId = selectedStopId ?: return@Button
                    val uname = name.trim().ifBlank { "Anonymous" }
                    onSubmit(stopId, uname)
                    onDismiss()
                },
                enabled = selectedStopId != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    contentColor   = CardWhite,
                    disabledContainerColor = BorderLight.copy(alpha = 0.3f),
                    disabledContentColor   = TextMuted
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.submit_ping),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
