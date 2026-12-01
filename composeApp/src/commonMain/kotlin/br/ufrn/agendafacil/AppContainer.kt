package br.ufrn.agendafacil

import br.ufrn.agendafacil.data.AtendimentosNoAparelho
import br.ufrn.agendafacil.data.CacheDeFeriados
import br.ufrn.agendafacil.data.FeriadosComCache
import br.ufrn.agendafacil.data.FeriadosRemoto
import br.ufrn.agendafacil.data.atendimentosDeExemplo
import br.ufrn.agendafacil.data.criarClienteHttp
import br.ufrn.agendafacil.data.criarDataStore
import br.ufrn.agendafacil.data.enderecoDaApi
import br.ufrn.agendafacil.domain.AtendimentosRepository
import br.ufrn.agendafacil.domain.FeriadosRepository

/**
 * Raiz de composição (injeção manual): o único lugar que conhece as três camadas e as liga.
 * A pasta dos dados vem de cada plataforma (filesDir no Android, ~/.agendafacil no desktop).
 */
class AppContainer(diretorioDeDados: String, endereco: String = enderecoDaApi) {
    private val dataStore = criarDataStore(diretorioDeDados)
    private val cliente = criarClienteHttp()

    val atendimentos: AtendimentosRepository = AtendimentosNoAparelho(dataStore, atendimentosDeExemplo)

    val feriados: FeriadosRepository = FeriadosComCache(FeriadosRemoto(cliente, endereco), CacheDeFeriados(dataStore))
}
