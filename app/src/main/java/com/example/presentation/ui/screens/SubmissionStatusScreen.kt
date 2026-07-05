package com.example.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.ApprovalState
import com.example.domain.model.Submission
import com.example.presentation.SigmoidViewModel
import com.example.ui.theme.DesignTokens

@Composable
fun SubmissionStatusScreen(
    viewModel: SigmoidViewModel,
    onEditClick: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val submissions by viewModel.submissions.collectAsStateWithLifecycle()
    val activeState by viewModel.activeApprovalState.collectAsStateWithLifecycle()

    val currentSubmission = submissions.firstOrNull() ?: Submission(
        title = "Will Nigeria's central bank launch eNaira v2 with offline payments by Dec 31, 2026?",
        category = "ECONOMY",
        closesOnDisplay = "Dec 31, 2026",
        source = "CBN official digital currency policy documentation",
        criteria = "CBN must formally deploy an app or protocol update featuring decentralized hardware-agnostic offline payments.",
        stateIndex = activeState.index
    )

    val states = listOf(
        ApprovalState.SUBMITTED,
        ApprovalState.UNDER_REVIEW,
        ApprovalState.APPROVED,
        ApprovalState.REJECTED
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DesignTokens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
    ) {
        // State simulator panel tabs
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Interactive Pipeline State Simulator",
                    fontSize = DesignTokens.FontSizeCaption,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF2563EB)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                ) {
                    states.forEach { stateItem ->
                        val isSelected = stateItem == activeState
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(DesignTokens.CardRadiusExtraSmall))
                                .background(if (isSelected) Color(0xFF2563EB) else Color.White)
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFF2563EB) else Color(0xFFE2E8F0),
                                    RoundedCornerShape(DesignTokens.CardRadiusExtraSmall)
                                )
                                .clickable { viewModel.changeApprovalSimulatorState(stateItem) }
                                .padding(vertical = DesignTokens.SpacingMicro),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${stateItem.index + 1}/4",
                                    fontSize = DesignTokens.FontSizeSubLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color(0xFF94A3B8)
                                )
                                Text(
                                    text = stateItem.displayName.replace("Under ", ""),
                                    fontSize = DesignTokens.FontSizeSubLabel,
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) Color.White else Color(0xFF475569),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Main State Representation Box
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusLarge),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = DesignTokens.ElevationMedium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DesignTokens.SpacingLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
            ) {
                // Large circular state badge
                val (badgeBg, badgeColor, icon) = when (activeState) {
                    ApprovalState.SUBMITTED -> Triple(Color(0xFFECFDF5), Color(0xFF10B981), Icons.Default.CheckCircle)
                    ApprovalState.UNDER_REVIEW -> Triple(Color(0xFFFFFBEB), Color(0xFFF59E0B), Icons.Default.Pending)
                    ApprovalState.APPROVED -> Triple(Color(0xFFEFF6FF), Color(0xFF2563EB), Icons.Default.Verified)
                    ApprovalState.REJECTED -> Triple(Color(0xFFFEF2F2), Color(0xFFEF4444), Icons.Default.Cancel)
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "State indicator",
                        tint = badgeColor,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                ) {
                    Text(
                        text = "State " + activeState.displayName,
                        fontSize = DesignTokens.FontSizeTitleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when (activeState) {
                            ApprovalState.SUBMITTED -> "Your market has been submitted and is now under review."
                            ApprovalState.UNDER_REVIEW -> "Our moderators are verifying compliance. This usually takes under 24 hours."
                            ApprovalState.APPROVED -> "Your market was approved and is now active for predictive trades!"
                            ApprovalState.REJECTED -> "We couldn't approve your market. The validation criteria was too ambiguous."
                        },
                        fontSize = DesignTokens.FontSizeBodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = DesignTokens.LineHeightBody
                    )
                }

                // Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.CardRadiusNormal))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(DesignTokens.CardRadiusNormal))
                        .padding(DesignTokens.SpacingMedium)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DesignTokens.CardRadiusNano))
                                    .background(Color(0xFFDBEAFE))
                                    .padding(horizontal = DesignTokens.SpacingMicro, vertical = DesignTokens.SpacingPico)
                            ) {
                                Text(currentSubmission.category, fontSize = DesignTokens.FontSizeMicro, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                            }
                            Text("Closes: " + currentSubmission.closesOnDisplay, fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = currentSubmission.title,
                            fontSize = DesignTokens.FontSizeBody,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = DesignTokens.LineHeightBody
                        )

                        HorizontalDivider(color = Color(0xFFE2E8F0))

                        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                            Text("RESOLUTION SOURCE", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                            Text(currentSubmission.source, fontSize = DesignTokens.FontSizeCaption, color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                            Text("VALIDATION CRITERIA", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                            Text(currentSubmission.criteria, fontSize = DesignTokens.FontSizeCaption, color = Color(0xFF475569), lineHeight = DesignTokens.LineHeightCaption)
                        }
                    }
                }

                // Bottom action matching simulator
                if (activeState == ApprovalState.REJECTED) {
                    Button(
                        onClick = onEditClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit and Re-submit", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onNavigateToProfile,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF6FF), contentColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
