package com.tattoostudio.app.ui.screens.tattoos

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tattoostudio.app.data.db.entities.Tattoo
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.TattooViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadTattooScreen(
    customerId: Long,
    tattooViewModel: TattooViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var bodyPlacement by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf("") }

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
        TopAppBar(
            title = { Text("Upload Tattoo", color = TextPrimary) },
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
            // Image picker area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(InkCard)
                    .border(
                        1.dp,
                        AmberGold.copy(alpha = if (imageUri.isNotEmpty()) 0.3f else 0.6f),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { imagePicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri.isNotEmpty()) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Tattoo sketch",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Overlay with "change" hint
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Tap to change image",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CloudUpload,
                            null,
                            tint = AmberGold.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Tap to upload sketch or photo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            "Supports JPG, PNG, HEIC",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tattoo Title") },
                leadingIcon = { Icon(Icons.Default.Palette, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = uploadFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                leadingIcon = { Icon(Icons.Default.Description, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = uploadFieldColors(),
                minLines = 2
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = bodyPlacement,
                onValueChange = { bodyPlacement = it },
                label = { Text("Body Placement (e.g. left forearm)") },
                leadingIcon = { Icon(Icons.Default.AccessibilityNew, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = uploadFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = style,
                onValueChange = { style = it },
                label = { Text("Style (e.g. traditional, realism)") },
                leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = AmberGold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = uploadFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (title.isNotBlank() && imageUri.isNotEmpty()) {
                        val tattoo = Tattoo(
                            customerId = customerId,
                            title = title.trim(),
                            description = description.trim(),
                            imageUri = imageUri,
                            bodyPlacement = bodyPlacement.trim(),
                            style = style.trim(),
                            status = "idea"
                        )
                        tattooViewModel.saveTattoo(tattoo)
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                shape = RoundedCornerShape(14.dp),
                enabled = title.isNotBlank() && imageUri.isNotEmpty()
            ) {
                Icon(Icons.Default.Check, null, tint = InkBlack, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Tattoo", color = InkBlack, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun uploadFieldColors() = OutlinedTextFieldDefaults.colors(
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
