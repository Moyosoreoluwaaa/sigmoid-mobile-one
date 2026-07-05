package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.data.local.AppDatabase
import com.example.data.repository.SigmoidRepositoryImpl
import com.example.domain.usecase.AddCommentUseCase
import com.example.domain.usecase.CastVoteUseCase
import com.example.domain.usecase.GetCommentsUseCase
import com.example.domain.usecase.GetMarketByIdUseCase
import com.example.domain.usecase.GetMarketsUseCase
import com.example.domain.usecase.GetSubmissionsUseCase
import com.example.domain.usecase.GetUserProfileUseCase
import com.example.domain.usecase.GetVotesUseCase
import com.example.domain.usecase.PopulateInitialDataUseCase
import com.example.domain.usecase.SubmitMarketUseCase
import com.example.domain.usecase.UpdateSubmissionStateUseCase
import com.example.presentation.SigmoidViewModel
import com.example.presentation.ui.SigmoidApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize local SQLite Database and DAOs via Room
        val database = AppDatabase.getDatabase(this)
        val sigmoidDao = database.sigmoidDao()
        val dataStoreManager = com.example.data.local.datastore.DataStoreManager(this)

        // 2. Construct Clean Architecture Repository Implementation
        val repository = SigmoidRepositoryImpl(sigmoidDao, dataStoreManager)

        // 3. Construct Domain Use Cases
        val getMarketsUseCase = GetMarketsUseCase(repository)
        val getMarketByIdUseCase = GetMarketByIdUseCase(repository)
        val getCommentsUseCase = GetCommentsUseCase(repository)
        val getVotesUseCase = GetVotesUseCase(repository)
        val getSubmissionsUseCase = GetSubmissionsUseCase(repository)
        val getUserProfileUseCase = GetUserProfileUseCase(repository)
        val castVoteUseCase = CastVoteUseCase(repository)
        val submitMarketUseCase = SubmitMarketUseCase(repository)
        val updateSubmissionStateUseCase = UpdateSubmissionStateUseCase(repository)
        val addCommentUseCase = AddCommentUseCase(repository)
        val populateInitialDataUseCase = PopulateInitialDataUseCase(repository)

        // 4. Create ViewModel Factory with explicit constructor injection
        val factory = SigmoidViewModel.Factory(
            getMarketsUseCase,
            getMarketByIdUseCase,
            getCommentsUseCase,
            getVotesUseCase,
            getSubmissionsUseCase,
            getUserProfileUseCase,
            castVoteUseCase,
            submitMarketUseCase,
            updateSubmissionStateUseCase,
            addCommentUseCase,
            populateInitialDataUseCase
        )

        // 5. Instantiate ViewModel
        val viewModel = ViewModelProvider(this, factory)[SigmoidViewModel::class.java]

        setContent {
            val isDarkThemePref by viewModel.isDarkTheme.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = isDarkThemePref ?: systemDark
            MyApplicationTheme(darkTheme = darkTheme) {
                SigmoidApp(viewModel = viewModel)
            }
        }
    }
}
