package com.example.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.*
import com.example.presentation.NetworkState
import com.example.presentation.SigmoidViewModel
import com.example.presentation.ui.components.*
import com.example.ui.theme.DesignTokens

@Composable
fun ExploreScreen(
    viewModel: SigmoidViewModel,
    onMarketClick: (Int) -> Unit,
    onVoteClick: (Int) -> Unit,
    onFilterClick: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchFocused by viewModel.isSearchFocused.collectAsStateWithLifecycle()
    val exploreCategory by viewModel.exploreCategory.collectAsStateWithLifecycle()
    val filteredMarkets by viewModel.filteredMarkets.collectAsStateWithLifecycle()

    val categories = listOf<MarketCategory?>(null) + MarketCategory.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(DesignTokens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMedium)
    ) {
        // Search & Filters Header
        Card(
            shape = RoundedCornerShape(DesignTokens.CardRadiusMedium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(DesignTokens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search markets, categories...", fontSize = DesignTokens.FontSizeCaption) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search magnifier",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_search_field"),
                        shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    Button(
                        onClick = onFilterClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                        shape = RoundedCornerShape(DesignTokens.ButtonRadius),
                        contentPadding = PaddingValues(DesignTokens.SpacingNormal)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingMicro)
                        ) {
                            Text("Filters", fontSize = DesignTokens.FontSizeBodySmall, fontWeight = FontWeight.Bold)
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filters icon",
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        if (isSearchFocused && searchQuery.isEmpty()) {
            // Recent searches simulator UI
            Card(
                shape = RoundedCornerShape(DesignTokens.CardRadiusNormal),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(DesignTokens.SpacingMedium),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingSmall)
                ) {
                    Text("Recent Searches", fontSize = DesignTokens.FontSizeBodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)) {
                        listOf("election", "inflation", "cup").forEach { term ->
                            SuggestionChip(
                                onClick = { viewModel.updateSearchQuery(term) },
                                label = { Text(term, fontSize = DesignTokens.FontSizeLabel) }
                            )
                        }
                    }
                }
            }
        }

        // Horizontal Categories tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.SpacingExtraSmall)
        ) {
            categories.forEach { cat ->
                val isSelected = cat == exploreCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(DesignTokens.TouchTargetMin))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(DesignTokens.TouchTargetMin)
                        )
                        .clickable { viewModel.setExploreCategory(cat) }
                        .padding(horizontal = DesignTokens.SpacingNormal, vertical = DesignTokens.SpacingExtraSmall)
                ) {
                    Text(
                        text = cat?.displayName ?: "All",
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = DesignTokens.FontSizeCaption,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        val networkState by viewModel.networkState.collectAsStateWithLifecycle()

        // Markets directory result count label
        if (networkState !is NetworkState.Error && networkState !is NetworkState.Loading) {
            Text(
                text = "MARKETS DIRECTORY (${filteredMarkets.size})",
                fontSize = DesignTokens.FontSizeLabel,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = DesignTokens.SpacingNano)
            )
        }

        // Results lists
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (networkState) {
                is NetworkState.Loading -> {
                    SkeletonLoadingView()
                }
                is NetworkState.Error -> {
                    NetworkErrorView(
                        onTryAgain = { viewModel.refreshMarkets(forceError = false) },
                        onCheckConnection = {
                            viewModel.showToast("Connection check: Local network is online. Ready to sync!")
                        }
                    )
                }
                else -> {
                    if (filteredMarkets.isEmpty()) {
                        if (searchQuery.isNotEmpty()) {
                            NoResultsEmptyView(
                                query = searchQuery,
                                onClearSearch = { viewModel.updateSearchQuery("") }
                            )
                        } else {
                            NoMarketsEmptyView(
                                onExploreTrending = { viewModel.resetMarkets() }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(DesignTokens.SpacingNormal)
                        ) {
                            items(filteredMarkets.size) { index ->
                                val market = filteredMarkets[index]
                                ExploreMarketItem(
                                    market = market,
                                    onCardClick = { onMarketClick(market.id) },
                                    onVoteClick = { onVoteClick(market.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
