package br.ufrn.agendafacil.presentation

import app.cash.turbine.test
import br.ufrn.agendafacil.AtendimentosFalsos
import br.ufrn.agendafacil.diaInicial
import br.ufrn.agendafacil.domain.Data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class MarcarViewModelTest {

    @AfterTest
    fun limpar() {
        Dispatchers.resetMain()
    }

    @Test
    fun salvarGuardaOAtendimento() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repositorio = AtendimentosFalsos()
        val vm = MarcarViewModel(repositorio, diaInicial)
        vm.alterar(FormMarcar("Carla Souza", "Dr. Paulo Mendes", "2026-11-20", "10", "30"))

        vm.estado.test {
            awaitItem()
            vm.salvar()
            assertEquals(Data(2026, 11, 20), awaitItem().salvoEm)
        }
        assertEquals("Carla Souza", repositorio.lista.last().paciente)
    }

    @Test
    fun horarioOcupadoMostraAvisoEMantemOFormulario() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = MarcarViewModel(AtendimentosFalsos(), diaInicial)
        val conflito = FormMarcar("Carla Souza", "Dra. Camila Duarte", "2026-11-18", "9", "30")
        vm.alterar(conflito)

        vm.estado.test {
            awaitItem()
            vm.salvar()
            val estado = awaitItem()
            assertEquals("Dra. Camila Duarte já tem atendimento em 18/11/2026 às 9h", estado.erroSalvar)
            assertEquals(conflito, estado.form)
            assertNull(estado.salvoEm)
        }
    }
}
