package com.example.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ExploreRoute

@Serializable
object ProfileRoute

@Serializable
object SubmissionStatusRoute

@Serializable
object AllPredictionsRoute

@Serializable
object AuthRoute

@Serializable
data class MarketDetailRoute(val marketId: Int)
