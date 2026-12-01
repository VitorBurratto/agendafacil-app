package br.ufrn.agendafacil

import br.ufrn.agendafacil.data.atendimentosDeExemplo
import br.ufrn.agendafacil.domain.Atendimento
import br.ufrn.agendafacil.domain.AtendimentosRepository
import br.ufrn.agendafacil.domain.Calendario
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import br.ufrn.agendafacil.domain.Feriado
import br.ufrn.agendafacil.domain.FeriadosRepository
import kotlinx.coroutines.delay

val conscienciaNegra = Feriado(Data(2026, 11, 20), "Dia da consciência negra")

/** Dublê dos atendimentos: guarda numa lista em memória, com uma demora em tempo virtual. */
class AtendimentosFalsos(var lista: List<Atendimento> = atendimentosDeExemplo) : AtendimentosRepository {
    override suspend fun listar(): List<Atendimento> {
        delay(100)
        return lista
    }

    override suspend fun salvar(atendimentos: List<Atendimento>) {
        delay(100)
        lista = atendimentos
    }
}

/** Dublê dos feriados: responde o Dia da Consciência Negra, ou a [falha] configurada. */
class FeriadosFalsos(var falha: FalhaNoRepositorio? = null) : FeriadosRepository {
    override suspend fun doAno(ano: Int): Calendario {
        delay(1_000)
        falha?.let { throw it }
        return Calendario(listOf(conscienciaNegra))
    }
}
