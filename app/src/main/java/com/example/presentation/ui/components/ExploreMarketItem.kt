package com.example.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Market
import com.example.presentation.util.parseTailwindColor
import com.example.ui.theme.DesignTokens

@Composable
fun ExploreMarketItem(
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(DesignTokens.CardRadiusMicro))
                        .background(Color(0xFFEFF6FF))
                        .padding(horizontal = DesignTokens.SpacingExtraSmall, vertical = DesignTokens.SpacingNano)
                ) {
                    Text(
                        text = market.category,
                        color = Color(0xFF2563EB),
                        fontSize = DesignTokens.FontSizeMicro,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = market.timeLeft,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = DesignTokens.FontSizeLabel,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = market.title,
                fontSize = DesignTokens.FontSizeBody,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = DesignTokens.LineHeightBody
            )

            // Sparkline Graph inside card! Beautiful visual touch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DesignTokens.CardRadiusSmall))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(DesignTokens.SpacingSmall),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                    market.options.forEach { opt ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opt.text,
                                fontSize = DesignTokens.FontSizeCaption,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${opt.percentage}%",
                                fontSize = DesignTokens.FontSizeCaption,
                                fontWeight = FontWeight.Black,
                                color = parseTailwindColor(opt.colorHex)
                            )
                        }
                    }
                }

                // Custom Canvas Drawing for Dynamic Trend Sparkline
                Canvas(
                    modifier = Modifier
                        .size(80.dp, 30.dp)
                        .padding(horizontal = DesignTokens.SpacingPico)
                ) {
                    val w = size.width
                    val h = size.height

                    market.options.forEach { opt ->
                        val list = market.series[opt.text] ?: listOf(50, 50, 50, 50)
                        val color = parseTailwindColor(opt.colorHex)

                        val path = Path()
                        val step = w / (list.size - 1).coerceAtLeast(1)
                        list.forEachIndexed { idx, value ->
                            val x = idx * step
                            val y = h - (value / 100f * h)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color, style = Stroke(width = 4f))
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${market.totalVotes} votes cast",
                    fontSize = DesignTokens.FontSizeLabel,
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = onVoteClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                    shape = RoundedCornerShape(DesignTokens.CardRadiusExtraSmall),
                    contentPadding = PaddingValues(horizontal = DesignTokens.SpacingNormal, vertical = DesignTokens.SpacingNano)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                    ) {
                        Text("Vote", fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Bold)
                        Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Go", modifier = Modifier.size(10.dp))
                    }
                }
            }
        }
    }
}
