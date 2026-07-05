package com.example.presentation.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.*
import com.example.presentation.SigmoidViewModel
import com.example.presentation.WizardDraft
import com.example.ui.theme.DesignTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMarketWizardDialog(
    viewModel: SigmoidViewModel,
    onDismiss: () -> Unit
) {
    val step by viewModel.wizardStep.collectAsStateWithLifecycle()
    val draft by viewModel.wizardDraft.collectAsStateWithLifecycle()

    var closesDate by remember { mutableStateOf("Dec 31, 2026") }
    var closesTime by remember { mutableStateOf("11:59 PM") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top header steps indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Create a New Market", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                Text("Step $step of 3", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
            }

            // Step progress bar indicator
            LinearProgressIndicator(
                progress = { step / 3f },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )

            // Scrollable main content view based on current step
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .padding(vertical = 10.dp)
            ) {
                when (step) {
                    1 -> StepOneView(draft = draft, viewModel = viewModel)
                    2 -> StepTwoView(draft = draft, viewModel = viewModel)
                    3 -> StepThreeView(
                        draft = draft,
                        viewModel = viewModel,
                        closesDate = closesDate,
                        closesTime = closesTime,
                        onDateChange = { closesDate = it },
                        onTimeChange = { closesTime = it }
                    )
                }
            }

            // Bottom Nav buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { viewModel.setWizardStep(step - 1) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back", fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        if (step < 3) {
                            viewModel.setWizardStep(step + 1)
                        } else {
                            // Save date/time rules first
                            viewModel.updateWizardRules(
                                closesOn = "$closesDate at $closesTime WAT",
                                source = draft.source.ifBlank { "Official consensus portal metrics." },
                                criteria = draft.criteria.ifBlank { "Calculated based on verified public reports." }
                            )
                            viewModel.submitWizardDraft()
                            onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (step == 3) "Publish" else "Continue", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StepOneView(draft: WizardDraft, viewModel: SigmoidViewModel) {
    val categories = MarketCategory.entries
    val scrollState = rememberScrollState()

    Column(
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .verticalScroll(scrollState)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)) {
            Text("MARKET CATEGORY", fontSize = DesignTokens.FontSizeLabel, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat == draft.category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.TouchTargetMin))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.updateWizardCategory(cat) }
                            .padding(horizontal = DesignTokens.SpacingNormal, vertical = DesignTokens.SpacingExtraSmall)
                    ) {
                        Text(cat.displayName, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = DesignTokens.FontSizeLabel, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("MARKET QUESTION", fontSize = DesignTokens.FontSizeLabel, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                Text("${draft.question.length}/120", fontSize = DesignTokens.FontSizeLabel, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = draft.question,
                onValueChange = { if (it.length <= 120) viewModel.updateWizardQuestion(it) },
                placeholder = { Text("e.g., Will Nigeria's inflation rate be below 15% by Dec 31, 2026?", fontSize = DesignTokens.FontSizeCaption) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .testTag("wizard_question_field"),
                shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            Text(
                "Ask a clear, objective question that can resolve to a single verified choice.",
                fontSize = DesignTokens.FontSizeSubLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall)) {
            Text("OUTCOME STRUCTURE", fontSize = DesignTokens.FontSizeLabel, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                // Binary Card selector
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.updateWizardOutcomeType(OutcomeType.BINARY) },
                    shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                    colors = CardDefaults.cardColors(containerColor = if (draft.outcomeType == OutcomeType.BINARY) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (draft.outcomeType == OutcomeType.BINARY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(DesignTokens.SpacingNormal),
                        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                    ) {
                        Text("Yes / No", fontSize = DesignTokens.FontSizeBodySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                        Text("Simple binary choices", fontSize = DesignTokens.FontSizeSubLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Multiple choices card selector
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.updateWizardOutcomeType(OutcomeType.MULTIPLE) },
                    shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                    colors = CardDefaults.cardColors(containerColor = if (draft.outcomeType == OutcomeType.MULTIPLE) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (draft.outcomeType == OutcomeType.MULTIPLE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(DesignTokens.SpacingNormal),
                        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                    ) {
                        Text("Multiple", fontSize = DesignTokens.FontSizeBodySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                        Text("2-4 custom choices", fontSize = DesignTokens.FontSizeSubLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun StepTwoView(draft: WizardDraft, viewModel: SigmoidViewModel) {
    val scrollState = rememberScrollState()

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .verticalScroll(scrollState)
    ) {
        Text("DEFINE POSSIBLE OUTCOMES", fontSize = 10.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))

        draft.outcomes.forEachIndexed { idx, value ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { viewModel.updateWizardOutcomeText(idx, it) },
                    placeholder = { Text("Choice #${idx + 1}") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                if (draft.outcomes.size > 2) {
                    IconButton(onClick = { viewModel.removeWizardOutcome(idx) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete choice", tint = Color(0xFFEF4444))
                    }
                }
            }
        }

        if (draft.outcomes.size < 4) {
            Button(
                onClick = { viewModel.addWizardOutcome() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add option", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Outcome Option", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun StepThreeView(
    draft: WizardDraft,
    viewModel: SigmoidViewModel,
    closesDate: String,
    closesTime: String,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .verticalScroll(scrollState)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("SETTLEMENT CLOSES DATE", fontSize = 10.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = closesDate,
                    onValueChange = onDateChange,
                    placeholder = { Text("Dec 31, 2026") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                OutlinedTextField(
                    value = closesTime,
                    onValueChange = onTimeChange,
                    placeholder = { Text("11:59 PM") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("RESOLUTION SOURCE PUBLICATION", fontSize = 10.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
            OutlinedTextField(
                value = draft.source,
                onValueChange = { viewModel.updateWizardRules(closesOn = draft.closesOnDisplay, source = it, criteria = draft.criteria) },
                placeholder = { Text("e.g. NBS CPI monthly report bulletins", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("VALIDATION CRITERIA", fontSize = 10.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
            OutlinedTextField(
                value = draft.criteria,
                onValueChange = { viewModel.updateWizardRules(closesOn = draft.closesOnDisplay, source = draft.source, criteria = it) },
                placeholder = { Text("Describe the exact rule condition under which yes or no is proven...", fontSize = 11.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CastVoteDialog(
    marketId: Int,
    viewModel: SigmoidViewModel,
    onDismiss: () -> Unit
) {
    val markets by viewModel.markets.collectAsStateWithLifecycle()
    val market = markets.find { it.id == marketId } ?: return

    var selectedOptionText by remember { mutableStateOf(market.options.firstOrNull()?.text ?: "Yes") }
    var reasoningText by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Cast Your Forecast", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = market.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            // Render radio selections
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                market.options.forEach { opt ->
                    val isSelected = opt.text == selectedOptionText
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(50.dp)
                            )
                            .clickable { selectedOptionText = opt.text }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedOptionText = opt.text },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Text(opt.text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text("${opt.percentage}%", fontSize = 12.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Commentary
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("REASONING / ARGUMENT (OPTIONAL)", fontSize = 9.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                OutlinedTextField(
                    value = reasoningText,
                    onValueChange = { reasoningText = it },
                    placeholder = { Text("Provide verification sources or arguments explaining your model forecast...", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.castVote(marketId, selectedOptionText, reasoningText)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Confirm Vote", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersDialog(
    viewModel: SigmoidViewModel,
    onDismiss: () -> Unit
) {
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()

    var activeCat by remember { mutableStateOf<MarketCategory?>(filterState.category) }
    var activeSort by remember { mutableStateOf(filterState.sortBy) }
    var activeTime by remember { mutableStateOf(filterState.timeRange) }

    val cats = listOf<MarketCategory?>(null) + MarketCategory.entries
    val sorts = SortOption.entries
    val times = TimeRange.entries

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filters", fontSize = DesignTokens.FontSizeHeader, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "Reset",
                    fontSize = DesignTokens.FontSizeBodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        activeCat = null
                        activeSort = SortOption.MOST_ACTIVE
                        activeTime = TimeRange.ALL_TIME
                    }
                )
            }

            // Categories Row Chips
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)) {
                Text("CATEGORIES", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)
                ) {
                    cats.forEach { cat ->
                        val isSelected = cat == activeCat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DesignTokens.TouchTargetMin))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { activeCat = cat }
                                .padding(horizontal = DesignTokens.SpacingNormal, vertical = DesignTokens.SpacingMicro)
                        ) {
                            Text(
                                cat?.displayName ?: "All",
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = DesignTokens.FontSizeCaption,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Sort Radios
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)) {
                Text("SORT BY", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                sorts.forEach { sort ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeSort = sort }
                            .padding(vertical = DesignTokens.SpacingNano)
                    ) {
                        RadioButton(
                            selected = sort == activeSort,
                            onClick = { activeSort = sort },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(sort.displayName, fontSize = DesignTokens.FontSizeBodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Time ranges radios
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)) {
                Text("TIME RANGE", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                times.forEach { tRange ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeTime = tRange }
                            .padding(vertical = DesignTokens.SpacingNano)
                    ) {
                        RadioButton(
                            selected = tRange == activeTime,
                            onClick = { activeTime = tRange },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(tRange.displayName, fontSize = DesignTokens.FontSizeBodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.updateFilters(activeCat, activeSort, activeTime)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(DesignTokens.ButtonRadius)
            ) {
                Text("Apply Filters", fontWeight = FontWeight.Bold)
            }
        }
    }
}
