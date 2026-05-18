package com.tattoostudio.app.ui.screens.customers

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tattoostudio.app.data.db.entities.Customer
import com.tattoostudio.app.data.db.entities.Tattoo
import com.tattoostudio.app.data.db.entities.Appointment
import com.tattoostudio.app.ui.components.AppointmentCard
import com.tattoostudio.app.ui.components.TattooCard
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.AppointmentViewModel
import com.tattoostudio.app.viewmodel.CustomerViewModel
import com.tattoostudio.app.viewmodel.TattooViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Long,
    customerViewModel: CustomerViewModel,
    tattooViewModel: TattooViewModel,
    appointmentViewModel: AppointmentViewModel,
    onNavigateBack: () -> Unit,
    onEditCustomer: (Long) -> Unit,
    onTattooClick: (Long, Long) -> Unit,
    onAddTattoo: (Long) -> Unit,
    onARPreview: (Long) -> Unit,
    onAddAppointment: (Long) -> Unit
) {
    val customer by customerViewModel.selectedCustomer.collectAsState()
    val tattoos by tattooViewModel.tattoos.collectAsState()
    val appointments by appointmentViewModel.customerAppointments.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tattoos", "Appointments", "Details")

    LaunchedEffect(customerId) {
        customerViewModel.loadCustomer(customerId)
        tattooViewModel.setCustomerId(customerId)
        appointmentViewModel.setCustomerId(customerId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack)
    ) {
        TopAppBar(
            title = { Text(customer?.fullName ?: "", color = TextPrimary) },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AmberGold
                    )
                }
            },
            actions = {
                IconButton(onClick = { onEditCustomer(customerId) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AmberGold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        customer?.let { cust ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = InkCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(AmberGold.copy(alpha = 0.3f), AmberGold, AmberGold.copy(alpha = 0.3f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(InkSlate),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cust.profileImageUri.isNotEmpty()) {
                                AsyncImage(
                                    model = cust.profileImageUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    Icons.Default.Person,
                                    null,
                                    tint = AmberGold.copy(alpha = 0.5f),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (cust.phoneNumber.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(cust.phoneNumber, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                            if (cust.email.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(cust.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            if (cust.instagramHandle.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text("@${cust.instagramHandle}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = AmberGold,
            divider = { HorizontalDivider(color = InkBorder, thickness = 0.5.dp) },
            indicator = { tabPositions ->
                val currentTabPosition = tabPositions[selectedTab]
                val indicatorOffset by animateDpAsState(currentTabPosition.left)
                val indicatorWidth by animateDpAsState(currentTabPosition.width)
                Box(
                    Modifier
                        .offset(x = indicatorOffset)
                        .width(indicatorWidth)
                        .height(3.dp)
                        .background(AmberGold)
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) AmberGold else TextMuted,
                            fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> TattoosTab(
                tattoos = tattoos,
                customerId = customerId,
                onTattooClick = { onTattooClick(customerId, it) },
                onAddTattoo = { onAddTattoo(customerId) },
                onARPreview = onARPreview,
                tattooViewModel = tattooViewModel
            )
            1 -> AppointmentsTab(
                appointments = appointments,
                customer = customer,
                onAddAppointment = { onAddAppointment(customerId) }
            )
            2 -> DetailsTab(customer = customer)
        }
    }
}

@Composable
private fun TattoosTab(
    tattoos: List<Tattoo>,
    customerId: Long,
    onTattooClick: (Long) -> Unit,
    onAddTattoo: () -> Unit,
    onARPreview: (Long) -> Unit,
    tattooViewModel: TattooViewModel
) {
    if (tattoos.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    Icons.Default.Palette,
                    null,
                    tint = TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("No tattoos yet", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
                Text(
                    "Upload the first sketch for this client",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onAddTattoo,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, null, tint = InkBlack)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Tattoo", color = InkBlack)
                }
            }
        }
    } else {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tattoos.size) { index ->
                val tattoo = tattoos[index]
                TattooCard(
                    tattoo = tattoo,
                    onTap = { onTattooClick(tattoo.id) },
                    onEdit = { },
                    onDelete = { tattooViewModel.deleteTattoo(tattoo) },
                    onARPreview = { onARPreview(tattoo.id) }
                )
            }
        }
    }

    FloatingActionButton(
        onClick = onAddTattoo,
        modifier = Modifier.padding(20.dp),
        containerColor = AmberGold,
        contentColor = InkBlack,
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(Icons.Default.Add, "Add Tattoo")
    }
}

@Composable
private fun AppointmentsTab(
    appointments: List<Appointment>,
    customer: Customer?,
    onAddAppointment: () -> Unit
) {
    if (appointments.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    Icons.Default.CalendarMonth,
                    null,
                    tint = TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("No appointments", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
                Text(
                    "Schedule a session with this client",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onAddAppointment,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, null, tint = InkBlack)
                    Spacer(Modifier.width(8.dp))
                    Text("Schedule", color = InkBlack)
                }
            }
        }
    } else {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(appointments.size) { index ->
                AppointmentCard(
                    appointment = appointments[index],
                    customerName = customer?.fullName ?: ""
                )
            }
        }
    }

    FloatingActionButton(
        onClick = onAddAppointment,
        modifier = Modifier.padding(20.dp),
        containerColor = AmberGold,
        contentColor = InkBlack,
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(Icons.Default.Add, "Add Appointment")
    }
}

@Composable
private fun DetailsTab(customer: Customer?) {
    customer?.let { cust ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            if (cust.notes.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = InkCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            cust.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = InkCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Contact Info", style = MaterialTheme.typography.titleMedium, color = AmberGold)
                    Spacer(Modifier.height(12.dp))
                    DetailRow("Phone", cust.phoneNumber)
                    DetailRow("Email", cust.email)
                    DetailRow("Instagram", if (cust.instagramHandle.isNotEmpty()) "@${cust.instagramHandle}" else "")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    if (value.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
    }
}
