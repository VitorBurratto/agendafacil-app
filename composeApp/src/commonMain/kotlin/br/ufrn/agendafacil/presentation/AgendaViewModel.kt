package br.ufrn.agendafacil.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufrn.agendafacil.domain.Agenda
import br.ufrn.agendafacil.domain.Atendimento
import br.ufrn.agendafacil.domain.AtendimentosRepository
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import br.ufrn.agendafacil.domain.Feriado
import br.ufrn.agendafacil.domain.FeriadosRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** O que a lista do dia mostra. A tela trata cada caso num `when` sem `else`. */
sealed interface AgendaConteudo {
    data object Carregando : AgendaConteudo

    data object Vazio : AgendaConteudo

    data class Sucesso(val atendimentos: List<Atendimento>) : AgendaConteudo

    data class Erro(val mensagem: String) : AgendaConteudo
}

/** O estado da tela da agenda. */
data class AgendaEstado(
    val dia: Data,
    val conteudo: AgendaConteudo = AgendaConteudo.Carregando,
    val agenda: Agenda? = null,
    val feriado: Feriado? = null,
    val desatualizado: Boolean = false,
    val selecionado: Long? = null,
)

const val MENSAGEM_SEM_CONEXAO = "Sem conexão com a internet. Confira a rede e tente de novo."
const val MENSAGEM_RESPOSTA_INVALIDA = "O serviço de feriados respondeu algo inesperado. Tente de novo mais tarde."
const val MENSAGEM_ARMAZENAMENTO = "Não foi possível ler ou gravar a agenda no aparelho."

fun mensagemDe(falha: FalhaNoRepositorio): String = when (falha) {
    is FalhaNoRepositorio.SemConexao -> MENSAGEM_SEM_CONEXAO
    is FalhaNoRepositorio.RespostaInvalida -> MENSAGEM_RESPOSTA_INVALIDA
    is FalhaNoRepositorio.Armazenamento -> MENSAGEM_ARMAZENAMENTO
}

/** Junta os atendimentos guardados no aparelho com os feriados vindos da internet. */
class AgendaViewModel(
    private val atendimentos: AtendimentosRepository,
    private val feriados: FeriadosRepository,
    diaInicial: Data,
) : ViewModel() {

    private val _estado = MutableStateFlow(AgendaEstado(dia = diaInicial))
    val estado: StateFlow<AgendaEstado> = _estado.asStateFlow()

    private var carga: Job? = null

    init {
        carregar(diaInicial)
    }

    fun mudarDia(dia: Data) = carregar(dia)

    fun tentarDeNovo() = carregar(_estado.value.dia)

    fun selecionar(id: Long?) {
        _estado.update { it.copy(selecionado = id) }
    }

    private fun carregar(dia: Data) {
        carga?.cancel() // se a pessoa trocar de dia rápido, a busca anterior é cancelada
        _estado.update { it.copy(dia = dia, conteudo = AgendaConteudo.Carregando) }
        carga = viewModelScope.launch {
            var agenda = _estado.value.agenda
            try {
                agenda = Agenda(atendimentos.listar())
                val calendario = feriados.doAno(dia.ano)
                val doDia = agenda.doDia(dia)
                _estado.update {
                    it.copy(
                        agenda = agenda,
                        feriado = calendario.doDia(dia),
                        desatualizado = calendario.desatualizado,
                        conteudo = if (doDia.isEmpty()) AgendaConteudo.Vazio else AgendaConteudo.Sucesso(doDia),
                    )
                }
            } catch (falha: FalhaNoRepositorio) {
                _estado.update { it.copy(agenda = agenda, conteudo = AgendaConteudo.Erro(mensagemDe(falha))) }
            }
        }
    }
}
