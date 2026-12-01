package br.ufrn.agendafacil.domain

/** Onde ficam os atendimentos. O domínio só conhece a interface; quem implementa é a camada de dados. */
interface AtendimentosRepository {
    suspend fun listar(): List<Atendimento>

    suspend fun salvar(atendimentos: List<Atendimento>)
}

/** Os feriados nacionais de um ano, vindos da internet ou da última cópia guardada. */
interface FeriadosRepository {
    suspend fun doAno(ano: Int): Calendario
}

/** As falhas que a camada de dados pode devolver, com nome, sem expor a biblioteca usada. */
sealed class FalhaNoRepositorio(mensagem: String, causa: Throwable? = null) : Exception(mensagem, causa) {
    class SemConexao(causa: Throwable? = null) : FalhaNoRepositorio("Sem conexão", causa)

    class RespostaInvalida(detalhe: String, causa: Throwable? = null) :
        FalhaNoRepositorio("Resposta inválida: $detalhe", causa)

    class Armazenamento(causa: Throwable? = null) : FalhaNoRepositorio("Falha ao ler ou gravar no aparelho", causa)
}
