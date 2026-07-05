package com.example.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.SigmoidViewModel
import com.example.presentation.ui.components.FeaturedMarketCard
import com.example.presentation.ui.components.MarketItemCard
import com.example.ui.theme.DesignTokens

@Composable
fun HomeScreen(
    viewModel: SigmoidViewModel,
    onMarketClick: (Int) -> Unit,
    onVoteClick: (Int) -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToSubmissionStatus: () -> Unit
) {
    val markets by viewModel.markets.collectAsStateWithLifecycle()
    val votes by viewModel.votes.collectAsStateWithLifecycle()
    val submissions by viewModel.submissions.collectAsStateWithLifecycle()
    val hasHadFirstPrediction = votes.isNotEmpty() || submissions.size > 1
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DesignTokens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingLarge)
    ) {
        // Hero Branding Header (removed once user has had their first prediction)
        if (!hasHadFirstPrediction) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DesignTokens.CardRadiusLarge))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0F172A))
                        )
                    )
                    .padding(DesignTokens.SpacingLarge)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.CardRadiusMicro))
                            .background(Color(0xFF2563EB).copy(alpha = 0.15f))
                            .padding(horizontal = DesignTokens.SpacingExtraSmall, vertical = DesignTokens.SpacingNano)
                    ) {
                        Text(
                            text = "CONSENSUS FORECASTING UTILITY",
                            color = Color(0xFF60A5FA),
                            fontSize = DesignTokens.FontSizeSubLabel,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Text(
                        text = "Predict on future events. Leverage collective intelligence.",
                        color = Color.White,
                        fontSize = DesignTokens.FontSizeTitleLarge,
                        fontWeight = FontWeight.Black,
                        lineHeight = DesignTokens.LineHeightTitleLarge
                    )

                    Text(
                        text = "Sigmoid is a transparent forecasting index. Cast votes, construct arguments, and log verified predictive accuracy models dynamically.",
                        color = Color(0xFF94A3B8),
                        fontSize = DesignTokens.FontSizeBodySmall,
                        fontWeight = FontWeight.Normal,
                        lineHeight = DesignTokens.LineHeightBodyLarge
                    )

                    Button(
                        onClick = onNavigateToExplore,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                        contentPadding = PaddingValues(horizontal = DesignTokens.SpacingMedium, vertical = DesignTokens.SpacingSmall)
                    ) {
                        Text("Explore Active Markets", fontWeight = FontWeight.Bold, fontSize = DesignTokens.FontSizeBodySmall)
                    }
                }
            }
        }

        // Featured horizontal markets
        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FEATURED FORECASTS",
                    fontSize = DesignTokens.FontSizeCaption,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Explore All",
                    fontSize = DesignTokens.FontSizeBodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2563EB),
                    modifier = Modifier.clickable { onNavigateToExplore() }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                markets.take(3).forEach { market ->
                    FeaturedMarketCard(market = market, onClick = { onMarketClick(market.id) })
                }
            }
        }

        // Moving Now (List of active items)
        Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)) {
            Column {
                Text(
                    text = "Moving Now",
                    fontSize = DesignTokens.FontSizeTitle,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Highly dynamic markets with continuous trading distributions",
                    fontSize = DesignTokens.FontSizeCaption,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            markets.forEach { market ->
                MarketItemCard(
                    market = market,
                    onCardClick = { onMarketClick(market.id) },
                    onVoteClick = { onVoteClick(market.id) }
                )
            }
        }
    }
}
