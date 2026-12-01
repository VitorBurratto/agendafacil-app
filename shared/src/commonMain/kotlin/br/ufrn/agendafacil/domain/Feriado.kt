package br.ufrn.agendafacil.domain

data class Feriado(val data: Data, val nome: String)

/** Os feriados de um ano. [desatualizado] indica que vieram da cópia guardada, sem conexão. */
data class Calendario(val feriados: List<Feriado>, val desatualizado: Boolean = false) {
    fun doDia(dia: Data): Feriado? = feriados.find { it.data == dia }
}
