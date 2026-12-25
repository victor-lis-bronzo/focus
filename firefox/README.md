# Focus para Firefox

Bloqueio básico no notebook: Reels e Explorar do Instagram, Shorts do YouTube, TikTok e Threads. O feed do Instagram e o início do YouTube ficam abertos. Das 23h às 8h, tudo isso fecha por inteiro. Não há limites de tempo nem gráficos.

## Instalar para testar

1. Abra `about:debugging#/runtime/this-firefox`.
2. Clique em **Carregar extensão temporária** e escolha `firefox/manifest.json`.
3. Em `about:addons`, abra **Focus**. Em **Permissões**, autorize os sites. Em **Detalhes**, permita em janelas privativas.

Uma extensão temporária some quando o Firefox fecha. Para ficar instalada, ela precisa ser assinada pela Mozilla, o que exige uma conta sua em addons.mozilla.org.

## Remover

Em `about:addons`, abra o menu da extensão e escolha **Remover**.

## Testar as regras

```bash
node --test firefox/
```
