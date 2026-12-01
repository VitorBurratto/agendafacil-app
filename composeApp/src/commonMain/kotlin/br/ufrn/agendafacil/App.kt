package br.ufrn.agendafacil

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import androidx.window.core.layout.WindowSizeClass
import br.ufrn.agendafacil.domain.AtendimentosRepository
import br.ufrn.agendafacil.domain.Data
import br.ufrn.agendafacil.domain.FeriadosRepository
import br.ufrn.agendafacil.presentation.AgendaViewModel
import br.ufrn.agendafacil.presentation.MarcarViewModel
import br.ufrn.agendafacil.presentation.ui.AgendaDetalheScreen
import br.ufrn.agendafacil.presentation.ui.AgendaScreen
import br.ufrn.agendafacil.presentation.ui.AgendaTheme
import br.ufrn.agendafacil.presentation.ui.Carregando
import br.ufrn.agendafacil.presentation.ui.DetalheScreen
import br.ufrn.agendafacil.presentation.ui.MarcarScreen
import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
data class Detalhe(val id: Long)

@Serializable
object Marcar

val diaInicial = Data(2026, 11, 18)

@Composable
fun App(container: AppContainer) {
    AgendaTheme {
        Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
            val tamanho = currentWindowAdaptiveInfo().windowSizeClass
            AppContent(
                atendimentos = container.atendimentos,
                feriados = container.feriados,
                isLargo = tamanho.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND),
            )
        }
    }
}

/**
 * Só navegação: o estado de cada tela fica no seu ViewModel, que recebe os repositórios por parâmetro.
 * O AgendaViewModel fica fora do NavHost para sobreviver à navegação entre as telas.
 */
@Composable
fun AppContent(atendimentos: AtendimentosRepository, feriados: FeriadosRepository, isLargo: Boolean) {
    val navController = rememberNavController()
    val agendaVm = viewModel { AgendaViewModel(atendimentos, feriados, diaInicial) }
    val agenda by agendaVm.estado.collectAsStateWithLifecycle()

    NavHost(navController, startDestination = Home) {
        composable<Home> {
            if (isLargo) {
                AgendaDetalheScreen(
                    estado = agenda,
                    onDiaChange = agendaVm::mudarDia,
                    onAbrir = agendaVm::selecionar,
                    onMarcar = { navController.navigate(Marcar) },
                    onTentarDeNovo = agendaVm::tentarDeNovo,
                )
            } else {
                AgendaScreen(
                    estado = agenda,
                    onDiaChange = agendaVm::mudarDia,
                    onAbrir = { navController.navigate(Detalhe(it)) },
                    onMarcar = { navController.navigate(Marcar) },
                    onTentarDeNovo = agendaVm::tentarDeNovo,
                )
            }
        }

        composable<Detalhe>(deepLinks = listOf(navDeepLink<Detalhe>(basePath = "agendafacil://atendimento"))) {
            val id = it.toRoute<Detalhe>().id
            val todos = agenda.agenda
            if (todos == null) {
                Carregando("Carregando o atendimento")
            } else {
                DetalheScreen(todos.buscar(id), onBack = { navController.popBackStack() })
            }
        }

        composable<Marcar> {
            val dia = agenda.dia
            val marcarVm = viewModel { MarcarViewModel(atendimentos, dia) }
            val marcar by marcarVm.estado.collectAsStateWithLifecycle()
            LaunchedEffect(marcar.salvoEm) {
                marcar.salvoEm?.let { salvo ->
                    agendaVm.mudarDia(salvo)
                    navController.popBackStack()
                }
            }
            MarcarScreen(
                estado = marcar,
                onChange = marcarVm::alterar,
                onSave = marcarVm::salvar,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
