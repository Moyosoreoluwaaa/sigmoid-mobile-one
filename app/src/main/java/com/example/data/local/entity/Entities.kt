package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Comment
import com.example.domain.model.Market
import com.example.domain.model.Option
import com.example.domain.model.Submission
import com.example.domain.model.Vote

@Entity(tableName = "markets")
data class MarketEntity(
    @PrimaryKey val id: Int,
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
) {
    fun toDomain(): Market = Market(
        id = id,
        category = category,
        title = title,
        description = description,
        timeLeft = timeLeft,
        totalVotes = totalVotes,
        options = options,
        resolutionCriteria = resolutionCriteria,
        resolutionSource = resolutionSource,
        resolutionDate = resolutionDate,
        timeline = timeline,
        series = series
    )

    companion object {
        fun fromDomain(market: Market): MarketEntity = MarketEntity(
            id = market.id,
            category = market.category,
            title = market.title,
            description = market.description,
            timeLeft = market.timeLeft,
            totalVotes = market.totalVotes,
            options = market.options,
            resolutionCriteria = market.resolutionCriteria,
            resolutionSource = market.resolutionSource,
            resolutionDate = market.resolutionDate,
            timeline = market.timeline,
            series = market.series
        )
    }
}

@Entity(tableName = "votes")
data class VoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val marketId: Int,
    val option: String,
    val reasoning: String,
    val date: String,
    val status: String
) {
    fun toDomain(): Vote = Vote(
        id = id,
        marketId = marketId,
        option = option,
        reasoning = reasoning,
        date = date,
        status = status
    )

    companion object {
        fun fromDomain(vote: Vote): VoteEntity = VoteEntity(
            id = vote.id,
            marketId = vote.marketId,
            option = vote.option,
            reasoning = vote.reasoning,
            date = vote.date,
            status = vote.status
        )
    }
}

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val marketId: Int,
    val user: String,
    val handle: String,
    val avatar: String,
    val voted: String,
    val time: String,
    val text: String
) {
    fun toDomain(): Comment = Comment(
        id = id,
        marketId = marketId,
        user = user,
        handle = handle,
        avatar = avatar,
        voted = voted,
        time = time,
        text = text
    )

    companion object {
        fun fromDomain(comment: Comment): CommentEntity = CommentEntity(
            id = comment.id,
            marketId = comment.marketId,
            user = comment.user,
            handle = comment.handle,
            avatar = comment.avatar,
            voted = comment.voted,
            time = comment.time,
            text = comment.text
        )
    }
}

@Entity(tableName = "submissions")
data class SubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val closesOnDisplay: String,
    val source: String,
    val criteria: String,
    val stateIndex: Int,
    val outcomes: List<String> = emptyList()
) {
    fun toDomain(): Submission = Submission(
        id = id,
        title = title,
        category = category,
        closesOnDisplay = closesOnDisplay,
        source = source,
        criteria = criteria,
        stateIndex = stateIndex,
        outcomes = outcomes
    )

    companion object {
        fun fromDomain(submission: Submission): SubmissionEntity = SubmissionEntity(
            id = submission.id,
            title = submission.title,
            category = submission.category,
            closesOnDisplay = submission.closesOnDisplay,
            source = submission.source,
            criteria = submission.criteria,
            stateIndex = submission.stateIndex,
            outcomes = submission.outcomes
        )
    }
}
