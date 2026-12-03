package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NexonBlackSurface
import com.example.ui.theme.NexonBlackSurfaceVariant
import com.example.ui.theme.NexonBlueContainer
import com.example.ui.theme.NexonCyanBlue
import com.example.ui.theme.NexonElectricBlue
import com.example.ui.theme.NexonInkWhite
import com.example.ui.theme.NexonOnlineGreen
import com.example.ui.theme.NexonOutlineBlue

@Composable
fun ApiKeyDialog(
    currentApiKey: String,
    onDismiss: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit
) {
    var apiKeyInput by remember(currentApiKey) { mutableStateOf(currentApiKey) }
    var showKey by remember { mutableStateOf(false) }
    val hasCustomKey = currentApiKey.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexonBlackSurface,
        titleContentColor = Color.White,
        textContentColor = NexonInkWhite,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = NexonElectricBlue,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "Gemini API Key (Optional)",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexonBlueContainer.copy(alpha = 0.75f),
                    border = BorderStroke(
                        1.dp,
                        if (hasCustomKey) NexonElectricBlue else NexonOnlineGreen.copy(alpha = 0.75f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (hasCustomKey) NexonCyanBlue else NexonOnlineGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasCustomKey) {
                                "Using your custom Gemini API key. Clear it anytime to switch back to built-in Nexon AI."
                            } else {
                                "Built-in Nexon AI is already active & working! Adding your own Gemini API key is completely optional."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = NexonInkWhite
                        )
                    }
                }

                Text(
                    text = "अपनी खुद की Gemini API Key जोड़ें (वैकल्पिक) या डिफ़ॉल्ट Nexon AI का उपयोग जारी रखें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = { Text("Paste Gemini API Key (AIza...)") },
                    placeholder = { Text("Optional personal key") },
                    singleLine = true,
                    visualTransformation = if (showKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = if (showKey) "Hide API key" else "Show API key",
                                tint = NexonCyanBlue
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexonElectricBlue,
                        unfocusedBorderColor = NexonOutlineBlue,
                        focusedContainerColor = NexonBlackSurfaceVariant,
                        unfocusedContainerColor = NexonBlackSurfaceVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = NexonCyanBlue
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("api_key_input")
                )

                if (hasCustomKey) {
                    OutlinedButton(
                        onClick = {
                            onClearApiKey()
                            onDismiss()
                        },
                        border = BorderStroke(1.dp, NexonCyanBlue.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_api_key_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = NexonCyanBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Remove Key & Use Built-in AI",
                            color = NexonCyanBlue,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = apiKeyInput.trim()
                    if (trimmed.isEmpty()) {
                        onClearApiKey()
                    } else {
                        onSaveApiKey(trimmed)
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NexonElectricBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_api_key_button")
            ) {
                Text(
                    text = if (apiKeyInput.isBlank() && hasCustomKey) "Use Built-in AI" else "Save Key",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cancel_api_key_button")
            ) {
                Text("Close", color = NexonCyanBlue)
            }
        }
    )
}
