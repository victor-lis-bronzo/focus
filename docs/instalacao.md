# Instalação

## 1. Preparar o computador

- JDK 21.
- Android SDK com `platform-tools`, `platforms;android-37.2` e `build-tools;37.0.0`.
- Um arquivo `local.properties` na raiz do projeto, com o caminho do SDK:

```properties
sdk.dir=/caminho/para/Android/Sdk
```

O Android Studio não é obrigatório. Versões testadas: [development-setup](../wiki/concepts/development-setup.md).

## 2. Criar sua chave de assinatura

O Android só atualiza um app assinado com a mesma chave. Crie a sua fora do repositório:

```bash
mkdir -p ~/.config/focus/signing
```

```bash
keytool -genkeypair -storetype PKCS12 -keystore ~/.config/focus/signing/focus.p12 -alias focus -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Focus"
```

No mesmo lugar, crie `signing.properties`:

```properties
storeFile=focus.p12
storePassword=a senha escolhida
keyAlias=focus
```

Guarde uma cópia da pasta. Sem a chave, atualizar exige desinstalar e perder os dados.

## 3. Compilar e instalar

```bash
./gradlew assembleRelease
```

Com o celular no cabo e a depuração USB ligada:

```bash
adb -d install -r app/build/outputs/apk/release/app-release.apk
```

Também dá para copiar o APK para o celular e abrir por lá.

> [!CAUTION]
> Nunca instale o `fakeapp/` em um celular. Ele usa os mesmos identificadores do Instagram, do YouTube e do Chrome.

## 4. Ligar

1. Abra o Focus. Sem a permissão, ele começa em **Ajustes**.
2. Toque em **Acessibilidade**, depois em **Apps instalados** > **Focus**, e ligue.
3. Volte, toque em **Bateria sem restrição** e escolha não otimizar o Focus.
4. Em aparelhos Samsung, coloque o Focus também em **Apps que nunca entram em suspensão**.

### "App was denied access"

O Android trava a acessibilidade de apps instalados por arquivo. Para liberar:

1. Tente ligar o Focus uma vez e feche o aviso. A opção abaixo só aparece depois disso.
2. Abra Configurações > **Apps** > **Focus**.
3. Toque nos três pontos no alto e em **Permitir configurações restritas**.
4. Volte e ligue a acessibilidade.

## Desligar ou remover

- **Desligar:** Configurações > Acessibilidade > Apps instalados > Focus.
- **Remover:** desinstale como qualquer app. O histórico some junto; antes, salve um backup em Ajustes, se quiser.
