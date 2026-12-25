# Cheguei

Avisos que disparam quando você chega num endereço. Cada aviso tem título, mensagem, endereço e raio. Quando o GPS detecta a chegada, o celular mostra uma notificação, mesmo com o app fechado.

Feito em React Native (sem Expo), com um módulo nativo próprio em Kotlin.

> **Só Android por enquanto.** O iOS não foi implementado nem compilado; o código só prevê uma mensagem de plataforma não suportada.

## Como funciona

- O geofencing é do próprio Android (`GeofencingClient`). O app não rastreia o GPS por conta própria.
- A notificação é local, criada no aparelho. Não há servidor nem serviço de push.
- A busca de endereço usa o `Geocoder` do Android, sem chave de API.
- Os avisos ficam só no aparelho.
- As geofences são registradas de novo ao reiniciar o celular e ao atualizar o app.

## Rodando

Requisitos: Node 22.11+, JDK 17, Android SDK e um aparelho ou emulador com Google Play Services.

```sh
npm install
npm start          # Metro, em um terminal
npm run android    # em outro
```

APK release para instalar no celular (assinado com a chave de debug, serve para uso próprio e não para a Play Store):

```sh
cd android && ./gradlew assembleRelease
# android/app/build/outputs/apk/release/app-release.apk
```

## Permissões

O app pede, em etapas:

1. Localização precisa.
2. Localização **o tempo todo**, para avisar com o app fechado.
3. Notificações (Android 13+).

## Limitações

- O aviso dispara **na próxima chegada**. Se você já estiver no local ao criar o aviso, ele só dispara depois que você sair e voltar.
- O Android pode atrasar a detecção em alguns minutos para poupar bateria. Raios a partir de 100 a 150 m são mais confiáveis.
- Máximo de 100 avisos ativos (limite do Android).
- Desligar a localização do aparelho ou forçar a parada do app remove as geofences. Depois disso, abra o Cheguei; para garantir, desligue e ligue a chave de cada aviso.
- Alguns fabricantes restringem apps em segundo plano. Se os avisos falharem, libere o app da otimização de bateria.

## Testando no emulador

O emulador só lê o GPS simulado se algum app estiver pedindo localização. Deixe o Google Maps aberto, posicione longe do endereço e depois mova até ele (a longitude vem primeiro):

```sh
adb emu geo fix -46.6339 -23.5503
adb emu geo fix -46.6559 -23.5614
```

## Verificações

```sh
npx tsc --noEmit
npm run lint
npm test
```

## Estrutura

| Caminho | Conteúdo |
| --- | --- |
| `App.tsx`, `src/` | Telas e permissões |
| `specs/NativeCheguei.ts` | Contrato do módulo nativo |
| `android/app/src/main/java/com/thallyssonklein/cheguei/geo/` | Geofencing, armazenamento e notificações |
