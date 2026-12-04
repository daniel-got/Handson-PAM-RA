package com.itera.pam.p6.solusi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Hands-on 2: Repository Pattern & Loading State

class UserRepository {
    suspend fun getUsers(): List<RemoteUser> = fetchUsers()
}

sealed class UiState {
    data object Loading : UiState()
    data class Success(val users: List<RemoteUser>) : UiState()
    data class Error(val message: String) : UiState()
}

class UserListStateHolder(
    private val repository: UserRepository = UserRepository()
) {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    suspend fun load() {
        _state.value = UiState.Loading
        try {
            val users = repository.getUsers()
            _state.value = UiState.Success(users)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Terjadi kesalahan")
        }
    }
}

@Composable
fun Handson2ScreenSolusi() {
    val holder = remember { UserListStateHolder() }
    val state by holder.state.collectAsState()

    LaunchedEffect(Unit) {
        holder.load()
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 2: Repository Pattern & Loading State")
        when (val current = state) {
            UiState.Loading -> Text("Memuat data dari repository...")
            is UiState.Success -> {
                Text("Berhasil memuat ${current.users.size} user:")
                current.users.forEach { user ->
                    Text("- ${user.name}")
                }
            }
            is UiState.Error -> Text("Error: ${current.message}")
        }
    }
}
