package com.example.fiscaliza.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fiscaliza.SuspendState
import com.example.fiscaliza.camara.RetrofitClient
import com.example.fiscaliza.toMensagem
import com.example.fiscaliza.ui.composables.DeputadoListItem
import kotlinx.coroutines.launch

class DeputadoListPageViewModel : ViewModel() {

    var state by mutableStateOf<SuspendState<List<DeputadoListItem>>>(SuspendState.Loading)
        private set

    var ufSelecionada by mutableStateOf<String?>(null)
        private set

    var busca by mutableStateOf("")
        private set

    private var todos: List<DeputadoListItem> = emptyList()

    fun carregar() {
        viewModelScope.launch {
            state = SuspendState.Loading
            try {
                todos = RetrofitClient.api.listarDeputados(uf = ufSelecionada)
                    .dados
                    .map { it.toDeputadoListItem() }
                filtrar()
            } catch (e: Exception) {
                state = SuspendState.Error(e.toMensagem())
            }
        }
    }

    fun onUfChange(uf: String?) {
        ufSelecionada = uf
        carregar()
    }

    fun onBuscaChange(texto: String) {
        busca = texto
        if (state is SuspendState.Success || state is SuspendState.Empty) filtrar()
    }

    private fun filtrar() {
        val filtrados = todos.filter { it.nome.contains(busca.trim(), ignoreCase = true) }
        state = if (filtrados.isEmpty()) SuspendState.Empty else SuspendState.Success(filtrados)
    }
}
