package com.example.compose_clean_architecture.presentation.screens.user

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import com.example.compose_clean_architecture.core.constants.AppConstant
import com.example.compose_clean_architecture.core.error.ErrorLocalization
import com.example.compose_clean_architecture.core.state_status.BaseStatus
import com.example.compose_clean_architecture.domain.entity.UserEntity
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.user.components.UserList
import com.example.compose_clean_architecture.presentation.screens.user.viewModel.UserListViewModel

class UserListScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val viewModel: UserListViewModel = getScreenModel()
        val state by viewModel.state.collectAsState()

        Scaffold(
            topBar = {
                TopAppBar(title = {
                    AppText.TitleMedium("User List")
                })
            }) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                when (val status = state.status) {
                    is BaseStatus.Loading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )

                    is BaseStatus.Failure -> AppText.BodyLarge(
                        ErrorLocalization.getString(status.error),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    is BaseStatus.Success -> {
                        // Smart cast will work here if type is specified in status
                        val users = status.data as? List<UserEntity>
                        if (users != null) {
                            Column(modifier = Modifier.padding(horizontal = AppConstant.horizontalGap16)) {
                                UserList(users = users)
                            }
                        }
                    }

                    else -> {}
                }
            }
        }

        LaunchedEffect(Unit) {
            viewModel.loadUsers()
        }
    }
}
