# Arquitetura

Três camadas, com as dependências apontando para o domínio:

```mermaid
flowchart TB
    Telas["presentation/ui<br/>AgendaScreen, MarcarScreen, DetalheScreen"]
    VMs["presentation<br/>AgendaViewModel, MarcarViewModel"]
    Dominio["domain (módulo shared)<br/>Atendimento, Agenda, Feriado<br/>AtendimentosRepository, FeriadosRepository"]
    Dados["data<br/>AtendimentosNoAparelho (DataStore)<br/>FeriadosRemoto (Ktor) + FeriadosComCache"]
    Telas -- "eventos" --> VMs
    VMs -- "StateFlow do estado" --> Telas
    VMs --> Dominio
    Dados -. "implementa as interfaces" .-> Dominio
    Dados --> API[("BrasilAPI /feriados/v1/{ano}")]
```

- **domain** (`shared/`): entidades, regras (validação, conflito de horário), interfaces dos repositórios
  e as falhas com nome (`SemConexao`, `RespostaInvalida`, `Armazenamento`). É um módulo sem nenhuma
  dependência, então não tem como importar Compose, Ktor ou DataStore.
- **data** (`composeApp/.../data`): DTOs separados das entidades, o DataStore e o cliente Ktor.
- **presentation** (`composeApp/.../presentation`): os ViewModels e as telas.
- **AppContainer**: cria os repositórios uma vez e entrega aos ViewModels (injeção manual).

## O caminho de um dado até a tela

1. O `AgendaViewModel` muda o estado para `Carregando`.
2. Lê os atendimentos guardados no aparelho e busca os feriados do ano na BrasilAPI.
3. O `FeriadosRemoto` converte o JSON (`FeriadoDto`) em `Feriado` e o `FeriadosComCache` guarda uma cópia.
4. O ViewModel publica `Sucesso` (ou `Vazio`) no `StateFlow`.
5. A tela lê com `collectAsStateWithLifecycle()` e desenha com um `when` sem `else`.

Se der erro:

| Situação | Tela |
|---|---|
| Sem internet, mas já abriu antes | Agenda normal, com o aviso de que os feriados podem estar desatualizados |
| Sem internet e nada guardado | "Sem conexão com a internet..." e **Tentar de novo** |
| Status de erro ou JSON fora do formato | "O serviço de feriados respondeu algo inesperado..." e **Tentar de novo** |

## Por que estas escolhas

- **ViewModel com StateFlow, em vez de `remember`:** na Sprint 1, o estado ficava no `App.kt`, e fechar
  o app apagava os atendimentos novos. Agora a tela só desenha o estado e chama funções do ViewModel.
  Assim dá para testar a lógica sem abrir a tela, e o estado sobrevive à navegação.
- **Estados numa interface selada:** `Carregando`, `Vazio`, `Sucesso` e `Erro`. Se aparecer um quinto
  estado, o `when` da tela deixa de compilar até ele ser tratado.
- **Injeção manual, em vez de Koin:** são só dois repositórios. Um container pequeno resolve, sem outra biblioteca.
- **DataStore, em vez de Room ou SQLDelight:** a lista de uma clínica pequena é curta e sempre lida
  inteira, sem consultas. A pasta vem de cada plataforma: `filesDir` no Android e `~/.agendafacil` no desktop.
