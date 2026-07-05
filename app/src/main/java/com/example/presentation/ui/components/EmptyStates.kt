package com.example.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SkeletonLoadingView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // "Trending Now" Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Trending Now",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "See what's moving the most",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "View all",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF2563EB)
            )
        }

        // 3 Skeleton items
        repeat(3) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Category and time placeholder
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 60.dp, height = 14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFEFF6FF))
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFF8FAFC))
                        )
                    }

                    // Title line 1
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    // Title line 2
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    // Footer Row with circles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF))
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 80.dp, height = 14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFF8FAFC))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkErrorView(
    onTryAgain: () -> Unit,
    onCheckConnection: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Beautiful Red Wifi Off Circle
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEF2F2)),
                contentAlignment = Alignment.Center
            ) {
                // Red Wifi Outline icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEE2E2)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Exclamation Badge
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .align(Alignment.BottomEnd)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("!", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "Something went wrong",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "We're having trouble loading markets right now. Please check your connection and try again.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onTryAgain,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("try_again_button")
            ) {
                Text("Try Again", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onCheckConnection,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF475569)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("check_connection_button")
            ) {
                Text("Check Connection", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun NoMarketsEmptyView(onExploreTrending: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Telescope Canvas Illustration
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw stars
                    drawCircle(Color(0xFFCBD5E1), radius = 3f, center = Offset(size.width * 0.2f, size.height * 0.3f))
                    drawCircle(Color(0xFF94A3B8), radius = 2f, center = Offset(size.width * 0.8f, size.height * 0.2f))
                    drawCircle(Color(0xFFCBD5E1), radius = 4f, center = Offset(size.width * 0.75f, size.height * 0.7f))
                    drawCircle(Color(0xFFE2E8F0), radius = 3f, center = Offset(size.width * 0.15f, size.height * 0.75f))
                    
                    // Draw telescope stand (tripod)
                    val cx = size.width / 2
                    val cy = size.height / 2 + 10
                    drawLine(Color(0xFF94A3B8), start = Offset(cx, cy), end = Offset(cx - 30, cy + 60), strokeWidth = 4f)
                    drawLine(Color(0xFF94A3B8), start = Offset(cx, cy), end = Offset(cx + 30, cy + 60), strokeWidth = 4f)
                    drawLine(Color(0xFF64748B), start = Offset(cx, cy), end = Offset(cx, cy + 65), strokeWidth = 4f)

                    // Draw main telescope body (rotated cylinder)
                    val path = Path().apply {
                        moveTo(cx - 40, cy - 10)
                        lineTo(cx + 40, cy - 40)
                        lineTo(cx + 45, cy - 25)
                        lineTo(cx - 35, cy + 5)
                        close()
                    }
                    drawPath(path, color = Color(0xFF475569))

                    // Draw lens piece
                    val lensPath = Path().apply {
                        moveTo(cx + 40, cy - 40)
                        lineTo(cx + 50, cy - 44)
                        lineTo(cx + 52, cy - 36)
                        lineTo(cx + 45, cy - 25)
                        close()
                    }
                    drawPath(lensPath, color = Color(0xFF2563EB))

                    // Draw focus dial
                    drawCircle(Color(0xFF0F172A), radius = 6f, center = Offset(cx - 10, cy - 15))
                }
            }

            Text(
                text = "No markets yet",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "There aren't any active markets right now. Check back later or explore trending topics.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onExploreTrending,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("explore_trending_topics_button")
            ) {
                Text("Explore Trending Topics", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun NoResultsEmptyView(
    query: String,
    onClearSearch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Large custom Magnifying Glass Illustration
            Box(
                modifier = Modifier
                    .size(140.dp),
                contentAlignment = Alignment.Center
            ) {
                val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2 - 10
                    val cy = size.height / 2 - 10
                    // Draw outer background circle
                    drawCircle(surfaceVariantColor, radius = 60f, center = Offset(cx, cy))
                    
                    // Draw magnifying glass glass loop
                    drawCircle(Color(0xFFCBD5E1), radius = 30f, center = Offset(cx, cy), style = Stroke(width = 6f))
                    drawCircle(Color(0xFFE2E8F0), radius = 27f, center = Offset(cx, cy))

                    // Draw handle
                    drawLine(
                        color = Color(0xFF475569),
                        start = Offset(cx + 21, cy + 21),
                        end = Offset(cx + 50, cy + 50),
                        strokeWidth = 10f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }

            Text(
                text = "No results found",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "We couldn't find any markets, topics, or users for \"$query\".",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Text(
                text = "Try searching for something else or check spelling.",
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onClearSearch,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2563EB)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("clear_search_button")
            ) {
                Text("Clear Search", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
