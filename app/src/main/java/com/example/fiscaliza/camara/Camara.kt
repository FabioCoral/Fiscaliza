package com.example.fiscaliza.camara

import com.example.fiscaliza.ui.composables.DespesaItem as appDespesaItem
import com.example.fiscaliza.ui.composables.CategoriaGasto as appCategoriaGasto
import com.example.fiscaliza.ui.composables.DeputadoDetail as appDeputadoDetail
import com.example.fiscaliza.ui.composables.DeputadoListItem as appDeputadoListItem
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.util.Locale

object Camara {

    @Serializable
    data class ListaDeputados(val dados: List<DeputadoListItem>)

    @Serializable
    data class PerfilDeputado(val dados: DeputadoDetalhe)

    @Serializable
    data class ListaDespesas(val dados: List<Despesa>)

    @Serializable
    data class DeputadoListItem(
        val id: Int,
        val nome: String,
        val siglaPartido: String? = null,
        val siglaUf: String? = null,
        val urlFoto: String? = null,
    ){
        fun toDeputadoListItem() = appDeputadoListItem(
            id = id,
            nome = nome,
            partidoUf = "${siglaPartido ?: "Sem partido"} · ${siglaUf ?: "--"}",
            urlFoto = urlFoto,
        )
    }
    @Serializable
    data class DeputadoDetalhe(
        val id: Int,
        val ultimoStatus: UltimoStatus,
    ) {
        fun toDeputadoDetail(despesas: List<Despesa>) = appDeputadoDetail(
            id = id,
            nome = ultimoStatus.nome,
            partidoUf = "${ultimoStatus.siglaPartido ?: "Sem partido"} · ${ultimoStatus.siglaUf ?: "--"}",
            urlFoto = ultimoStatus.urlFoto,
            email = ultimoStatus.email ?: ultimoStatus.gabinete?.email,
            telefone = ultimoStatus.gabinete?.telefone,
            total = despesas.sumOf { it.valorLiquido },
            categorias = despesas
                .groupBy { it.tipoDespesa }
                .map { (tipo, lista) -> appCategoriaGasto(tipo, lista.sumOf { it.valorLiquido }) }
                .sortedByDescending { it.total },
        )
    }

    @Serializable
    data class UltimoStatus(
        val nome: String,
        val siglaPartido: String? = null,
        val siglaUf: String? = null,
        val urlFoto: String? = null,
        val email: String? = null,
        val situacao: String? = null,
        val gabinete: Gabinete? = null,
    )

    @Serializable
    data class Gabinete(
        val email: String? = null,
        val telefone: String? = null,
    )
    @Serializable
    data class Despesa(
        val tipoDespesa: String,
        val dataDocumento: String? = null,
        val valorLiquido: Double = 0.0,
        val nomeFornecedor: String? = null,
        val cnpjCpfFornecedor: String? = null,
        val urlDocumento: String? = null,
    ) {
        fun toDespesaItem() = appDespesaItem(
            tipo = tipoDespesa,
            fornecedor = nomeFornecedor ?: "Fornecedor não informado",
            documento = mascararDocumento(cnpjCpfFornecedor),
            data = formatarData(dataDocumento),
            valor = valorLiquido,
            urlNota = urlDocumento?.takeIf { it.isNotBlank() },
        )
    }
}

fun formatarData(iso: String?): String {
    val partes = iso?.take(10)?.split("-") ?: return "Sem data"
    if (partes.size != 3) return "Sem data"
    return "${partes[2]}/${partes[1]}/${partes[0]}"
}

fun mascararDocumento(doc: String?): String? {
    if (doc == null) return null
    return when (doc.length) {
        11 -> "***.${doc.substring(3, 6)}.${doc.substring(6, 9)}-**"
        14 -> doc
        else -> null
    }
}

fun formatarReais(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor)