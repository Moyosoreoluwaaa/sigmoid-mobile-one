package com.example.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.SigmoidViewModel
import com.example.presentation.util.parseTailwindColor
import com.example.ui.theme.DesignTokens

@Composable
fun MarketDetailScreen(
    marketId: Int,
    viewModel: SigmoidViewModel,
    onVoteClick: (Int) -> Unit
) {
    val markets by viewModel.markets.collectAsStateWithLifecycle()
    val comments by viewModel.activeMarketComments.collectAsStateWithLifecycle()
    val market = markets.find { it.id == marketId } ?: return

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DesignTokens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
    ) {
        // Market Header Card
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusLarge),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingLarge),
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
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = DesignTokens.SpacingExtraSmall, vertical = DesignTokens.SpacingNano)
                    ) {
                        Text(
                            text = market.category,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = DesignTokens.FontSizeSubLabel,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = market.timeLeft,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = DesignTokens.FontSizeCaption,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = market.title,
                    fontSize = DesignTokens.FontSizeTitle,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = DesignTokens.LineHeightTitle
                )

                Text(
                    text = market.description,
                    fontSize = DesignTokens.FontSizeBodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = DesignTokens.LineHeightBody
                )

                Button(
                    onClick = { onVoteClick(market.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                    shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Vote on This Event", fontWeight = FontWeight.Black, fontSize = DesignTokens.FontSizeBodySmall)
                }
            }
        }

        // Distribution analytics & multi-line trends
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                Text("Distribution Analytics", fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)

                market.options.forEach { opt ->
                    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.text, fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${opt.percentage}%", fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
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
        }

        // Evolution Over Time Label and Custom multi-line SVG Canvas drawing
        val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Belief Evolution Over Time", fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Black, color = onSurfaceVariantColor)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.CardRadiusMicro))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = DesignTokens.SpacingExtraSmall, vertical = DesignTokens.SpacingNano)
                    ) {
                        Text("All Time", fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.Bold, color = onSurfaceVariantColor)
                    }
                }

                // Draw standard 350x110 labels and coordinates with grid lines
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    // Custom grid lines
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("60%", "30%", "0%").forEach { pct ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(1.dp)
                                        .background(gridLineColor)
                                )
                                Text(
                                    pct,
                                    fontSize = DesignTokens.FontSizeMicro,
                                    color = onSurfaceVariantColor,
                                    modifier = Modifier.padding(start = DesignTokens.SpacingNano)
                                )
                            }
                        }
                    }

                    // Line Paths Drawing
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 32.dp, bottom = 12.dp)
                    ) {
                        val w = size.width
                        val h = size.height

                        market.series.forEach { (optionName, values) ->
                            val optionObj = market.options.find { it.text == optionName }
                            val color = optionObj?.let { parseTailwindColor(it.colorHex) } ?: Color(0xFF3B82F6)

                            val path = Path()
                            val stepY = w / (values.size - 1).coerceAtLeast(1)

                            values.forEachIndexed { idx, value ->
                                val x = idx * stepY
                                val y = h - (value / 100f * h)
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                drawCircle(color, radius = 6f, center = Offset(x, y))
                            }
                            drawPath(path, color, style = Stroke(width = 6f))
                        }
                    }
                }

                // Month Label Rows matching timeline
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    market.timeline.forEach { mLabel ->
                        Text(mLabel, fontSize = DesignTokens.FontSizeSubLabel, fontWeight = FontWeight.Bold, color = onSurfaceVariantColor)
                    }
                }
            }
        }

        // Rules and verification criteria
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                Text("Market Criteria Rules", fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                    Text("RESOLUTION CONDITION", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                    Text(market.resolutionCriteria, fontSize = DesignTokens.FontSizeCaption, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, lineHeight = DesignTokens.LineHeightCaption)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                    Text("SOURCE PUBLICATION", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                    Text(market.resolutionSource, fontSize = DesignTokens.FontSizeCaption, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)) {
                    Text("TARGET SETTLEMENT", fontSize = DesignTokens.FontSizeSubLabel, color = Color(0xFF94A3B8), fontWeight = FontWeight.Black)
                    Text(market.resolutionDate, fontSize = DesignTokens.FontSizeCaption, color = Color(0xFF2563EB), fontWeight = FontWeight.Black)
                }
            }
        }

        // Community comments opinions section
        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall)) {
            Text("Community Arguments (${comments.size})", fontSize = DesignTokens.FontSizeBodyLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)

            if (comments.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(DesignTokens.SpacingLarge), contentAlignment = Alignment.Center) {
                        Text("No arguments published yet. Place a vote to trigger reasoning!", color = Color(0xFF94A3B8), fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Medium)
                    }
                }
            } else {
                comments.forEach { comment ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE2E8F0)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = Icons.Default.Person, contentDescription = "Author icon", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    }
                                    Column {
                                        Text(comment.user, fontSize = DesignTokens.FontSizeCaption, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                                        Text(comment.handle, fontSize = DesignTokens.FontSizeSubLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNano)
                                ) {
                                    val isYes = comment.voted == "Yes"
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (isYes) Color(0xFF10B981) else Color(0xFFF43F5E))
                                    )
                                    Text(
                                        text = comment.voted,
                                        fontSize = DesignTokens.FontSizeSubLabel,
                                        fontWeight = FontWeight.Black,
                                        color = if (isYes) Color(0xFF10B981) else Color(0xFFF43F5E)
                                    )
                                }
                            }

                            Text(
                                text = comment.text,
                                fontSize = DesignTokens.FontSizeBodySmall,
                                color = Color(0xFF475569),
                                lineHeight = DesignTokens.LineHeightCaption,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
