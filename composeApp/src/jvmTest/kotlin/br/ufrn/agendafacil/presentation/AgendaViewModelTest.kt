package br.ufrn.agendafacil.presentation

import app.cash.turbine.test
import br.ufrn.agendafacil.AtendimentosFalsos
import br.ufrn.agendafacil.FeriadosFalsos
import br.ufrn.agendafacil.conscienciaNegra
import br.ufrn.agendafacil.diaInicial
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class AgendaViewModelTest {

    @AfterTest
    fun limpar() {
        Dispatchers.resetMain()
    }

    @Test
    fun carregandoDepoisSucesso() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = AgendaViewModel(AtendimentosFalsos(), FeriadosFalsos(), diaInicial)

        vm.estado.test {
            assertEquals(AgendaConteudo.Carregando, awaitItem().conteudo)
            val sucesso = assertIs<AgendaConteudo.Sucesso>(awaitItem().conteudo)
            assertEquals(4, sucesso.atendimentos.size)
        }
    }

    @Test
    fun diaSemAtendimentoMostraVazioEOFeriado() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = AgendaViewModel(AtendimentosFalsos(), FeriadosFalsos(), Data(2026, 11, 20))

        vm.estado.test {
            assertEquals(AgendaConteudo.Carregando, awaitItem().conteudo)
            val estado = awaitItem()
            assertEquals(AgendaConteudo.Vazio, estado.conteudo)
            assertEquals(conscienciaNegra, estado.feriado)
        }
    }

    @Test
    fun semConexaoMostraErro() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = AgendaViewModel(AtendimentosFalsos(), FeriadosFalsos(FalhaNoRepositorio.SemConexao()), diaInicial)

        vm.estado.test {
            assertEquals(AgendaConteudo.Carregando, awaitItem().conteudo)
            assertEquals(AgendaConteudo.Erro(MENSAGEM_SEM_CONEXAO), awaitItem().conteudo)
        }
    }

    @Test
    fun respostaInvalidaMostraOutraMensagem() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val falha = FalhaNoRepositorio.RespostaInvalida("status 500")
        val vm = AgendaViewModel(AtendimentosFalsos(), FeriadosFalsos(falha), diaInicial)

        vm.estado.test {
            assertEquals(AgendaConteudo.Carregando, awaitItem().conteudo)
            assertEquals(AgendaConteudo.Erro(MENSAGEM_RESPOSTA_INVALIDA), awaitItem().conteudo)
        }
    }

    @Test
    fun tentarDeNovoDepoisDoErro() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val feriados = FeriadosFalsos(FalhaNoRepositorio.SemConexao())
        val vm = AgendaViewModel(AtendimentosFalsos(), feriados, diaInicial)

        vm.estado.test {
            assertEquals(AgendaConteudo.Carregando, awaitItem().conteudo)
            assertIs<AgendaConteudo.Erro>(awaitItem().conteudo)

            feriados.falha = null
            vm.tentarDeNovo()

            assertEquals(AgendaConteudo.Carregando, awaitItem().conteudo)
            assertIs<AgendaConteudo.Sucesso>(awaitItem().conteudo)
        }
    }
}
