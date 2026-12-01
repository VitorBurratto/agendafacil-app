# AgendaFácil

App de agenda para clínica pequena: mostra os atendimentos do dia, marca novos atendimentos,
avisa quando o horário já está ocupado e mostra os feriados nacionais.

Feito em Kotlin Multiplatform com Compose, para Android e desktop.

| Nome | Matrícula |
|---|---|
| Vítor Augusto Burratto Dias | 20240062444 |

- **Vídeo Sprint 2 (entrega final):** https://youtu.be/87buAKy-9Yk
- **APK de debug:** [Releases](https://github.com/VitorBurratto/agendafacil-app/releases/latest)
- [Proposta](docs/proposta.md) · [Arquitetura](docs/arquitetura.md) · [Uso de IA](docs/uso-de-ia.md)

## Pré-requisitos

- JDK 21 (o Gradle baixa o resto na primeira vez).
- Para o Android: Android SDK com a plataforma 37 (o Android Studio instala), e um celular ou emulador.
- Internet na primeira abertura, para buscar os feriados. Depois o app abre sem rede.

## Como rodar

```sh
./gradlew :composeApp:run            # abre no computador
./gradlew :composeApp:installDebug   # instala no celular ou emulador
```

Ou baixe o `composeApp-debug.apk` da [última release](https://github.com/VitorBurratto/agendafacil-app/releases/latest)
e instale no celular (é preciso permitir a instalação de fontes desconhecidas).

No Windows, troque `./gradlew` por `.\gradlew.bat`.

## Backend

Os atendimentos ficam só no aparelho (DataStore). Os feriados vêm da
[BrasilAPI](https://brasilapi.com.br/docs#tag/Feriados-Nacionais), sem chave. O porquê está na
[proposta, seção 5.1](docs/proposta.md#51-atualização-na-sprint-2-local-com-uma-api-pública).

O endereço fica em `composeApp/src/<plataforma>Main/.../data/Endereco.*.kt`. No desktop, dá para trocar
sem mexer no código, com variáveis de ambiente (exemplo no PowerShell):

```powershell
$env:AGENDA_API = "http://localhost:9"     # backend fora do ar: mostra "Sem conexão"
$env:AGENDA_API = "https://brasilapi.com.br/api/inexistente"   # resposta inválida (404)
$env:AGENDA_DADOS = "$env:TEMP\agenda-teste"   # pasta de dados vazia, como na primeira abertura
.\gradlew.bat :composeApp:run
Remove-Item Env:AGENDA_API, Env:AGENDA_DADOS   # volta ao normal
```

Os dados do desktop ficam em `~/.agendafacil`. Apague a pasta para voltar aos atendimentos de exemplo.

## Testes

```sh
./gradlew :composeApp:jvmTest   # ViewModels e telas (alvo desktop)
./gradlew allTests              # todos, inclusive as regras do domínio
./gradlew ktlintCheck detekt    # estilo e análise estática
```

O CI (GitHub Actions) roda tudo isso e gera o APK a cada push e pull request.

## Telas

- **Agenda:** atendimentos do dia, com botões para o dia anterior e o próximo. Mostra o feriado
  do dia, o indicador de carregamento, a mensagem de dia vazio e os erros com **Tentar de novo**.
- **Atendimento:** os dados de um atendimento.
- **Marcar:** formulário que só libera o botão quando tudo está certo. O atendimento fica guardado
  no aparelho e sobrevive ao fechamento do app.

Com a janela larga (tablet, celular deitado ou computador), a agenda e o atendimento aparecem lado a lado.

Para ver um feriado, vá do dia 18/11/2026 (o dia inicial) até 20/11 (Dia da Consciência Negra).

## Link direto

`agendafacil://atendimento/2` abre o atendimento 2. Para testar no emulador:

```sh
adb shell am start -a android.intent.action.VIEW -d "agendafacil://atendimento/2"
```

## Acessibilidade

- Os títulos das telas são lidos como título pelo leitor de tela.
- Os botões ◀ ▶ ← têm nome: "Dia anterior", "Próximo dia" e "Voltar".
- Cada atendimento da lista é lido numa frase só.
- O indicador de carregamento tem descrição. Os erros e os avisos são lidos em voz alta.
- As cores vêm do tema, nos modos claro e escuro.

## Checklist da Sprint 2

- [x] Estado com ViewModel multiplataforma e StateFlow
- [x] Camadas data/domain/presentation; domínio sem import de Compose
- [x] Estados carregando/erro/vazio/sucesso modelados por interface selada
- [x] Dados reais do backend escolhido, via Ktor Client, com DTO separado
- [x] Falha de conexão e resposta inválida com estado de tela próprio
- [x] Dados do usuário sobrevivem ao fechamento do app
- [x] ≥5 testes de interface e ≥5 testes de ViewModel com Turbine, verdes no CI
- [x] docs/arquitetura.md, README e APK de debug numa release
- [x] Vídeo 5 min
