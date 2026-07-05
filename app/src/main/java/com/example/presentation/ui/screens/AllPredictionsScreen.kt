package com.example.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.SigmoidViewModel
import com.example.ui.theme.DesignTokens

@Composable
fun AllPredictionsScreen(
    viewModel: SigmoidViewModel,
    onMarketClick: (Int) -> Unit
) {
    val votes by viewModel.votes.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(DesignTokens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (votes.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(DesignTokens.SpacingLarge), contentAlignment = Alignment.Center) {
                        Text("No votes registered yet.", color = Color(0xFF94A3B8), fontSize = DesignTokens.FontSizeBodySmall)
                    }
                }
            } else {
                items(votes.size) { index ->
                    val vote = votes[index]
                    Card(
                        shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMarketClick(vote.marketId) }
                    ) {
                        Column(
                            modifier = Modifier.padding(DesignTokens.SpacingMedium),
                            verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DesignTokens.CardRadiusNano))
                                        .background(Color(0xFFEFF6FF))
                                        .padding(horizontal = DesignTokens.SpacingExtraSmall, vertical = DesignTokens.SpacingNano)
                                ) {
                                    Text("ACTIVE FORECAST POSITION", fontSize = DesignTokens.FontSizeMicro, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
                                }
                                Text(vote.date, fontSize = DesignTokens.FontSizeLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = "Market Question #${vote.marketId}",
                                fontSize = DesignTokens.FontSizeBody,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                                    .background(Color(0xFFF8FAFC))
                                    .padding(DesignTokens.SpacingNormal),
                                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                                ) {
                                    Text("Backed Outcome:", fontSize = DesignTokens.FontSizeLabel, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = vote.option,
                                        fontSize = DesignTokens.FontSizeCaption,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF2563EB)
                                    )
                                }
                                if (vote.reasoning.isNotBlank()) {
                                    Text(
                                        text = "\"${vote.reasoning}\"",
                                        fontSize = DesignTokens.FontSizeCaption,
                                        fontStyle = FontStyle.Italic,
                                        color = Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
