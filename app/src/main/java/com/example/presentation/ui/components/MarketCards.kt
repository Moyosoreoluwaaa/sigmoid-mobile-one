package com.example.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Market
import com.example.domain.model.Option
import com.example.presentation.util.parseTailwindColor
import com.example.ui.theme.DesignTokens

@Composable
fun FeaturedMarketCard(market: Market, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .height(170.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(DesignTokens.SpacingMedium),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)) {
                Text(
                    text = market.category,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = DesignTokens.FontSizeSubLabel,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = market.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = DesignTokens.FontSizeBodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = DesignTokens.LineHeightCaption
                )
            }

            val topOption = market.options.firstOrNull() ?: Option("Yes", 0, 50, "bg-emerald-500")
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(topOption.text, fontSize = DesignTokens.FontSizeLabel, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${topOption.percentage}%", fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Black, color = parseTailwindColor(topOption.colorHex))
                }
                LinearProgressIndicator(
                    progress = { topOption.percentage / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = parseTailwindColor(topOption.colorHex),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun MarketItemCard(
    market: Market,
    onCardClick: () -> Unit,
    onVoteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = DesignTokens.ElevationLow)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.CardRadiusMicro))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = DesignTokens.SpacingExtraSmall, vertical = DesignTokens.SpacingNano)
                    ) {
                        Text(
                            text = market.category,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = DesignTokens.FontSizeSubLabel,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("•", color = MaterialTheme.colorScheme.outline)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Time left icon",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = market.timeLeft,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = DesignTokens.FontSizeLabel,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = market.title,
                fontSize = DesignTokens.FontSizeBodyLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = DesignTokens.LineHeightBodyLarge
            )

            // Dynamic progress options rendering
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)) {
                market.options.forEach { opt ->
                    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = opt.text,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = DesignTokens.FontSizeCaption,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${opt.percentage}%",
                                color = parseTailwindColor(opt.colorHex),
                                fontSize = DesignTokens.FontSizeCaption,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { opt.percentage / 100f },
                            color = parseTailwindColor(opt.colorHex),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${market.totalVotes} total predictions",
                    fontSize = DesignTokens.FontSizeLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = onVoteClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2563EB),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                    contentPadding = PaddingValues(horizontal = DesignTokens.SpacingMedium, vertical = DesignTokens.SpacingMicro)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                    ) {
                        Text("Vote", fontWeight = FontWeight.Black, fontSize = DesignTokens.FontSizeCaption)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Vote button arrow",
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}
