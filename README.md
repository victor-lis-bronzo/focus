![Focus: bloqueia Reels e Shorts, e o direct continua aberto](docs/imagens/capa.png)

# Focus

App para Android que bloqueia Reels e Shorts, limita vídeos longos e os apps que você escolher, e cria uma espera antes de cada entrada. As telas iniciais, o direct, a busca do YouTube e os stories dos amigos continuam disponíveis.

![Android 17](https://img.shields.io/badge/Android-17-100e0e?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-e2402f?style=flat-square)
![Sem permissão de internet](https://img.shields.io/badge/internet-sem_permiss%C3%A3o-4a4040?style=flat-square)

> [!WARNING]
> **Versão de teste.** As regras têm testes automáticos, e o app foi experimentado em um único aparelho real. Instagram e YouTube mudam as telas com frequência: quando o Focus não reconhece uma, ele libera o acesso e avisa.

## Como é

| Espera | Escolha | Bloqueio | Sono |
|:---:|:---:|:---:|:---:|
| <img src="docs/imagens/espera.png" width="200" alt="Olho entediado: sexta vez hoje, com 20 segundos de espera"> | <img src="docs/imagens/depois-da-espera.png" width="200" alt="Depois da espera: Sair ou Entrar mesmo assim"> | <img src="docs/imagens/bloqueado.png" width="200" alt="Reels bloqueado: aqui não tem entrada"> | <img src="docs/imagens/sono.png" width="200" alt="Horário de sono: olho fechado, só depois das 8h"> |
| Cresce a cada tentativa, até 60 s | Sair é o botão grande | Não há como entrar | Das 23h às 8h |

| Hoje | Regras | Pedido | Histórico |
|:---:|:---:|:---:|:---:|
| <img src="docs/imagens/hoje.png" width="200" alt="Tempo de hoje, fichas do YouTube e tentativas"> | <img src="docs/imagens/regras.png" width="200" alt="Lista de regras e um pedido esperando"> | <img src="docs/imagens/pedido.png" width="200" alt="Pedido para afrouxar uma regra, só amanhã"> | <img src="docs/imagens/historico.png" width="200" alt="Histórico de sete dias"> |
| Cada ficha vale 10 min | Apertar vale na hora | Afrouxar leva 24h | Compara com antes do Focus |

Depois de entrar, um contador fica sobre o app, com o tempo desta visita e o total do dia:

<img src="docs/imagens/contador.png" width="405" alt="Contador no alto da tela: 0:06, hoje 18 min">

As imagens são do Focus rodando no emulador, com dados de exemplo. No contador, o fundo é um app falso de teste.

## O que ele faz

| Onde | Continua aberto | Fica fechado |
|---|---|---|
| Instagram | Direct e perfis, sem limite. O feed para nos stories. Stories e Reels enviados por amigos, 10 min por dia | Aba Reels, Explorar e passar para o próximo Reel |
| YouTube | Página inicial e busca, sem limite. Vídeos longos, 90 min por dia no começo | Shorts |
| TikTok e Threads | Nada | O app inteiro |
| Apps que você escolher | De 15 min a 2 h por dia, para cada um | O app inteiro, se você preferir |
| Chrome e Samsung Internet | Todos os outros sites | Os sites dessas quatro redes |

- **Limite que não acaba de uma vez:** no máximo 20 min de vídeo seguidos, depois 60 min de pausa. Um terço do dia fica guardado para depois das 18h.
- **Redução gradual:** o limite do YouTube cai 15 min por semana, até chegar a 30.
- **Tempo à vista:** o contador aparece no Instagram e no YouTube, e não atrapalha os toques.
- **Sono:** Instagram, YouTube, TikTok e Threads fecham das 23h às 8h e na primeira hora depois de acordar. Em cada app escolhido, isso é opcional. Ligações, alarmes e os outros apps continuam funcionando.
- **Sem atalho no impulso:** afrouxar uma regra leva 24h e pede uma segunda confirmação. Mudar a data do celular não adianta.

## Como funciona

```mermaid
flowchart LR
    A["Instagram, YouTube<br>e navegadores"] -->|tela mudou| B[Detector]
    B -->|qual tela| C[Regras]
    D[("Banco local")] <--> C
    C -->|libera, espera ou bloqueia| E[Tela do Focus]
```

O Focus usa o serviço de acessibilidade do Android para reconhecer a tela aberta pelos nomes internos dos elementos. Isso exige uma permissão ampla. Veja em [Privacidade](docs/privacidade.md) o que ele lê, o que guarda e como conferir.

## Usar

O app ainda não é distribuído pronto: é preciso compilar. Requer **Android 17**.

```bash
git clone https://github.com/victor-lis-bronzo/focus.git
```

O passo a passo está em [Instalação](docs/instalacao.md). Para o notebook, há uma [extensão básica para Firefox](firefox/README.md).

## Projeto

| Pasta | Conteúdo |
|---|---|
| [`core/`](core) | Regras, detector e relógio, em Kotlin puro |
| [`app/`](app) | App Android: serviço, telas, banco e backup |
| [`firefox/`](firefox) | Extensão para o notebook |
| [`fakeapp/`](fakeapp) | Apps falsos para testar **só no emulador** |
| [`docs/`](docs) | Guias de uso e imagens |
| [`wiki/`](wiki/index.md) | Decisões, arquitetura e tarefas, em inglês |

Para rodar os testes, com o ambiente de [Instalação](docs/instalacao.md) pronto:

```bash
./gradlew :core:test :app:testDebugUnitTest
```

Se o Instagram ou o YouTube mudar e o bloqueio parar, o lugar a corrigir é um só: [`ElementNames.kt`](core/src/main/kotlin/dev/focus/core/ElementNames.kt).

## Limites conhecidos

- Recomendações abaixo de um vídeo longo e a reprodução automática não são bloqueadas.
- O Explorar é bloqueado inteiro, inclusive a busca de perfis.
- Tela dividida, DeX e a economia de bateria da Samsung ainda não foram testadas.
- O bloqueio de sites no Chrome ainda não foi confirmado em um aparelho real.
- No computador, a extensão só bloqueia: não tem limite de tempo, e precisa ser assinada na sua conta da Mozilla para ficar instalada.
- A Proteção Avançada do Android impede este tipo de serviço.

## Licença

O código usa a [licença MIT](LICENSE). A fonte [Archivo](app/src/main/res/raw/archivo_license.txt) usa a SIL Open Font License 1.1. O Focus não tem ligação com Instagram, YouTube, TikTok ou Threads.
