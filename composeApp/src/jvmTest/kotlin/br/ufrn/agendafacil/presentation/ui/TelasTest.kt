package br.ufrn.agendafacil.presentation.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import br.ufrn.agendafacil.conscienciaNegra
import br.ufrn.agendafacil.data.atendimentosDeExemplo
import br.ufrn.agendafacil.diaInicial
import br.ufrn.agendafacil.domain.Agenda
import br.ufrn.agendafacil.presentation.AgendaConteudo
import br.ufrn.agendafacil.presentation.AgendaEstado
import br.ufrn.agendafacil.presentation.FormMarcar
import br.ufrn.agendafacil.presentation.MENSAGEM_SEM_CONEXAO
import br.ufrn.agendafacil.presentation.MarcarEstado
import kotlin.test.Test
import kotlin.test.assertTrue

// Os elementos são encontrados pelo texto ou pela descrição, como o usuário (ou o leitor de tela) os encontra.
@OptIn(ExperimentalTestApi::class)
class TelasTest {

    private val agenda = Agenda(atendimentosDeExemplo)
    private val sucesso = AgendaEstado(
        dia = diaInicial,
        conteudo = AgendaConteudo.Sucesso(agenda.doDia(diaInicial)),
        agenda = agenda,
    )

    @Test
    fun agendaMostraOsAtendimentosDoDia() = runComposeUiTest {
        setContent { AgendaTheme { AgendaScreen(sucesso, {}, {}, {}, {}) } }

        onNodeWithText("18/11/2026").assertExists()
        onNodeWithContentDescription("Ananda Ribeiro", substring = true).assertExists()
    }

    @Test
    fun agendaVaziaMostraConviteEOFeriado() = runComposeUiTest {
        val vazio = sucesso.copy(conteudo = AgendaConteudo.Vazio, feriado = conscienciaNegra)
        setContent { AgendaTheme { AgendaScreen(vazio, {}, {}, {}, {}) } }

        onNodeWithText("Nenhum atendimento neste dia", substring = true).assertExists()
        onNodeWithText("Feriado: Dia da consciência negra").assertExists()
    }

    @Test
    fun erroMostraMensagemETentarDeNovo() = runComposeUiTest {
        var tentou = false
        val erro = sucesso.copy(conteudo = AgendaConteudo.Erro(MENSAGEM_SEM_CONEXAO))
        setContent { AgendaTheme { AgendaScreen(erro, {}, {}, {}, onTentarDeNovo = { tentou = true }) } }

        onNodeWithText(MENSAGEM_SEM_CONEXAO).assertExists()
        onNodeWithText("Tentar de novo").performClick()
        assertTrue(tentou)
    }

    @Test
    fun formularioInvalidoNaoLiberaOBotao() = runComposeUiTest {
        val invalido = MarcarEstado(FormMarcar(paciente = "Carla", data = "2026-02-30", hora = "19"))
        setContent { AgendaTheme { MarcarScreen(invalido, {}, {}, {}) } }

        onNodeWithText("Data inválida, use AAAA-MM-DD").assertExists()
        onNodeWithText("Marcar").assertIsNotEnabled()
    }

    @Test
    fun formularioValidoLiberaOBotao() = runComposeUiTest {
        var salvou = false
        val valido = MarcarEstado(FormMarcar("Carla Souza", "Dr. Paulo Mendes", "2026-11-20", "10", "30"))
        setContent { AgendaTheme { MarcarScreen(valido, {}, onSave = { salvou = true }, onBack = {}) } }

        onNodeWithText("Marcar").assertIsEnabled().performClick()
        assertTrue(salvou)
    }

    @Test
    fun detalheMostraOsDadosDoAtendimento() = runComposeUiTest {
        setContent { AgendaTheme { DetalheScreen(atendimentosDeExemplo.first(), onBack = {}) } }

        onNodeWithText("Ananda Ribeiro").assertExists()
        onNodeWithText("09:00 às 09:30").assertExists()
    }
}
