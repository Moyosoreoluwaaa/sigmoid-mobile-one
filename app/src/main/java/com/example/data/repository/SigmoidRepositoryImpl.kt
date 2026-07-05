package com.example.data.repository

import com.example.data.local.dao.SigmoidDao
import com.example.data.local.entity.CommentEntity
import com.example.data.local.entity.MarketEntity
import com.example.data.local.entity.SubmissionEntity
import com.example.data.local.entity.VoteEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.datastore.DataStoreManager
import com.example.data.local.datastore.UserSession
import com.example.data.remote.SimulatedSigmoidApiService
import com.example.domain.model.Comment
import com.example.domain.model.Market
import com.example.domain.model.Option
import com.example.domain.model.Submission
import com.example.domain.model.UserProfile
import com.example.domain.model.Vote
import com.example.domain.repository.SigmoidRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.delay

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SigmoidRepositoryImpl(
    private val sigmoidDao: SigmoidDao,
    private val dataStoreManager: DataStoreManager
) : SigmoidRepository {

    override fun getMarkets(): Flow<List<Market>> {
        return sigmoidDao.getAllMarkets().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMarketById(id: Int): Flow<Market?> {
        return sigmoidDao.getMarketById(id).map { entity ->
            entity?.toDomain()
        }
    }

    override fun getCommentsForMarket(marketId: Int): Flow<List<Comment>> {
        return sigmoidDao.getCommentsForMarket(marketId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getVotes(): Flow<List<Vote>> {
        return sigmoidDao.getAllVotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getSubmissions(): Flow<List<Submission>> {
        return sigmoidDao.getAllSubmissions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getUserProfile(): Flow<UserProfile> {
        // Dynamically build user profile from active session or local database user entity (SSOT)
        return dataStoreManager.userSessionFlow.flatMapLatest { session ->
            if (session.isLoggedIn) {
                sigmoidDao.getUserByUid(session.uid).map { cachedUser ->
                    if (cachedUser != null) {
                        cachedUser.toDomain()
                    } else {
                        UserProfile(
                            name = session.name,
                            handle = session.handle,
                            accuracy = session.accuracy,
                            historyValues = listOf(50, 55, 60, 68, session.accuracy),
                            historyMonths = listOf("Apr", "May", "Jun", "Jul", "Today")
                        )
                    }
                }
            } else {
                flowOf(
                    UserProfile(
                        name = "",
                        handle = "",
                        accuracy = 0,
                        historyValues = emptyList(),
                        historyMonths = emptyList()
                    )
                )
            }
        }
    }

    override fun observeSession(): Flow<UserSession> {
        return dataStoreManager.userSessionFlow
    }

    override fun observeDarkThemePref(): Flow<Boolean?> {
        return dataStoreManager.isDarkThemeFlow
    }

    override suspend fun setDarkThemePref(isDark: Boolean) {
        dataStoreManager.setDarkTheme(isDark)
    }

    override suspend fun authenticateWithEmail(
        email: String,
        password: String,
        isSignUp: Boolean,
        name: String,
        handle: String
    ): Result<UserSession> {
        delay(1200) // Simulate network latency to remote server
        
        if (password.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters long."))
        }
        if (!email.contains("@") || !email.contains(".")) {
            return Result.failure(Exception("Please enter a valid email address."))
        }

        val uid = "user_${Math.abs(email.hashCode())}"
        val emailPrefix = email.substringBefore("@")
        val cleanName = emailPrefix
            .split(".", "_", "-")
            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
            .ifEmpty { "Predictor ${uid.takeLast(4)}" }

        val finalName = if (isSignUp) name.ifEmpty { cleanName } else cleanName
        val finalHandle = if (isSignUp) {
            val h = if (handle.startsWith("@")) handle else "@$handle"
            if (h == "@") "@$emailPrefix" else h
        } else {
            "@$emailPrefix"
        }

        val profile = UserProfile(
            name = finalName,
            handle = finalHandle.ifEmpty { "@user" },
            accuracy = 75,
            historyValues = listOf(60, 65, 70, 75, 75),
            historyMonths = listOf("Apr", "May", "Jun", "Jul", "Today")
        )

        // Sync with local Room database (SSOT)
        val userEntity = UserEntity.fromDomain(uid, email, profile)
        sigmoidDao.insertUser(userEntity)

        // Persist to DataStore session (client preference/session)
        val session = UserSession(
            uid = uid,
            email = email,
            name = finalName,
            handle = finalHandle,
            avatar = userEntity.avatar,
            accuracy = 75,
            isLoggedIn = true
        )
        dataStoreManager.saveSession(session)

        return Result.success(session)
    }

    override suspend fun authenticateWithGoogle(
        idToken: String,
        email: String,
        name: String
    ): Result<UserSession> {
        delay(1500) // Simulate Google OAuth latency
        
        if (idToken.isEmpty()) {
            return Result.failure(Exception("Google Sign-In failed: Invalid ID token."))
        }

        val uid = "google_${Math.abs(idToken.hashCode())}"
        val profile = UserProfile(
            name = name,
            handle = "@${name.lowercase().replace(" ", "_")}",
            accuracy = 80,
            historyValues = listOf(70, 72, 75, 78, 80),
            historyMonths = listOf("Apr", "May", "Jun", "Jul", "Today")
        )

        // Sync with Room Local Cache (SSOT)
        val userEntity = UserEntity.fromDomain(uid, email, profile)
        sigmoidDao.insertUser(userEntity)

        // Sync with DataStore Session
        val session = UserSession(
            uid = uid,
            email = email,
            name = name,
            handle = profile.handle,
            avatar = userEntity.avatar,
            accuracy = 80,
            isLoggedIn = true
        )
        dataStoreManager.saveSession(session)

        return Result.success(session)
    }

    override suspend fun logout() {
        dataStoreManager.clearSession()
    }

    override suspend fun updateProfile(uid: String, name: String, handle: String) {
        val currentSession = dataStoreManager.userSessionFlow.first()
        if (currentSession.uid == uid) {
            val updatedProfile = UserProfile(
                name = name,
                handle = if (handle.startsWith("@")) handle else "@$handle",
                accuracy = currentSession.accuracy,
                historyValues = listOf(55, 62, 58, 72, currentSession.accuracy),
                historyMonths = listOf("Apr", "May", "Jun", "Jul", "Today")
            )
            
            // Sync with Room Local Cache
            val userEntity = UserEntity.fromDomain(uid, currentSession.email, updatedProfile)
            sigmoidDao.insertUser(userEntity)

            // Sync with DataStore
            dataStoreManager.saveSession(
                currentSession.copy(
                    name = name,
                    handle = updatedProfile.handle,
                    avatar = userEntity.avatar
                )
            )
        }
    }

    override suspend fun insertMarket(market: Market) {
        sigmoidDao.insertMarket(MarketEntity.fromDomain(market))
    }

    override suspend fun insertVote(vote: Vote) {
        sigmoidDao.insertVote(VoteEntity.fromDomain(vote))
        
        // Update the market corresponding to this vote
        val marketEntity = sigmoidDao.getMarketById(vote.marketId).first()
        if (marketEntity != null) {
            val updatedOptions = marketEntity.options.map { option ->
                if (option.text == vote.option) {
                    val newVotes = option.votes + 1
                    option.copy(votes = newVotes)
                } else {
                    option
                }
            }
            val newTotalVotes = marketEntity.totalVotes + 1
            val recalculatedOptions = updatedOptions.map { option ->
                val newPercentage = if (newTotalVotes > 0) {
                    Math.round((option.votes.toDouble() / newTotalVotes.toDouble()) * 100).toInt()
                } else {
                    0
                }
                option.copy(percentage = newPercentage)
            }
            
            // Generate updated series evolution
            val updatedSeries = marketEntity.series.mapValues { (optionText, historyList) ->
                val matchingRecalcOption = recalculatedOptions.find { it.text == optionText }
                if (matchingRecalcOption != null) {
                    // Append current percentage to evolution list, keeping max 5 items
                    val mutableHistory = historyList.toMutableList()
                    if (mutableHistory.isNotEmpty()) {
                        mutableHistory[mutableHistory.size - 1] = matchingRecalcOption.percentage
                    } else {
                        mutableHistory.add(matchingRecalcOption.percentage)
                    }
                    mutableHistory
                } else {
                    historyList
                }
            }

            sigmoidDao.insertMarket(
                marketEntity.copy(
                    totalVotes = newTotalVotes,
                    options = recalculatedOptions,
                    series = updatedSeries
                )
            )
        }
    }

    override suspend fun insertComment(comment: Comment) {
        sigmoidDao.insertComment(CommentEntity.fromDomain(comment))
    }

    override suspend fun insertSubmission(submission: Submission) {
        val currentMarkets = sigmoidDao.getAllMarkets().first()
        val nextMarketId = (currentMarkets.maxOfOrNull { it.id } ?: 4) + 1

        // 1. Insert into Submissions database table
        sigmoidDao.insertSubmission(SubmissionEntity.fromDomain(submission))

        val outcomes = submission.outcomes.ifEmpty { listOf("Yes", "No") }
        val colors = listOf("bg-emerald-500", "bg-rose-500", "bg-blue-500", "bg-amber-500", "bg-purple-500", "bg-teal-500")
        val optionsList = outcomes.mapIndexed { index, outcome ->
            Option(
                text = outcome,
                votes = if (index == 0) 1 else 0,
                percentage = if (index == 0) 100 else 0,
                colorHex = colors[index % colors.size]
            )
        }
        val seriesMap = outcomes.associateWith { outcome ->
            if (outcome == outcomes.first()) listOf(100) else listOf(0)
        }

        // 2. Insert into Markets database table (so it is displayed among the markets directory)
        val newMarket = MarketEntity(
            id = nextMarketId,
            category = submission.category,
            title = submission.title,
            description = "Proposed consensus forecast market. Criteria: ${submission.criteria}",
            timeLeft = "7d left",
            totalVotes = 1,
            options = optionsList,
            resolutionCriteria = submission.criteria,
            resolutionSource = submission.source,
            resolutionDate = submission.closesOnDisplay,
            timeline = listOf("Today"),
            series = seriesMap
        )
        sigmoidDao.insertMarket(newMarket)

        // 3. Insert into Votes database table (so it's in predictions where it should be!)
        val newVote = VoteEntity(
            marketId = nextMarketId,
            option = outcomes.first(),
            reasoning = "Initial backing position as the market creator.",
            date = "Today",
            status = "ACTIVE"
        )
        sigmoidDao.insertVote(newVote)
    }

    override suspend fun updateSubmissionState(submissionId: Int, stateIndex: Int) {
        sigmoidDao.updateSubmissionState(submissionId, stateIndex)
    }

    override suspend fun populateInitialData() {
        val existingMarkets = sigmoidDao.getAllMarkets().first()
        if (existingMarkets.isNotEmpty()) return

        // Seed Markets
        val m1 = Market(
            id = 1,
            category = "POLITICS",
            title = "Will INEC announce the 2027 election date by Dec 31, 2026?",
            description = "Outcome will be resolved dynamically using verified announcements from the Independent National Electoral Commission.",
            timeLeft = "12h left",
            totalVotes = 342,
            options = listOf(
                Option("Yes", 246, 72, "bg-emerald-500"),
                Option("No", 96, 28, "bg-rose-500")
            ),
            resolutionCriteria = "INEC must officially release the complete general election calendar in a public press briefing or on their certified site.",
            resolutionSource = "INEC official communications.",
            resolutionDate = "December 31, 2026",
            timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
            series = mapOf(
                "Yes" to listOf(50, 58, 60, 68, 72),
                "No" to listOf(50, 42, 40, 32, 28)
            )
        )

        val m2 = Market(
            id = 2,
            category = "ECONOMY",
            title = "Will Nigeria's inflation rate be below 15% by Dec 31, 2026?",
            description = "Based on official CPI indices published by the National Bureau of Statistics.",
            timeLeft = "2d left",
            totalVotes = 375,
            options = listOf(
                Option("Yes", 255, 68, "bg-emerald-500"),
                Option("No", 120, 32, "bg-rose-500")
            ),
            resolutionCriteria = "The year-on-year headline inflation figure for December 2026 must be strictly less than 15.00%.",
            resolutionSource = "NBS CPI report releases.",
            resolutionDate = "December 31, 2026",
            timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
            series = mapOf(
                "Yes" to listOf(40, 48, 55, 62, 68),
                "No" to listOf(60, 52, 45, 38, 32)
            )
        )

        val m3 = Market(
            id = 3,
            category = "SPORTS",
            title = "Will the Super Eagles qualify for the 2026 FIFA World Cup?",
            description = "Qualification depends on the final standings of CAF World Cup qualifiers.",
            timeLeft = "3d left",
            totalVotes = 198,
            options = listOf(
                Option("Yes", 121, 61, "bg-emerald-500"),
                Option("No", 77, 39, "bg-rose-500")
            ),
            resolutionCriteria = "Nigeria's Super Eagles must mathematically secure an automatic spot or qualifying playoff win to enter the 2026 World Cup draw.",
            resolutionSource = "FIFA official qualification rankings.",
            resolutionDate = "November 30, 2025",
            timeline = listOf("Apr 1", "Apr 15", "May 1", "May 15", "Today"),
            series = mapOf(
                "Yes" to listOf(55, 52, 58, 60, 61),
                "No" to listOf(45, 48, 42, 40, 39)
            )
        )

        val m4 = Market(
            id = 4,
            category = "TECHNOLOGY",
            title = "Will an AGI benchmark be universally achieved by late 2026?",
            description = "Evaluated against consolidated Sweet-AI and ARC-AGI-2 benchmark results with standard consensus thresholds.",
            timeLeft = "10d left",
            totalVotes = 512,
            options = listOf(
                Option("Yes", 154, 30, "bg-emerald-500"),
                Option("No", 358, 70, "bg-rose-500")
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

        insertMarket(m1)
        insertMarket(m2)
        insertMarket(m3)
        insertMarket(m4)

        // Seed Comments/Arguments for Market 1
        sigmoidDao.insertComment(
            CommentEntity(
                marketId = 1,
                user = "Marcus Adebayo",
                handle = "@marcus",
                avatar = "https://api.dicebear.com/7.x/adventurer/svg?seed=Marcus",
                voted = "Yes",
                time = "4h ago",
                text = "Historically, INEC prepares electoral timelines far in advance to align budgets. It's almost guaranteed to see a formal announcement in late 2026."
            )
        )

        sigmoidDao.insertComment(
            CommentEntity(
                marketId = 1,
                user = "Chidi Okafor",
                handle = "@chidi_ok",
                avatar = "https://api.dicebear.com/7.x/adventurer/svg?seed=Chidi",
                voted = "No",
                time = "10h ago",
                text = "Given the complex bureaucratic and logistic hurdles currently being resolved, they might delay the official schedule release into early 2027."
            )
        )

        // Seed an initial Submission corresponding to the first simulator entry
        sigmoidDao.insertSubmission(
            SubmissionEntity(
                title = "Will Nigeria's central bank launch eNaira v2 with offline payments by Dec 31, 2026?",
                category = "ECONOMY",
                closesOnDisplay = "Dec 31, 2026",
                source = "CBN official digital currency policy documentation",
                criteria = "CBN must formally deploy an app or protocol update featuring decentralized hardware-agnostic offline payments.",
                stateIndex = 0 // Submitted
            )
        )
    }

    private val apiService = SimulatedSigmoidApiService()

    override suspend fun syncMarkets(forceError: Boolean, forceEmpty: Boolean, latencyMs: Long) {
        apiService.forceError = forceError
        apiService.forceEmpty = forceEmpty
        apiService.latencyMs = latencyMs

        // Query the simulated remote service
        val dtoList = apiService.getMarkets()
        
        // 1. Fetch current local markets first to backup user-created markets (id > 4)
        val localMarkets = sigmoidDao.getAllMarkets().first()
        val userMarkets = localMarkets.filter { it.id > 4 }
        
        // 2. Clear all markets and restore user-created ones
        sigmoidDao.deleteAllMarkets()
        userMarkets.forEach { entity ->
            sigmoidDao.insertMarket(entity)
        }
        
        // 3. Save mock remote markets to SQLite (Single Source of Truth)
        dtoList.forEach { dto ->
            val entity = MarketEntity(
                id = dto.id,
                category = dto.category,
                title = dto.title,
                description = dto.description,
                timeLeft = dto.timeLeft,
                totalVotes = dto.totalVotes,
                options = dto.options.map { Option(it.text, it.votes, it.percentage, it.colorHex) },
                resolutionCriteria = dto.resolutionCriteria,
                resolutionSource = dto.resolutionSource,
                resolutionDate = dto.resolutionDate,
                timeline = dto.timeline,
                series = dto.series
            )
            sigmoidDao.insertMarket(entity)
        }
    }

    override suspend fun clearCache() {
        sigmoidDao.deleteAllMarkets()
    }
}
