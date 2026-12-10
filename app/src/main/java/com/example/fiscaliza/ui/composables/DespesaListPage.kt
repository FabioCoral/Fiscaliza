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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fiscaliza.SuspendState
import com.example.fiscaliza.camara.formatarReais
import com.example.fiscaliza.viewmodel.DespesaListPageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DespesaListPage(
    viewModel: DespesaListPageViewModel = viewModel(),
    deputadoId: Int,
    nome: String,
    ano: Int,
    onBack: () -> Unit,
) {
    val state = viewModel.state

    LaunchedEffect(deputadoId, ano) {
        viewModel.carregar(deputadoId, ano)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("$nome · $ano", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (viewModel.tipos.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = viewModel.tipoSelecionado == null,
                            onClick = { viewModel.onTipoChange(null) },
                            label = { Text("Todas") },
                        )
                    }
                    items(viewModel.tipos) { tipo ->
                        FilterChip(
                            selected = tipo == viewModel.tipoSelecionado,
                            onClick = { viewModel.onTipoChange(tipo) },
                            label = {
                                Text(
                                    text = formatarTipo(tipo),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 180.dp),
                                )
                            },
                        )
                    }
                }
            }

            Box(Modifier.weight(1f)) {
                when (state) {
                    is SuspendState.Loading -> LoadingView()

                    is SuspendState.Empty -> EmptyView("Nenhuma despesa encontrada para este período")

                    is SuspendState.Error -> ErrorView(
                        mensagem = state.errorMessage,
                        onRetry = { viewModel.carregar(deputadoId, ano) },
                    )

                    is SuspendState.Success -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.data) { despesa ->
                            DespesaCard(despesa)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DespesaCard(despesa: DespesaItem) {
    val uriHandler = LocalUriHandler.current

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = formatarTipo(despesa.tipo),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatarReais(despesa.valor),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = despesa.fornecedor,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            despesa.documento?.let {
                Text(
                    text = "CNPJ/CPF: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = despesa.data,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (despesa.valor < 0) {
                Text(
                    text = "Estorno",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }

            despesa.urlNota?.let { url ->
                TextButton(
                    onClick = { uriHandler.openUri(url) },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("Ver nota fiscal")
                }
            }
        }
    }
}

private fun formatarTipo(tipo: String) =
    tipo.lowercase().replaceFirstChar { it.uppercase() }

data class DespesaItem(
    val tipo: String,
    val fornecedor: String,
    val documento: String?,
    val data: String,
    val valor: Double,
    val urlNota: String?,
)