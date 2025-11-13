package com.example.plataforma_final.ui.compose

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plataforma_final.domain.model.User
import com.example.plataforma_final.ui.TutoriaViewModel
import com.example.plataforma_final.ui.TutoriaUiState
import com.example.plataforma_final.ui.UserRole
import com.example.plataforma_final.ui.theme.TutoresTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TutoresTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    val viewModel: TutoriaViewModel = viewModel()
                    val uiState by viewModel.uiState.collectAsState()

                    // 🔹 Log para verificar datos
                    Log.d("MainActivity", "Usuarios recibidos: ${uiState.users.size}, error: ${uiState.errorMessage}")

                    TutoriaScreen(
                        state = uiState,
                        onRoleSelected = viewModel::onRoleSelected,
                        onRetry = viewModel::retry,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TutoriaScreen(
    state: TutoriaUiState,
    onRoleSelected: (UserRole) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "TUTORIA",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
        )

        RoleSelector(
            currentRole = state.currentRole,
            onRoleSelected = onRoleSelected
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Column {
                TutorTableHeader()
                when {
                    state.isLoading -> LoadingState()
                    state.errorMessage != null -> ErrorState(
                        message = state.errorMessage,
                        onRetry = onRetry
                    )
                    state.users.isEmpty() -> EmptyState()
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            items(state.users) { user ->
                                TutorTableRow(user)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderText("Nombre")
        HeaderText("Correo")
        HeaderText("Ubicación")
    }
}

@Composable
private fun RowScope.HeaderText(text: String) {
    Text(
        text = text.uppercase(),
        color = MaterialTheme.colorScheme.onPrimary,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.weight(1f, fill = true)
    )
}

@Composable
private fun TutorTableRow(user: User) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RowText("${user.nombre} ${user.apellido}")
        RowText(user.email ?: "Sin correo")
        RowText(user.ciudad ?: user.provincia ?: "Sin ubicación")
    }
}

@Composable
private fun RowScope.RowText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.weight(1f, fill = true),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun RoleSelector(
    currentRole: UserRole,
    onRoleSelected: (UserRole) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        UserRole.entries.forEach { role ->
            val selected = currentRole == role
            OutlinedButton(
                onClick = { onRoleSelected(role) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = role.displayName.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
            text = "Cargando usuarios...",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ocurrió un error",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedButton(onClick = onRetry) {
            Text(text = "Reintentar")
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Sin usuarios disponibles",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "No encontramos usuarios para este rol. Intenta sincronizar más tarde.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TutoriaScreenPreview() {
    TutoresTheme {
        TutoriaScreen(
            state = TutoriaUiState(
                users = listOf(
                    User(
                        id = 1,
                        nombre = "María",
                        apellido = "López",
                        email = "maria@example.com",
                        telefono = "123456",
                        rol = "tutor",
                        provincia = "Córdoba",
                        departamento = "Río Segundo",
                        ciudad = "Villa del Rosario"
                    ),
                    User(
                        id = 2,
                        nombre = "Juan",
                        apellido = "Pérez",
                        email = null,
                        telefono = null,
                        rol = "tutor",
                        provincia = "Córdoba",
                        departamento = null,
                        ciudad = "Villa María"
                    )
                )
            ),
            onRoleSelected = {},
            onRetry = {},
            modifier = Modifier.padding(24.dp)
        )
    }
}