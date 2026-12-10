package com.example.fiscaliza.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.fiscaliza.SuspendState
import com.example.fiscaliza.camara.formatarReais
import com.example.fiscaliza.viewmodel.DeputadoDetailPageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeputadoDetailPage(
    viewModel: DeputadoDetailPageViewModel = viewModel(),
    deputadoId: Int,
    onBack: () -> Unit,
    onVerDespesas: (id: Int, nome: String, ano: Int) -> Unit,
) {
    val state = viewModel.state

    LaunchedEffect(deputadoId) {
        viewModel.carregar(deputadoId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Perfil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                is SuspendState.Loading -> LoadingView()

                is SuspendState.Empty -> EmptyView("Deputado não encontrado")

                is SuspendState.Error -> ErrorView(
                    mensagem = state.errorMessage,
                    onRetry = { viewModel.carregar(deputadoId) },
                )

                is SuspendState.Success -> PerfilConteudo(
                    detail = state.data,
                    ano = viewModel.ano,
                    onVerDespesas = onVerDespesas,
                )
            }
        }
    }
}

@Composable
private fun PerfilConteudo(
    detail: DeputadoDetail,
    ano: Int,
    onVerDespesas: (id: Int, nome: String, ano: Int) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            if (detail.urlFoto != null) {
                AsyncImage(
                    model = detail.urlFoto,
                    contentDescription = "Foto de ${detail.nome}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                )
            } else {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(120.dp))
            }
        }

        item {
            Text(
                text = detail.nome,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = detail.partidoUf,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("E-mail: ${detail.email ?: "não informado"}")
                    detail.telefone?.let { Text("Telefone: (61) $it") }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Total das despesas recentes de $ano")
                    Text(
                        text = formatarReais(detail.total),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (detail.categorias.isEmpty()) {
            item {
                Text(
                    text = "Nenhuma despesa registrada em $ano",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item {
                Text(
                    text = "Gastos por categoria",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            items(detail.categorias) { categoria ->
                CategoriaLinha(categoria, detail.total)
            }

            item {
                Button(
                    onClick = { onVerDespesas(detail.id, detail.nome, ano) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Ver todas as despesas")
                }
            }
        }
    }
}

@Composable
private fun CategoriaLinha(categoria: CategoriaGasto, total: Double) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = categoria.tipo.lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatarReais(categoria.total),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { if (total > 0) (categoria.total / total).toFloat().coerceIn(0f, 1f) else 0f },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

data class DeputadoDetail(
    val id: Int,
    val nome: String,
    val partidoUf: String,
    val urlFoto: String?,
    val email: String?,
    val telefone: String?,
    val total: Double,
    val categorias: List<CategoriaGasto>,
)

data class CategoriaGasto(
    val tipo: String,
    val total: Double,
)