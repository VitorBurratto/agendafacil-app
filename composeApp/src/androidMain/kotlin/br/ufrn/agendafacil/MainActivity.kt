package br.ufrn.agendafacil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

// Um container por processo: o DataStore não aceita duas instâncias para o mesmo arquivo.
private var container: AppContainer? = null

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val dependencias = container ?: AppContainer(filesDir.path).also { container = it }
        setContent { App(dependencias) }
    }
}
