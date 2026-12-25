# Focus

App para Android que bloqueia Reels, Shorts e feeds, limita vídeos longos e atrapalha o uso compulsivo de redes sociais. O direct e os stories do Instagram continuam disponíveis.

![Telas do Focus](raw/assets/2026-12-25-brasa-theme/overview.png)

**Situação:** a primeira versão compila, passa nos testes e funciona no emulador com apps falsos. Ainda não foi validada no Instagram e no YouTube reais ([detalhes](wiki/concepts/first-version.md)).

## Como funciona

Um serviço de acessibilidade reconhece a tela aberta, as regras decidem se ela é liberada, e o Focus cobre o app quando não é. Tudo roda no celular, sem conta e sem internet.

## Compilar

```bash
JAVA_HOME=~/.local/opt/jdk-21 ./gradlew assembleRelease testDebugUnitTest
```

`core/` tem as regras em Kotlin puro, `app/` o app, `firefox/` a extensão do notebook e `fakeapp/` os apps falsos, só para o emulador.

## Por onde começar

| Quero | Onde |
|---|---|
| Visão geral | [wiki/overview.md](wiki/overview.md) |
| Regras de bloqueio | [wiki/concepts/blocking-rules.md](wiki/concepts/blocking-rules.md) |
| Arquitetura | [wiki/concepts/architecture.md](wiki/concepts/architecture.md) |
| Telas e tema | [wiki/ui-specs/focus-screens.md](wiki/ui-specs/focus-screens.md) |
| Preparar a máquina | [wiki/concepts/development-setup.md](wiki/concepts/development-setup.md) |
| Tarefas | [Issues](https://github.com/victor-lis-bronzo/focus/issues) |

A documentação segue o padrão RWS: `raw/` guarda as fontes, `wiki/` o conhecimento e `schema/` as convenções.
