package br.ufrn.agendafacil.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ufrn.agendafacil.data.atendimentosDeExemplo
import br.ufrn.agendafacil.diaInicial
import br.ufrn.agendafacil.domain.Agenda
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.Feriado
import br.ufrn.agendafacil.presentation.AgendaConteudo
import br.ufrn.agendafacil.presentation.AgendaEstado

const val TEXTO_DESATUALIZADO = "Sem internet: os feriados podem estar desatualizados."

@Composable
fun AgendaScreen(
    estado: AgendaEstado,
    onDiaChange: (Data) -> Unit,
    onAbrir: (Long) -> Unit,
    onMarcar: () -> Unit,
    onTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopBar("Agenda") },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onMarcar) { Text("Marcar atendimento") }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            DiaSelector(estado.dia, onDiaChange, Modifier.padding(horizontal = 8.dp))
            estado.feriado?.let { Aviso("Feriado: ${it.nome}") }
            if (estado.desatualizado) Aviso(TEXTO_DESATUALIZADO)
            // Sem else: um estado novo na classe selada faz este when deixar de compilar.
            when (val conteudo = estado.conteudo) {
                AgendaConteudo.Carregando -> Carregando("Carregando a agenda")
                AgendaConteudo.Vazio -> EmptyState(
                    "Nenhum atendimento neste dia.\nToque em Marcar atendimento para adicionar um.",
                )
                is AgendaConteudo.Erro -> ErroComTentarDeNovo(conteudo.mensagem, onTentarDeNovo)
                is AgendaConteudo.Sucesso -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(conteudo.atendimentos, key = { it.id }) { atendimento ->
                        AtendimentoCard(atendimento, onClick = { onAbrir(atendimento.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun AgendaDetalheScreen(
    estado: AgendaEstado,
    onDiaChange: (Data) -> Unit,
    onAbrir: (Long) -> Unit,
    onMarcar: () -> Unit,
    onTentarDeNovo: () -> Unit,
) {
    Row(Modifier.fillMaxSize()) {
        AgendaScreen(estado, onDiaChange, onAbrir, onMarcar, onTentarDeNovo, Modifier.weight(0.45f))
        VerticalDivider()
        DetalheScreen(
            atendimento = estado.selecionado?.let { estado.agenda?.buscar(it) },
            onBack = null,
            textoVazio = "Selecione um atendimento na lista.",
            modifier = Modifier.weight(0.55f).fillMaxHeight(),
        )
    }
}

@Composable
fun Aviso(texto: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Text(
            texto,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
fun Carregando(descricao: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = descricao })
    }
}

@Composable
fun ErroComTentarDeNovo(mensagem: String, onTentarDeNovo: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            mensagem,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Button(onClick = onTentarDeNovo) { Text("Tentar de novo") }
    }
}

private val agendaDeExemplo = Agenda(atendimentosDeExemplo)

private val estadoDeExemplo = AgendaEstado(
    dia = diaInicial,
    conteudo = AgendaConteudo.Sucesso(agendaDeExemplo.doDia(diaInicial)),
    agenda = agendaDeExemplo,
    selecionado = 2,
)

@Preview
@Composable
fun AgendaPreview() {
    AgendaTheme { AgendaScreen(estadoDeExemplo, {}, {}, {}, {}) }
}

@Preview
@Composable
fun AgendaVaziaPreview() {
    AgendaTheme {
        AgendaScreen(
            estadoDeExemplo.copy(conteudo = AgendaConteudo.Vazio, feriado = Feriado(diaInicial, "Feriado")),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview
@Composable
fun AgendaEscuraPreview() {
    AgendaTheme(isDark = true) { AgendaScreen(estadoDeExemplo.copy(desatualizado = true), {}, {}, {}, {}) }
}

@Preview(widthDp = 900, heightDp = 600)
@Composable
fun AgendaDetalhePreview() {
    AgendaTheme { AgendaDetalheScreen(estadoDeExemplo, {}, {}, {}, {}) }
}
