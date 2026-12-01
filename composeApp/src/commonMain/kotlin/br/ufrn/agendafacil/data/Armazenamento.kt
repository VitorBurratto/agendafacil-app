package br.ufrn.agendafacil.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.ufrn.agendafacil.domain.Atendimento
import br.ufrn.agendafacil.domain.AtendimentosRepository
import br.ufrn.agendafacil.domain.FalhaNoRepositorio
import br.ufrn.agendafacil.domain.Feriado
import kotlinx.coroutines.flow.first
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

/** Um DataStore por arquivo e por processo: o AppContainer cria uma vez só. */
fun criarDataStore(diretorio: String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { "$diretorio/agendafacil.preferences_pb".toPath() })

private val json = Json { ignoreUnknownKeys = true }

/**
 * Os atendimentos guardados no aparelho, em JSON, com o DataStore. Sobrevivem ao fechamento do app.
 * Enquanto nada foi guardado, devolve a [semente] (os atendimentos de exemplo).
 */
class AtendimentosNoAparelho(
    private val dataStore: DataStore<Preferences>,
    private val semente: List<Atendimento> = emptyList(),
) : AtendimentosRepository {
    private val chave = stringPreferencesKey("atendimentos")

    override suspend fun listar(): List<Atendimento> = traduzindoFalhas {
        val guardado = dataStore.data.first()[chave]
        guardado?.let { texto -> json.decodeFromString<List<AtendimentoDto>>(texto).map { it.paraDominio() } }
            ?: semente
    }

    override suspend fun salvar(atendimentos: List<Atendimento>) {
        traduzindoFalhas {
            val texto = json.encodeToString(atendimentos.map { it.paraDto() })
            dataStore.edit { it[chave] = texto }
        }
    }
}

/** A última lista de feriados recebida de cada ano, para o app abrir sem rede. */
class CacheDeFeriados(private val dataStore: DataStore<Preferences>) {
    private fun chave(ano: Int) = stringPreferencesKey("feriados_$ano")

    suspend fun salvar(ano: Int, feriados: List<Feriado>) {
        traduzindoFalhas {
            val texto = json.encodeToString(feriados.map { it.paraDto() })
            dataStore.edit { it[chave(ano)] = texto }
        }
    }

    suspend fun ler(ano: Int): List<Feriado>? = traduzindoFalhas {
        dataStore.data.first()[chave(ano)]?.let { texto ->
            json.decodeFromString<List<FeriadoDto>>(texto).map { it.paraDominio() }
        }
    }
}

private suspend fun <T> traduzindoFalhas(acao: suspend () -> T): T = try {
    acao()
} catch (e: IOException) {
    throw FalhaNoRepositorio.Armazenamento(e)
} catch (e: SerializationException) {
    throw FalhaNoRepositorio.Armazenamento(e)
}
