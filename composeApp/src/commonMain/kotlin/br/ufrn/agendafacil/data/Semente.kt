package br.ufrn.agendafacil.data

import br.ufrn.agendafacil.domain.Atendimento
import br.ufrn.agendafacil.domain.Data

/** Atendimentos de exemplo, usados na primeira vez que o app abre. */
val atendimentosDeExemplo = listOf(
    Atendimento(1, "Ananda Ribeiro", "Dra. Camila Duarte", Data(2026, 11, 18), 9, 30),
    Atendimento(2, "Vítor Almeida", "Dra. Camila Duarte", Data(2026, 11, 18), 10, 60),
    Atendimento(3, "Juliana Pereira", "Dr. Paulo Mendes", Data(2026, 11, 18), 14, 60),
    Atendimento(4, "Rafael Gomes", "Dr. Paulo Mendes", Data(2026, 11, 18), 16, 45),
    Atendimento(5, "Mariana Lopes", "Dra. Camila Duarte", Data(2026, 11, 19), 8, 30),
)
