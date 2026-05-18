package com.tattoostudio.app.ui.screens.customers

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tattoostudio.app.data.db.entities.Customer
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCustomerScreen(
    customerId: Long?,
    viewModel: CustomerViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var instagramHandle by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf("") }

    val isEditing = customerId != null && customerId > 0

    LaunchedEffect(customerId) {
        if (isEditing) {
            viewModel.loadCustomer(customerId!!)
        }
    }

    LaunchedEffect(selectedCustomer) {
        selectedCustomer?.let { customer ->
            fullName = customer.fullName
            phoneNumber = customer.phoneNumber
            email = customer.email
            instagramHandle = customer.instagramHandle
            notes = customer.notes
            imageUri = customer.profileImageUri
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val takeFlags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(it, takeFlags)
            imageUri = it.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack)
    ) {
        // Top bar
        TopAppBar(
            title = {
                Text(
                    text = if (isEditing) "Edit Client" else "New Client",
                    color = TextPrimary
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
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
            // Photo picker
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(InkCard)
                    .border(2.dp, AmberGold.copy(alpha = 0.5f), CircleShape)
                    .clickable { imagePicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri.isNotEmpty()) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Profile photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.AddAPhoto,
                        contentDescription = "Add photo",
                        tint = AmberGold.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { imagePicker.launch("image/*") }) {
                Text(
                    "Add Photo",
                    color = AmberGold,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(Modifier.height(24.dp))

            // Form fields
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = formFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = formFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = formFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = instagramHandle,
                onValueChange = { instagramHandle = it },
                label = { Text("Instagram") },
                leadingIcon = {
                    Text("@", color = AmberGold, style = MaterialTheme.typography.titleMedium)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = formFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                leadingIcon = { Icon(Icons.Default.Notes, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = formFieldColors(),
                minLines = 3
            )

            Spacer(Modifier.height(32.dp))

            // Save button
            Button(
                onClick = {
                    if (fullName.isNotBlank()) {
                        val customer = Customer(
                            id = if (isEditing) customerId!! else 0,
                            fullName = fullName.trim(),
                            phoneNumber = phoneNumber.trim(),
                            email = email.trim(),
                            instagramHandle = instagramHandle.trim(),
                            notes = notes.trim(),
                            profileImageUri = imageUri
                        )
                        viewModel.saveCustomer(customer)
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                shape = RoundedCornerShape(14.dp),
                enabled = fullName.isNotBlank()
            ) {
                Text(
                    text = if (isEditing) "Update Client" else "Add Client",
                    color = InkBlack,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (isEditing) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        selectedCustomer?.let { viewModel.deleteCustomer(it) }
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                    shape = RoundedCornerShape(14.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(CrimsonRed.copy(alpha = 0.3f), CrimsonRed))
                    )
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Client", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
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
