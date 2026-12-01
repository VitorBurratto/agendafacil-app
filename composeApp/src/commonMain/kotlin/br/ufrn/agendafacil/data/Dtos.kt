package br.ufrn.agendafacil.data

import br.ufrn.agendafacil.domain.Atendimento
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import br.ufrn.agendafacil.domain.Feriado
import kotlinx.serialization.Serializable

// DTOs: o formato do JSON, separado das entidades do domínio. Se o formato mudar,
// mudam o DTO e a conversão; o domínio e as telas continuam iguais.

/** Um atendimento como fica guardado no aparelho. */
@Serializable
data class AtendimentoDto(
    val id: Long,
    val paciente: String,
    val profissional: String,
    val data: String,
    val hora: Int,
    val duracao: Int,
)

fun AtendimentoDto.paraDominio() = Atendimento(
    id = id,
    paciente = paciente,
    profissional = profissional,
    data = Data.parse(data) ?: throw FalhaNoRepositorio.RespostaInvalida("data $data"),
    hora = hora,
    duracao = duracao,
)

fun Atendimento.paraDto() = AtendimentoDto(id, paciente, profissional, data.toString(), hora, duracao)

/** Um feriado como vem da BrasilAPI: {"date":"2026-11-20","name":"Dia da consciência negra","type":"national"}. */
@Serializable
data class FeriadoDto(val date: String, val name: String, val type: String = "")

fun FeriadoDto.paraDominio() = Feriado(
    data = Data.parse(date) ?: throw FalhaNoRepositorio.RespostaInvalida("data $date"),
    nome = name,
)

fun Feriado.paraDto() = FeriadoDto(data.toString(), nome)
