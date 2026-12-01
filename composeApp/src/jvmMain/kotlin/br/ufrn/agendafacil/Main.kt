package br.ufrn.agendafacil

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.io.File

/** Pasta dos dados no desktop: AGENDA_DADOS, se existir, ou ~/.agendafacil. */
private fun pastaDeDados(): String {
    val pasta = System.getenv("AGENDA_DADOS") ?: "${System.getProperty("user.home")}/.agendafacil"
    File(pasta).mkdirs()
    return pasta
}

fun main() {
    val container = AppContainer(pastaDeDados())
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "AgendaFácil",
            state = rememberWindowState(width = 420.dp, height = 820.dp),
        ) {
            App(container)
        }
    }
}
