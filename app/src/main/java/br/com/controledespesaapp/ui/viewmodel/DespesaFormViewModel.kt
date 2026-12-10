package br.com.controledespesaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import br.com.controledespesaapp.dao.DespesaDao
import br.com.controledespesaapp.model.Despesa
import br.com.controledespesaapp.ui.screen.DespesaFormScreenUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DespesaFormViewModel : ViewModel() {

    private val dao = DespesaDao()

    private val _uiState = MutableStateFlow(
        DespesaFormScreenUiState()
    )

    val uiState = _uiState.asStateFlow()

    fun atualizarDescricao(novaDescricao: String) {
        _uiState.update {
            it.copy(descricao = novaDescricao)
        }
    }

    fun atualizarValor(novoValor: String) {
        _uiState.update {
            it.copy(valor = novoValor)
        }
    }

    fun atualizarCategoria(novaCategoria: String) {
        _uiState.update {
            it.copy(categoria = novaCategoria)
        }
    }

    fun salvar() {
        val estadoAtual = _uiState.value

        val valorConvertido = estadoAtual.valor
            .replace(",", ".")
            .toDoubleOrNull() ?: 0.0

        val novaDespesa = Despesa(
            descricao = estadoAtual.descricao,
            valor = valorConvertido,
            categoria = estadoAtual.categoria
        )

        dao.salvar(novaDespesa)
    }
}
