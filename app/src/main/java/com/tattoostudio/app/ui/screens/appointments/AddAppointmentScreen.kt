package com.tattoostudio.app.ui.screens.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tattoostudio.app.data.db.entities.Appointment
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.AppointmentViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppointmentScreen(
    customerId: Long,
    appointmentViewModel: AppointmentViewModel,
    onNavigateBack: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var durationMinutes by remember { mutableStateOf("60") }
    var notes by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Keep time, change date
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = selectedDate
                        }
                        val newCal = Calendar.getInstance().apply {
                            timeInMillis = millis
                            set(Calendar.HOUR_OF_DAY, cal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, cal.get(Calendar.MINUTE))
                        }
                        selectedDate = newCal.timeInMillis
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = AmberGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = InkCard)
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = Calendar.getInstance().apply { timeInMillis = selectedDate }
                .get(Calendar.HOUR_OF_DAY),
            initialMinute = Calendar.getInstance().apply { timeInMillis = selectedDate }
                .get(Calendar.MINUTE),
            is24Hour = false
        )
        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = {
                val cal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                cal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                cal.set(Calendar.MINUTE, timePickerState.minute)
                selectedDate = cal.timeInMillis
                showTimePicker = false
            },
            colors = TimePickerDefaults.colors(
                clockDialColor = InkCard,
                clockDialSelectedContentColor = AmberGold,
                clockDialUnselectedContentColor = TextSecondary,
                selectorColor = AmberGold,
                timeSelectorSelectedContainerColor = AmberGold.copy(alpha = 0.2f),
                timeSelectorUnselectedContainerColor = InkSlate
            )
        ) {
            TimePicker(state = timePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack)
    ) {
        TopAppBar(
            title = { Text("Schedule Appointment", color = TextPrimary) },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        null,
                        tint = AmberGold
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Date picker
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = InkCard),
                onClick = { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, null, tint = AmberGold, modifier = Modifier.size(24.dp))
                    Column {
                        Text("Date", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        Text(
                            dateFormat.format(Date(selectedDate)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Time picker
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = InkCard),
                onClick = { showTimePicker = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Schedule, null, tint = AmberGold, modifier = Modifier.size(24.dp))
                    Column {
                        Text("Time", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        Text(
                            timeFormat.format(Date(selectedDate)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Duration
            OutlinedTextField(
                value = durationMinutes,
                onValueChange = { durationMinutes = it.filter { c -> c.isDigit() } },
                label = { Text("Duration (minutes)") },
                leadingIcon = { Icon(Icons.Default.Timer, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (e.g., discussed via text)") },
                leadingIcon = { Icon(Icons.Default.Chat, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors(),
                minLines = 3
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    val appointment = Appointment(
                        customerId = customerId,
                        dateTime = selectedDate,
                        durationMinutes = durationMinutes.toIntOrNull() ?: 60,
                        notes = notes.trim()
                    )
                    appointmentViewModel.saveAppointment(appointment)
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Check, null, tint = InkBlack, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Schedule", color = InkBlack, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AmberGold.copy(alpha = 0.7f),
    unfocusedBorderColor = InkBorder,
    focusedLabelColor = AmberGold,
    unfocusedLabelColor = TextMuted,
    focusedLeadingIconColor = AmberGold,
    unfocusedLeadingIconColor = TextMuted,
    focusedContainerColor = InkCard,
    unfocusedContainerColor = InkCard,
    cursorColor = AmberGold,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)
