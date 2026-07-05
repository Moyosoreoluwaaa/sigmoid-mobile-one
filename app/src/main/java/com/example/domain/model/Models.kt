package com.example.domain.model

data class Option(
    val text: String,
    val votes: Int,
    val percentage: Int,
    val colorHex: String
)

data class Market(
    val id: Int,
    val category: String,
    val title: String,
    val description: String,
    val timeLeft: String,
    val totalVotes: Int,
    val options: List<Option>,
    val resolutionCriteria: String,
    val resolutionSource: String,
    val resolutionDate: String,
    val timeline: List<String>,
    val series: Map<String, List<Int>>
)

data class Comment(
    val id: Int = 0,
    val marketId: Int,
    val user: String,
    val handle: String,
    val avatar: String,
    val voted: String,
    val time: String,
    val text: String
)

data class Vote(
    val id: Int = 0,
    val marketId: Int,
    val option: String,
    val reasoning: String,
    val date: String,
    val status: String
)

data class Submission(
    val id: Int = 0,
    val title: String,
    val category: String,
    val closesOnDisplay: String,
    val source: String,
    val criteria: String,
    val stateIndex: Int, // 0=Submitted, 1=Under Review, 2=Approved, 3=Not Approved
    val outcomes: List<String> = emptyList()
)

data class UserProfile(
    val name: String,
    val handle: String,
    val accuracy: Int,
    val historyValues: List<Int>,
    val historyMonths: List<String>
)
