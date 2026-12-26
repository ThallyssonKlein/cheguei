# Cheguei

Avisos que disparam quando você chega num endereço. Cada aviso tem título, mensagem e endereço. Quando o GPS detecta a chegada ao local, o celular mostra uma notificação, mesmo com o app fechado.

Feito em React Native (sem Expo), com um módulo nativo próprio em Kotlin.

> **Só Android por enquanto.** O iOS não foi implementado nem compilado; o código só prevê uma mensagem de plataforma não suportada.

## Como funciona

- A detecção tem duas etapas:
  1. O geofencing do próprio Android (`GeofencingClient`) acorda o app a cerca de 200 m do local. Até aí o app não rastreia nada.
  2. Um serviço em primeiro plano acompanha o GPS com alta precisão e avisa quando você está a até 30 m do ponto. Enquanto isso, aparece uma notificação discreta "Você está perto".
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

- "No local" significa até cerca de 30 m: o GPS não garante mais que isso. Dentro de prédios, onde o erro é maior, o aviso pode não disparar.
- O ponto de um endereço digitado vem do `Geocoder` e pode não cair na porta. "Usar minha localização atual", estando no local, é mais preciso.
- Você precisa vir de fora dos 200 m. Se já estiver nessa área ao criar o aviso, ou ficar nela por mais de 15 minutos sem chegar ao ponto, o aviso só dispara depois de sair e voltar.
- O Android pode demorar alguns minutos para perceber a aproximação. Quem só passa pelo local pode não ser avisado.
- Depois de reiniciar o celular, os avisos só voltam após o primeiro desbloqueio de tela.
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
| `android/app/src/main/java/com/thallyssonklein/cheguei/geo/` | Geofencing, rastreio da chegada, armazenamento e notificações |
