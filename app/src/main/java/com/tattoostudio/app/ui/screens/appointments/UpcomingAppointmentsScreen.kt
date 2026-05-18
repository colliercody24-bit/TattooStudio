package com.tattoostudio.app.ui.screens.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tattoostudio.app.ui.components.AppointmentCard
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.AppointmentViewModel
import com.tattoostudio.app.viewmodel.CustomerViewModel
import kotlinx.coroutines.launch

@Composable
fun UpcomingAppointmentsScreen(
    appointmentViewModel: AppointmentViewModel,
    customerViewModel: CustomerViewModel,
    onCustomerClick: (Long) -> Unit
) {
    val appointments by appointmentViewModel.allUpcomingAppointments.collectAsState()
    val customers by customerViewModel.customers.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(InkSlate, InkCharcoal, InkBlack)
                    )
                )
                .padding(top = 48.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {
            Column {
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.displayLarge,
                    color = AmberGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Upcoming appointments & sessions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.alpha(0.7f)
                )
            }
        }

        if (appointments.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.EventBusy,
                        null,
                        tint = TextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "No upcoming appointments",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                    Text(
                        "Add appointments from a client's profile",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(appointments.size) { index ->
                    val appt = appointments[index]
                    val customerName = customers.find { it.id == appt.customerId }?.fullName ?: "Unknown"
                    AppointmentCard(
                        appointment = appt,
                        customerName = customerName,
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}
