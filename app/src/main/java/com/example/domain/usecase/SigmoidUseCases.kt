package com.example.domain.usecase

import com.example.domain.model.Comment
import com.example.domain.model.Market
import com.example.domain.model.Submission
import com.example.domain.model.UserProfile
import com.example.domain.model.Vote
import com.example.domain.repository.SigmoidRepository
import kotlinx.coroutines.flow.Flow

class GetMarketsUseCase(val repository: SigmoidRepository) {
    operator fun invoke(): Flow<List<Market>> = repository.getMarkets()
}

class GetMarketByIdUseCase(private val repository: SigmoidRepository) {
    operator fun invoke(id: Int): Flow<Market?> = repository.getMarketById(id)
}

class GetCommentsUseCase(private val repository: SigmoidRepository) {
    operator fun invoke(marketId: Int): Flow<List<Comment>> = repository.getCommentsForMarket(marketId)
}

class GetVotesUseCase(private val repository: SigmoidRepository) {
    operator fun invoke(): Flow<List<Vote>> = repository.getVotes()
}

class GetSubmissionsUseCase(private val repository: SigmoidRepository) {
    operator fun invoke(): Flow<List<Submission>> = repository.getSubmissions()
}

class GetUserProfileUseCase(private val repository: SigmoidRepository) {
    operator fun invoke(): Flow<UserProfile> = repository.getUserProfile()
}

class CastVoteUseCase(private val repository: SigmoidRepository) {
    suspend operator fun invoke(vote: Vote) = repository.insertVote(vote)
}

class SubmitMarketUseCase(private val repository: SigmoidRepository) {
    suspend operator fun invoke(submission: Submission) = repository.insertSubmission(submission)
}

class UpdateSubmissionStateUseCase(private val repository: SigmoidRepository) {
    suspend operator fun invoke(submissionId: Int, stateIndex: Int) = repository.updateSubmissionState(submissionId, stateIndex)
}

class AddCommentUseCase(private val repository: SigmoidRepository) {
    suspend operator fun invoke(comment: Comment) = repository.insertComment(comment)
}

class PopulateInitialDataUseCase(private val repository: SigmoidRepository) {
    suspend operator fun invoke() = repository.populateInitialData()
}
