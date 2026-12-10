package com.example.fiscaliza.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fiscaliza.SuspendState
import com.example.fiscaliza.camara.RetrofitClient
import com.example.fiscaliza.toMensagem
import com.example.fiscaliza.ui.composables.DeputadoDetail
import kotlinx.coroutines.launch
import java.util.Calendar

class DeputadoDetailPageViewModel : ViewModel() {

    var state by mutableStateOf<SuspendState<DeputadoDetail>>(SuspendState.Loading)
        private set

    val ano = Calendar.getInstance().get(Calendar.YEAR)

    fun carregar(deputadoId: Int) {
        viewModelScope.launch {
            state = SuspendState.Loading
            state = try {
                val perfil = RetrofitClient.api.buscarDeputado(deputadoId).dados
                val despesas = RetrofitClient.api.listarDespesas(id = deputadoId, ano = ano).dados
                SuspendState.Success(perfil.toDeputadoDetail(despesas))
            } catch (e: Exception) {
                SuspendState.Error(e.toMensagem())
            }
        }
    }
}