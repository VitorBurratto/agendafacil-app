package br.ufrn.agendafacil.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufrn.agendafacil.domain.Agenda
import br.ufrn.agendafacil.domain.AtendimentosRepository
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import br.ufrn.agendafacil.domain.HorarioOcupadoException
import br.ufrn.agendafacil.domain.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormMarcar(
    val paciente: String = "",
    val profissional: String = "",
    val data: String = "",
    val hora: String = "",
    val duracao: String = "30",
)

data class ErrosForm(
    val paciente: String?,
    val profissional: String?,
    val data: String?,
    val hora: String?,
    val duracao: String?,
) {
    val isValido: Boolean get() = listOf(paciente, profissional, data, hora, duracao).all { it == null }
}

fun validar(form: FormMarcar): ErrosForm {
    val hora = form.hora.trim().toIntOrNull()
    val duracao = form.duracao.trim().toIntOrNull()
    return ErrosForm(
        paciente = Validador.erroTexto(form.paciente, "Paciente"),
        profissional = Validador.erroTexto(form.profissional, "Profissional"),
        data = Validador.erroData(form.data),
        hora = if (hora == null) "Digite a hora" else Validador.erroHora(hora, duracao ?: 0),
        duracao = if (duracao == null) "Digite a duração" else Validador.erroDuracao(duracao),
    )
}

/** O estado do formulário de marcação. */
data class MarcarEstado(
    val form: FormMarcar,
    val erros: ErrosForm = validar(form),
    val erroSalvar: String? = null,
    val salvoEm: Data? = null,
)

class MarcarViewModel(private val repositorio: AtendimentosRepository, dia: Data) : ViewModel() {

    private val _estado = MutableStateFlow(MarcarEstado(FormMarcar(data = dia.toString())))
    val estado: StateFlow<MarcarEstado> = _estado.asStateFlow()

    fun alterar(form: FormMarcar) {
        _estado.update { it.copy(form = form, erros = validar(form), erroSalvar = null) }
    }

    /** Marca o atendimento. Se falhar, o formulário fica como está e a tela mostra o aviso. */
    fun salvar() {
        val atual = _estado.value
        val form = atual.form
        val data = Data.parse(form.data)
        if (!atual.erros.isValido || data == null) return
        viewModelScope.launch {
            try {
                val agenda = Agenda(repositorio.listar())
                val nova = agenda.marcar(
                    form.paciente,
                    form.profissional,
                    data,
                    form.hora.trim().toInt(),
                    form.duracao.trim().toInt(),
                )
                repositorio.salvar(nova.atendimentos)
                _estado.update { it.copy(salvoEm = data) }
            } catch (ocupado: HorarioOcupadoException) {
                _estado.update { it.copy(erroSalvar = ocupado.message) }
            } catch (falha: FalhaNoRepositorio) {
                _estado.update { it.copy(erroSalvar = mensagemDe(falha)) }
            }
        }
    }
}
