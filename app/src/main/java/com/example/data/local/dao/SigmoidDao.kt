package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.CommentEntity
import com.example.data.local.entity.MarketEntity
import com.example.data.local.entity.SubmissionEntity
import com.example.data.local.entity.VoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SigmoidDao {
    @Query("SELECT * FROM markets ORDER BY id ASC")
    fun getAllMarkets(): Flow<List<MarketEntity>>

    @Query("SELECT * FROM markets WHERE id = :id")
    fun getMarketById(id: Int): Flow<MarketEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarket(market: MarketEntity)

    @Query("SELECT * FROM comments WHERE marketId = :marketId ORDER BY id DESC")
    fun getCommentsForMarket(marketId: Int): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("SELECT * FROM votes ORDER BY id DESC")
    fun getAllVotes(): Flow<List<VoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVote(vote: VoteEntity)

    @Query("SELECT * FROM submissions ORDER BY id DESC")
    fun getAllSubmissions(): Flow<List<SubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: SubmissionEntity)

    @Query("UPDATE submissions SET stateIndex = :stateIndex WHERE id = :submissionId")
    suspend fun updateSubmissionState(submissionId: Int, stateIndex: Int)

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun getUserByUid(uid: String): Flow<com.example.data.local.entity.UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: com.example.data.local.entity.UserEntity)

    @Query("DELETE FROM users WHERE uid = :uid")
    suspend fun deleteUserByUid(uid: String)

    @Query("DELETE FROM markets")
    suspend fun deleteAllMarkets()
}
