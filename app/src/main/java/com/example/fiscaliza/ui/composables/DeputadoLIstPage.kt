package com.example.fiscaliza.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.fiscaliza.SuspendState
import com.example.fiscaliza.viewmodel.DeputadoListPageViewModel


private val ufs = listOf(
    null, "AC", "AL", "AM", "AP", "BA", "CE", "DF", "ES", "GO", "MA", "MG", "MS", "MT",
    "PA", "PB", "PE", "PI", "PR", "RJ", "RN", "RO", "RR", "RS", "SC", "SE", "SP", "TO",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeputadoListPage(
    viewModel: DeputadoListPageViewModel = viewModel(),
    onDeputadoClick: (DeputadoListItem) -> Unit,
) {
    val state = viewModel.state

    LaunchedEffect(Unit) {
        viewModel.carregar()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Fiscaliza") }) },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = viewModel.busca,
                onValueChange = viewModel::onBuscaChange,
                placeholder = { Text("Buscar deputado pelo nome") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ufs) { uf ->
                    FilterChip(
                        selected = uf == viewModel.ufSelecionada,
                        onClick = { viewModel.onUfChange(uf) },
                        label = { Text(uf ?: "Todos") },
                    )
                }
            }
            Box(Modifier.weight(1f)) {
                when (state) {
                    is SuspendState.Loading -> LoadingView()

                    is SuspendState.Empty -> EmptyView("Nenhum deputado encontrado")

                    is SuspendState.Error -> ErrorView(
                        mensagem = state.errorMessage,
                        onRetry = viewModel::carregar,
                    )

                    is SuspendState.Success -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.data, key = { it.id }) { deputado ->
                            DeputadoCard(deputado) { onDeputadoClick(deputado) }
                        }
                    }
                }
            }

            Text(
                text = "Fonte: Câmara dos Deputados – Dados Abertos",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun DeputadoCard(deputado: DeputadoListItem, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (deputado.urlFoto != null) {
                AsyncImage(
                    model = deputado.urlFoto,
                    contentDescription = "Foto de ${deputado.nome}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape),
                )
            } else {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(56.dp))
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = deputado.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = deputado.partidoUf,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

data class DeputadoListItem(
    val id: Int,
    val nome: String,
    val partidoUf: String,
    val urlFoto: String?,
)