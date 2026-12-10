package com.example.fiscaliza.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fiscaliza.SuspendState
import com.example.fiscaliza.camara.RetrofitClient
import com.example.fiscaliza.toMensagem
import com.example.fiscaliza.ui.composables.DespesaItem
import kotlinx.coroutines.launch

class DespesaListPageViewModel : ViewModel() {

    var state by mutableStateOf<SuspendState<List<DespesaItem>>>(SuspendState.Loading)
        private set

    var tipos by mutableStateOf<List<String>>(emptyList())
        private set

    var tipoSelecionado by mutableStateOf<String?>(null)
        private set

    private var todas: List<DespesaItem> = emptyList()

    fun carregar(deputadoId: Int, ano: Int) {
        viewModelScope.launch {
            state = SuspendState.Loading
            try {
                todas = RetrofitClient.api.listarDespesas(id = deputadoId, ano = ano)
                    .dados
                    .map { it.toDespesaItem() }
                tipos = todas.map { it.tipo }.distinct().sorted()
                tipoSelecionado = null
                filtrar()
            } catch (e: Exception) {
                state = SuspendState.Error(e.toMensagem())
            }
        }
    }

    fun onTipoChange(tipo: String?) {
        tipoSelecionado = tipo
        if (state is SuspendState.Success || state is SuspendState.Empty) filtrar()
    }

    private fun filtrar() {
        val filtradas = if (tipoSelecionado == null) todas else todas.filter { it.tipo == tipoSelecionado }
        state = if (filtradas.isEmpty()) SuspendState.Empty else SuspendState.Success(filtradas)
    }
}
