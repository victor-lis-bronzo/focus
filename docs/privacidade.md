# Privacidade

A permissão de acessibilidade é ampla: ela permite que um app leia a tela. Por isso, vale saber o que o Focus faz com ela e como conferir.

| | |
|---|---|
| **Lê** | Nomes internos dos elementos, tipo e seleção, no Instagram e no YouTube; o endereço aberto nos navegadores compatíveis |
| **Guarda** | Tentativas, tempo de uso, regras, pedidos e a versão do app quando uma tela não é reconhecida |
| **Não guarda** | Mensagens, títulos, nomes de pessoas, imagens ou endereços |
| **Envia** | Nada. O app não tem permissão de internet |

O contador de visita mostra só o tempo e não lê nada a mais. O endereço do navegador é comparado com os sites bloqueados e descartado.

Dos apps que você escolher limitar, o Focus só percebe que estão abertos: não lê o conteúdo. Ele guarda o nome, o limite e o tempo de uso. A lista de apps instalados aparece na tela de escolha e não é guardada.

## Onde ficam os dados

- No armazenamento do app, no celular. O backup automático do Android está desligado.
- O backup manual é um arquivo **sem criptografia**, salvo onde você escolher. Ele contém seu histórico de uso.
- O modo de captura vem desligado. Ligado, ele salva a estrutura de uma tela, sem textos, para corrigir o reconhecimento. Os arquivos ficam na pasta do app até ele ser desinstalado.

## Como conferir

| Afirmação | Onde |
|---|---|
| Sem internet | [`AndroidManifest.xml`](../app/src/main/AndroidManifest.xml) e [`ManifestTest.kt`](../app/src/test/kotlin/dev/focus/app/ManifestTest.kt), que falha se a permissão aparecer |
| Sem textos da tela | [`NodeReader.kt`](../app/src/main/kotlin/dev/focus/app/service/NodeReader.kt) e [`CaptureModeTest.kt`](../app/src/test/kotlin/dev/focus/app/CaptureModeTest.kt) |
| Uso do endereço | `blockedSite`, em [`WindowReader.kt`](../app/src/main/kotlin/dev/focus/app/service/WindowReader.kt) |
| O que é guardado | [`FocusDatabase.kt`](../app/src/main/kotlin/dev/focus/app/data/FocusDatabase.kt) |

No APK compilado:

```bash
aapt2 dump permissions app/build/outputs/apk/release/app-release.apk
```
