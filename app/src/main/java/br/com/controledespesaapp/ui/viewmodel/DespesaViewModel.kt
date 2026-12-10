package br.com.controledespesaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.controledespesaapp.dao.DespesaDao
import br.com.controledespesaapp.model.Despesa
import br.com.controledespesaapp.ui.screen.DespesaScreenUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DespesaViewModel : ViewModel() {

    private val dao = DespesaDao()

    private val _uiState = MutableStateFlow(
        DespesaScreenUiState()
    )

    val uiState = _uiState.asStateFlow()

    private var todasDespesas: List<Despesa> = emptyList()

    init {
        viewModelScope.launch {
            dao.despesas().collect { listaDespesas ->

                todasDespesas = listaDespesas

                aplicarFiltro(_uiState.value.textoFiltro)
            }
        }
    }

    fun atualizarFiltro(novoTexto: String) {
        _uiState.update {
            it.copy(textoFiltro = novoTexto)
        }

        aplicarFiltro(novoTexto)
    }

    private fun aplicarFiltro(texto: String) {

        val despesasFiltradas = if (texto.isBlank()) {
            todasDespesas
        } else {
            todasDespesas.filter { despesa ->
                despesa.descricao.contains(
                    texto,
                    ignoreCase = true
                ) || despesa.categoria.contains(
                    texto,
                    ignoreCase = true
                )
            }
        }

        _uiState.update {
            it.copy(
                despesas = despesasFiltradas,
                totalGasto = despesasFiltradas.sumOf { despesa ->
                    despesa.valor
                }
            )
        }
    }

    fun removerDespesa(despesa: Despesa) {
        dao.remover(despesa)
    }
}
