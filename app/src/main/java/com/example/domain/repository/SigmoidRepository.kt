package com.example.domain.repository

import com.example.data.local.datastore.UserSession
import com.example.domain.model.Comment
import com.example.domain.model.Market
import com.example.domain.model.Submission
import com.example.domain.model.UserProfile
import com.example.domain.model.Vote
import kotlinx.coroutines.flow.Flow

interface SigmoidRepository {
    fun getMarkets(): Flow<List<Market>>
    fun getMarketById(id: Int): Flow<Market?>
    fun getCommentsForMarket(marketId: Int): Flow<List<Comment>>
    fun getVotes(): Flow<List<Vote>>
    fun getSubmissions(): Flow<List<Submission>>
    fun getUserProfile(): Flow<UserProfile>
    
    // Auth & Preference features (Phase 5)
    fun observeSession(): Flow<UserSession>
    fun observeDarkThemePref(): Flow<Boolean?>
    suspend fun authenticateWithEmail(email: String, password: String, isSignUp: Boolean, name: String = "", handle: String = ""): Result<UserSession>
    suspend fun authenticateWithGoogle(idToken: String, email: String, name: String): Result<UserSession>
    suspend fun logout()
    suspend fun setDarkThemePref(isDark: Boolean)
    suspend fun updateProfile(uid: String, name: String, handle: String)
    
    suspend fun insertMarket(market: Market)
    suspend fun insertVote(vote: Vote)
    suspend fun insertComment(comment: Comment)
    suspend fun insertSubmission(submission: Submission)
    suspend fun updateSubmissionState(submissionId: Int, stateIndex: Int)
    suspend fun populateInitialData()
    suspend fun syncMarkets(forceError: Boolean, forceEmpty: Boolean, latencyMs: Long)
    suspend fun clearCache()
}
