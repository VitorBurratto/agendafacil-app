package br.ufrn.agendafacil.data

import br.ufrn.agendafacil.domain.Calendario
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import br.ufrn.agendafacil.domain.FeriadosRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Endereço da BrasilAPI. Cada plataforma declara o seu (no desktop, dá para trocar com AGENDA_API). */
expect val enderecoDaApi: String

const val ENDERECO_BRASIL_API = "https://brasilapi.com.br/api"

/**
 * O cliente HTTP. Sem motor explícito, cada plataforma usa o que estiver no classpath
 * (OkHttp no Android, CIO no desktop). expectSuccess faz 4xx e 5xx virarem exceção.
 */
fun criarClienteHttp(): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true }) // campos novos na API não quebram o app
    }
}

/** Busca os feriados nacionais na BrasilAPI: GET /feriados/v1/{ano}. */
class FeriadosRemoto(private val cliente: HttpClient, private val endereco: String) : FeriadosRepository {

    override suspend fun doAno(ano: Int): Calendario = traduzindoFalhas {
        val dtos = cliente.get("$endereco/feriados/v1/$ano").body<List<FeriadoDto>>()
        Calendario(dtos.map { it.paraDominio() })
    }

    // As exceções do Ktor viram falhas do domínio: o ViewModel não precisa conhecer o Ktor.
    private suspend fun <T> traduzindoFalhas(chamada: suspend () -> T): T = try {
        chamada()
    } catch (e: IOException) {
        throw FalhaNoRepositorio.SemConexao(e) // servidor fora, sem rede, conexão recusada
    } catch (e: ResponseException) {
        throw FalhaNoRepositorio.RespostaInvalida("status ${e.response.status.value}", e)
    } catch (e: ContentConvertException) {
        throw FalhaNoRepositorio.RespostaInvalida("JSON fora do formato", e)
    } catch (e: SerializationException) {
        throw FalhaNoRepositorio.RespostaInvalida("JSON fora do formato", e)
    }
}

/**
 * Pede ao remoto e guarda o resultado. Sem conexão, devolve a última cópia guardada,
 * marcada como desatualizada. Sem nada guardado, a falha continua.
 */
class FeriadosComCache(private val remoto: FeriadosRepository, private val cache: CacheDeFeriados) :
    FeriadosRepository {

    override suspend fun doAno(ano: Int): Calendario = try {
        remoto.doAno(ano).also { cache.salvar(ano, it.feriados) }
    } catch (e: FalhaNoRepositorio.SemConexao) {
        val guardados = cache.ler(ano) ?: throw e
        Calendario(guardados, desatualizado = true)
    }
}
