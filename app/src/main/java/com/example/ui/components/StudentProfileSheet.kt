package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.EducationBoard
import com.example.data.model.EducationalCurator
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import com.example.ui.theme.NexonBlackSurface
import com.example.ui.theme.NexonBlackSurfaceVariant
import com.example.ui.theme.NexonBlueContainer
import com.example.ui.theme.NexonCyanBlue
import com.example.ui.theme.NexonElectricBlue
import com.example.ui.theme.NexonInkWhite
import com.example.ui.theme.NexonOnlineGreen
import com.example.ui.theme.NexonOutlineBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudentProfileSheet(
    currentProfile: StudentProfile,
    hasCustomApiKey: Boolean,
    onDismiss: () -> Unit,
    onSaveProfile: (StudentProfile) -> Unit,
    onOpenApiKeyDialog: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedClass by remember(currentProfile) { mutableIntStateOf(currentProfile.classLevel) }
    var selectedBoard by remember(currentProfile) { mutableStateOf(currentProfile.board) }
    var selectedLanguage by remember(currentProfile) { mutableStateOf(currentProfile.language) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NexonBlackSurface,
        contentColor = NexonInkWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IaioChakraAvatar(size = 40.dp)
                Column {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                append("Nexon ")
                            }
                            withStyle(SpanStyle(color = NexonElectricBlue, fontWeight = FontWeight.ExtraBold)) {
                                append("Ai")
                            }
                            withStyle(SpanStyle(color = NexonCyanBlue, fontWeight = FontWeight.SemiBold)) {
                                append(" • Settings")
                            }
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Learning Mode & Gemini API Key Settings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TricolourAccentStrip(height = 2.5.dp)

            // Single Gemini API Key option inside Settings
            Surface(
                onClick = onOpenApiKeyDialog,
                shape = RoundedCornerShape(16.dp),
                color = NexonBlackSurfaceVariant,
                border = BorderStroke(
                    1.2.dp,
                    if (hasCustomApiKey) NexonElectricBlue else NexonOutlineBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_api_key_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NexonBlueContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = NexonElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Gemini API Key",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (hasCustomApiKey) {
                                "Custom Gemini API key active"
                            } else {
                                "Built-in AI ready • Tap to add personal key"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasCustomApiKey) NexonCyanBlue else NexonOnlineGreen
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Manage Gemini API Key",
                        tint = NexonCyanBlue
                    )
                }
            }

            HorizontalDivider(color = NexonOutlineBlue.copy(alpha = 0.45f))

            // 1. Class 1 to 12 selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = NexonCyanBlue
                    )
                    Text(
                        text = "Select Class (कक्षा चुनें) • ${
                            EducationalCurator.classStageLabel(selectedClass, selectedLanguage)
                        }",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..12).chunked(4).forEach { rowClasses ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowClasses.forEach { cls ->
                                val isSelected = selectedClass == cls
                                Surface(
                                    onClick = { selectedClass = cls },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) NexonElectricBlue else NexonBlackSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) NexonCyanBlue else NexonOutlineBlue.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("class_chip_$cls")
                                ) {
                                    BoxAlignmentCenter {
                                        Text(
                                            text = "Class $cls",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) Color.White else NexonInkWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Education Board selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Education Board (बोर्ड चुनें)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EducationBoard.entries.forEach { board ->
                        val selected = selectedBoard == board
                        FilterChip(
                            selected = selected,
                            onClick = { selectedBoard = board },
                            label = {
                                Text(
                                    text = if (selectedLanguage == StudyLanguage.HINDI) {
                                        board.hindiName
                                    } else {
                                        board.displayName
                                    }
                                )
                            },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NexonBlackSurfaceVariant,
                                labelColor = NexonInkWhite,
                                selectedContainerColor = NexonBlueContainer,
                                selectedLabelColor = NexonCyanBlue,
                                selectedLeadingIconColor = NexonCyanBlue
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = NexonOutlineBlue.copy(alpha = 0.6f),
                                selectedBorderColor = NexonElectricBlue
                            ),
                            modifier = Modifier.testTag("board_chip_${board.code}")
                        )
                    }
                }
            }

            // 3. Language preference
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = NexonElectricBlue
                    )
                    Text(
                        text = "Response Language (भाषा माध्यम)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudyLanguage.entries.forEach { lang ->
                        val selected = selectedLanguage == lang
                        FilterChip(
                            selected = selected,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang.labelEn) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NexonBlackSurfaceVariant,
                                labelColor = NexonInkWhite,
                                selectedContainerColor = NexonBlueContainer,
                                selectedLabelColor = NexonCyanBlue,
                                selectedLeadingIconColor = NexonCyanBlue
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = NexonOutlineBlue.copy(alpha = 0.6f),
                                selectedBorderColor = NexonElectricBlue
                            ),
                            modifier = Modifier.testTag("lang_chip_${lang.code}")
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onSaveProfile(
                        StudentProfile(
                            classLevel = selectedClass,
                            board = selectedBoard,
                            language = selectedLanguage
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NexonElectricBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button")
            ) {
                Text(
                    text = "Save Settings • Class $selectedClass (${selectedBoard.displayName})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun BoxAlignmentCenter(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
