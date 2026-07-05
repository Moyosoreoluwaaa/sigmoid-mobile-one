package com.example.data.remote

import kotlinx.coroutines.delay
import java.io.IOException

data class OptionDto(
    val text: String,
    val votes: Int,
    val percentage: Int,
    val colorHex: String
)

data class MarketDto(
    val id: Int,
    val category: String,
    val title: String,
    val description: String,
    val timeLeft: String,
    val totalVotes: Int,
    val options: List<OptionDto>,
    val resolutionCriteria: String,
    val resolutionSource: String,
    val resolutionDate: String,
    val timeline: List<String>,
    val series: Map<String, List<Int>>
)

interface SigmoidApiService {
    suspend fun getMarkets(): List<MarketDto>
}

class SimulatedSigmoidApiService : SigmoidApiService {
    var forceError = false
    var forceEmpty = false
    var latencyMs = 1500L

    override suspend fun getMarkets(): List<MarketDto> {
        delay(latencyMs)
        
        if (forceError) {
            throw IOException("Unable to connect to Sigmoid server. Please check your internet connection.")
        }
        
        if (forceEmpty) {
            return emptyList()
        }

        return listOf(
            MarketDto(
                id = 1,
                category = "POLITICS",
                title = "Will INEC announce the 2027 election date by Dec 31, 2026?",
                description = "Outcome will be resolved dynamically using verified announcements from the Independent National Electoral Commission.",
                timeLeft = "12h left",
                totalVotes = 342,
                options = listOf(
                    OptionDto("Yes", 246, 72, "bg-emerald-500"),
                    OptionDto("No", 96, 28, "bg-rose-500")
                ),
                resolutionCriteria = "INEC must officially release the complete general election calendar in a public press briefing or on their certified site.",
                resolutionSource = "INEC official communications.",
                resolutionDate = "December 31, 2026",
                timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
                series = mapOf(
                    "Yes" to listOf(50, 58, 60, 68, 72),
                    "No" to listOf(50, 42, 40, 32, 28)
                )
            ),
            MarketDto(
                id = 2,
                category = "ECONOMY",
                title = "Will Nigeria's inflation rate be below 15% by Dec 31, 2026?",
                description = "Based on official CPI indices published by the National Bureau of Statistics.",
                timeLeft = "2d left",
                totalVotes = 375,
                options = listOf(
                    OptionDto("Yes", 255, 68, "bg-emerald-500"),
                    OptionDto("No", 120, 32, "bg-rose-500")
                ),
                resolutionCriteria = "The year-on-year headline inflation figure for December 2026 must be strictly less than 15.00%.",
                resolutionSource = "NBS CPI report releases.",
                resolutionDate = "December 31, 2026",
                timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
                series = mapOf(
                    "Yes" to listOf(40, 48, 55, 62, 68),
                    "No" to listOf(60, 52, 45, 38, 32)
                )
            ),
            MarketDto(
                id = 3,
                category = "SPORTS",
                title = "Will the Super Eagles qualify for the 2026 FIFA World Cup?",
                description = "Qualification depends on the final standings of CAF World Cup qualifiers.",
                timeLeft = "3d left",
                totalVotes = 198,
                options = listOf(
                    OptionDto("Yes", 121, 61, "bg-emerald-500"),
                    OptionDto("No", 77, 39, "bg-rose-500")
                ),
                resolutionCriteria = "Nigeria's Super Eagles must mathematically secure an automatic spot or qualifying playoff win to enter the 2026 World Cup draw.",
                resolutionSource = "FIFA official qualification rankings.",
                resolutionDate = "November 30, 2025",
                timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
                series = mapOf(
                    "Yes" to listOf(55, 52, 58, 60, 61),
                    "No" to listOf(45, 48, 42, 40, 39)
                )
            ),
            MarketDto(
                id = 4,
                category = "TECHNOLOGY",
                title = "Will an AGI benchmark be universally achieved by late 2026?",
                description = "Evaluated against consolidated Sweet-AI and ARC-AGI-2 benchmark results with standard consensus thresholds.",
                timeLeft = "10d left",
                totalVotes = 512,
                options = listOf(
                    OptionDto("Yes", 154, 30, "bg-emerald-500"),
                    OptionDto("No", 358, 70, "bg-rose-500")
                ),
                resolutionCriteria = "A public Artificial General Intelligence consensus validated by both the Frontier Model Forum and independent evaluation research bodies.",
                resolutionSource = "Consolidated major lab releases.",
                resolutionDate = "December 31, 2026",
                timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
                series = mapOf(
                    "Yes" to listOf(10, 15, 20, 25, 30),
                    "No" to listOf(90, 85, 80, 75, 70)
                )
            )
        )
    }
}
