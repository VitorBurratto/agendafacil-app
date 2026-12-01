package br.ufrn.agendafacil.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ufrn.agendafacil.presentation.FormMarcar
import br.ufrn.agendafacil.presentation.MarcarEstado

/** Só mostra o erro de um campo depois que a pessoa começou a preenchê-lo. */
private fun mostrar(valor: String, erro: String?) = if (valor.isBlank()) null else erro

@Composable
fun MarcarScreen(estado: MarcarEstado, onChange: (FormMarcar) -> Unit, onSave: () -> Unit, onBack: () -> Unit) {
    val form = estado.form
    val erros = estado.erros
    Scaffold(topBar = { TopBar("Marcar atendimento", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InputField(
                "Paciente",
                form.paciente,
                { onChange(form.copy(paciente = it)) },
                mostrar(form.paciente, erros.paciente),
            )
            InputField(
                "Profissional",
                form.profissional,
                { onChange(form.copy(profissional = it)) },
                mostrar(form.profissional, erros.profissional),
            )
            InputField(
                "Data",
                form.data,
                { onChange(form.copy(data = it)) },
                mostrar(form.data, erros.data),
                dica = "AAAA-MM-DD",
            )
            InputField(
                "Hora de início",
                form.hora,
                { onChange(form.copy(hora = it)) },
                mostrar(form.hora, erros.hora),
                KeyboardType.Number,
                "8 a 17",
            )
            InputField(
                "Duração (minutos)",
                form.duracao,
                { onChange(form.copy(duracao = it)) },
                mostrar(form.duracao, erros.duracao),
                KeyboardType.Number,
                "15 a 120",
            )

            if (estado.erroSalvar != null) {
                Text(
                    estado.erroSalvar,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            if (!erros.isValido) {
                Text("Preencha todos os campos corretamente.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = onSave, enabled = erros.isValido, modifier = Modifier.fillMaxWidth()) {
                Text("Marcar")
            }
        }
    }
}

@Preview
@Composable
fun MarcarPreview() {
    AgendaTheme { MarcarScreen(MarcarEstado(FormMarcar()), {}, {}, {}) }
}

@Preview
@Composable
fun MarcarComErroPreview() {
    AgendaTheme {
        MarcarScreen(
            MarcarEstado(
                FormMarcar("Ananda Ribeiro", "Dra. Camila Duarte", "2026-02-30", "19", "20"),
                erroSalvar = "Dra. Camila Duarte já tem atendimento em 18/11/2026 às 9h",
            ),
            {},
            {},
            {},
        )
    }
}
