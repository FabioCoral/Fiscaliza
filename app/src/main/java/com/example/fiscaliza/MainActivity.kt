package com.example.fiscaliza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.fiscaliza.ui.composables.DeputadoDetailPage
import com.example.fiscaliza.ui.composables.DeputadoListPage
import com.example.fiscaliza.ui.composables.DespesaListPage
import com.example.fiscaliza.ui.theme.FiscalizaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FiscalizaTheme {
                val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.Lista) }

                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    entryProvider = { route ->
                        when (route) {
                            is AppRoute.Lista -> NavEntry(route) {
                                DeputadoListPage(
                                    onDeputadoClick = { deputado ->
                                        backStack.add(AppRoute.Perfil(deputado.id))
                                    }
                                )
                            }

                            is AppRoute.Perfil -> NavEntry(route) {
                                DeputadoDetailPage(
                                    deputadoId = route.deputadoId,
                                    onBack = { backStack.removeLastOrNull() },
                                    onVerDespesas = { id, nome, ano ->
                                        backStack.add(AppRoute.Despesas(id, nome, ano))
                                    },
                                )
                            }

                            is AppRoute.Despesas -> NavEntry(route) {
                                DespesaListPage(
                                    deputadoId = route.deputadoId,
                                    nome = route.nome,
                                    ano = route.ano,
                                    onBack = { backStack.removeLastOrNull() },
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}

sealed class AppRoute {
    data object Lista : AppRoute()
    data class Perfil(val deputadoId: Int) : AppRoute()
    data class Despesas(val deputadoId: Int, val nome: String, val ano: Int) : AppRoute()
}