package com.example.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.SigmoidViewModel
import com.example.ui.theme.DesignTokens
import com.example.ui.theme.LocalThemeIsDark

@Composable
fun ProfileScreen(
    viewModel: SigmoidViewModel,
    onMarketClick: (Int) -> Unit,
    onNavigateToSubmissionStatus: () -> Unit,
    onNavigateToAllPredictions: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val votes by viewModel.votes.collectAsStateWithLifecycle()
    val submissions by viewModel.submissions.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DesignTokens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
    ) {
        // Profile Info Card
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusLarge),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DesignTokens.SpacingLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                // Large Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEFF6FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(48.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(profile.name, fontSize = DesignTokens.FontSizeTitle, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                    Text(profile.handle, fontSize = DesignTokens.FontSizeCaption, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = DesignTokens.SpacingNano))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingPico)
                ) {
                    Text("HISTORICAL PREDICTIVE ACCURACY", fontSize = DesignTokens.FontSizeSubLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Black)
                    Text("${profile.accuracy}%", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Color(0xFF10B981))
                    Text("Top 18% of global predictor models", fontSize = DesignTokens.FontSizeLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Stats boxes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
        ) {
            val isDark = LocalThemeIsDark.current
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToSubmissionStatus() },
                shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                colors = CardDefaults.cardColors(containerColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFEFF6FF)),
                border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color(0xFFDBEAFE))
            ) {
                Row(
                    modifier = Modifier.padding(DesignTokens.SpacingMedium),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                        Text("SUBMITTED POLLS", fontSize = DesignTokens.FontSizeSubLabel, color = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF2563EB), fontWeight = FontWeight.Black)
                        Text("${submissions.size}", fontSize = DesignTokens.FontSizeTitleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "View submissions", tint = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF2563EB))
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                colors = CardDefaults.cardColors(containerColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFEEF2F6)),
                border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier.padding(DesignTokens.SpacingMedium),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                        Text("ACTIVE TRADES", fontSize = DesignTokens.FontSizeSubLabel, color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF475569), fontWeight = FontWeight.Black)
                        Text("${votes.size}", fontSize = DesignTokens.FontSizeTitleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Achievements / Badges
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                Text(
                    text = "Unlocked Achievements",
                    fontSize = DesignTokens.FontSizeCaption,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                ) {
                    val isDark = LocalThemeIsDark.current
                    val badges = listOf(
                        listOf("Early Thinker", "⚡", Color(0xFFEFF6FF), Color(0xFF1E3A8A), Color(0xFF1E293B), Color(0xFF93C5FD)),
                        listOf("Top 10%", "⭐", Color(0xFFFEF3C7), Color(0xFF78350F), Color(0xFF1E293B), Color(0xFFFDE68A)),
                        listOf("Consistent", "🎯", Color(0xFFFFF1F2), Color(0xFF881337), Color(0xFF1E293B), Color(0xFFFECDD3)),
                        listOf("Analyst", "👁️", Color(0xFFECFDF5), Color(0xFF064E3B), Color(0xFF1E293B), Color(0xFFA7F3D0))
                    )
                    badges.forEach { badge ->
                        val name = badge[0] as String
                        val emoji = badge[1] as String
                        val bg = if (isDark) badge[3] as Color else badge[2] as Color
                        val textColor = if (isDark) badge[5] as Color else badge[4] as Color
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                                .background(bg)
                                .padding(vertical = DesignTokens.SpacingSmall),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                            ) {
                                Text(emoji, fontSize = 20.sp)
                                Text(name, fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.ExtraBold, color = textColor)
                            }
                        }
                    }
                }
            }
        }

        // Recent Predictions History
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Predictions",
                        fontSize = DesignTokens.FontSizeBody,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "View all",
                        fontSize = DesignTokens.FontSizeCaption,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2563EB),
                        modifier = Modifier.clickable { onNavigateToAllPredictions() }
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (votes.isEmpty()) {
                    Text(
                        text = "No predictions placed yet. Forecast some markets first!",
                        fontSize = DesignTokens.FontSizeCaption,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                } else {
                    votes.take(2).forEach { vote ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                                .background(Color(0xFFF8FAFC))
                                .padding(DesignTokens.SpacingNormal)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(DesignTokens.CardRadiusNano))
                                            .background(Color(0xFFDBEAFE))
                                            .padding(horizontal = DesignTokens.SpacingMicro, vertical = DesignTokens.SpacingPico)
                                    ) {
                                        Text("Active Trade", fontSize = DesignTokens.FontSizeMicro, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                                    }
                                    Text(vote.date, fontSize = DesignTokens.FontSizeMicro, color = Color(0xFF94A3B8))
                                }

                                Text(
                                    text = "Market: #${vote.marketId}",
                                    fontSize = DesignTokens.FontSizeCaption,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF475569)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)
                                ) {
                                    Text("Backed choice:", fontSize = DesignTokens.FontSizeCaption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = vote.option,
                                        fontSize = DesignTokens.FontSizeCaption,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF2563EB),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(DesignTokens.CardRadiusNano))
                                            .background(Color(0xFFEFF6FF))
                                            .padding(horizontal = DesignTokens.SpacingMicro, vertical = DesignTokens.SpacingPico)
                                    )
                                }
                                if (vote.reasoning.isNotBlank()) {
                                    Text(
                                        text = "\"${vote.reasoning}\"",
                                        fontSize = DesignTokens.FontSizeCaption,
                                        fontStyle = FontStyle.Italic,
                                        color = Color(0xFF475569),
                                        lineHeight = DesignTokens.LineHeightCaption
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Accuracy progression graph drawn on canvas
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
            ) {
                Text(
                    text = "Accuracy Progression",
                    fontSize = DesignTokens.FontSizeCaption,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    profile.historyValues.forEachIndexed { idx, valPercent ->
                        val label = profile.historyMonths[idx]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("$valPercent%", fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height((valPercent * 0.6f).dp)
                                    .clip(RoundedCornerShape(topStart = DesignTokens.CardRadiusNano, topEnd = DesignTokens.CardRadiusNano))
                                    .background(Color(0xFF2563EB))
                            )
                            Text(label, fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.Black, color = Color(0xFF94A3B8))
                        }
                    }
                }
            }
        }

        // Active Submission Workflow Banner Link (Simulator Card)
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToSubmissionStatus() }
        ) {
            Row(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                Box(
                    modifier = Modifier
                        .size(DesignTokens.AvatarSizeNormal)
                        .clip(CircleShape)
                        .background(Color(0xFFDBEAFE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ListAlt,
                        contentDescription = "Submission tracker list icon",
                        tint = Color(0xFF2563EB)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Open Market Approval Workflow Simulator",
                        fontSize = DesignTokens.FontSizeBodySmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Test 1/4 (Submitted), 2/4 (Review), 3/4 (Approved), and 4/4 (Rejected) states.",
                        fontSize = DesignTokens.FontSizeLabel,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = DesignTokens.SpacingPico)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open simulator",
                    tint = Color(0xFF2563EB)
                )
            }
        }
    }
}
