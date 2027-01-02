# Arrived

Reminders that fire when you arrive at an address. Each reminder has a title, a message and an address. When GPS detects that you've reached the place, your phone shows a notification, even with the app closed.

Built with React Native (no Expo), with a custom native module in Kotlin.

> **Android only for now.** iOS has not been implemented or compiled; the code only provides an unsupported-platform message.

## Screens

Screenshots from the emulator (Android 14), with made-up data.

| First launch | Address search | Selected place | Reminder list |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-home.png" width="200" alt="Home screen asking for location permission"> | <img src="docs/screenshots/02-search.png" width="200" alt="New reminder form with an address search result"> | <img src="docs/screenshots/03-selected-place.png" width="200" alt="Form with the selected place and its coordinates"> | <img src="docs/screenshots/04-list.png" width="200" alt="List with one active and one paused reminder"> |

As you get close to the place:

<img src="docs/screenshots/05-notification-nearby.png" width="420" alt="You're close notification, checking arrival">

When you arrive:

<img src="docs/screenshots/06-notification-arrival.png" width="420" alt="Arrival notification with the reminder's title and message">

## How it works

- Detection has two stages:
  1. Android's own geofencing (`GeofencingClient`) wakes the app about 200 m from the place. Until then the app tracks nothing.
  2. A foreground service follows the GPS with high accuracy and alerts you when you're within 30 m of the spot. Meanwhile, a quiet "You're close" notification is shown.
- The notification is local, created on the device. There's no server or push service.
- Address search uses Android's `Geocoder`, with no API key.
- Reminders stay on the device only.
- Geofences are registered again when the phone restarts and when the app is updated.

## Running

Requirements: Node 22.11+, JDK 17, Android SDK and a device or emulator with Google Play Services.

```sh
npm install
npm start          # Metro, in one terminal
npm run android    # in another
```

Release APK to install on your phone (signed with the debug key: fine for personal use, not for the Play Store):

```sh
cd android && ./gradlew assembleRelease
# android/app/build/outputs/apk/release/app-release.apk
```

## Permissions

The app asks, in steps:

1. Precise location.
2. Location **all the time**, to alert you with the app closed.
3. Notifications (Android 13+).

## Limitations

- "At the place" means within about 30 m: GPS can't guarantee better than that. Inside buildings, where the error is larger, the reminder may not fire.
- The point for a typed address comes from `Geocoder` and may not land on the door. "Use my current location", while you're there, is more accurate.
- You have to come from outside the 200 m radius. If you're already inside it when you create the reminder, or stay inside for more than 15 minutes without reaching the spot, the reminder only fires after you leave and come back.
- Android may take a few minutes to notice you're approaching. If you only pass by, you may not be alerted.
- After a phone restart, reminders only come back after the first screen unlock.
- At most 100 active reminders (Android's limit).
- Turning off device location or force-stopping the app removes the geofences. Afterwards, open Arrived; to be sure, switch each reminder off and on again.
- Some manufacturers restrict background apps. If reminders fail, exempt the app from battery optimization.

## Testing on the emulator

The emulator only reads the simulated GPS while some app is requesting location. Keep Google Maps open, set a position far from the address and then move to it (longitude comes first):

```sh
adb emu geo fix -46.6339 -23.5503
adb emu geo fix -46.6559 -23.5614
```

## Checks

```sh
npx tsc --noEmit
npm run lint
npm test
```

## Layout

| Path | Contents |
| --- | --- |
| `App.tsx`, `src/` | Screens and permissions |
| `specs/NativeArrived.ts` | Native module contract |
| `android/app/src/main/java/com/thallyssonklein/arrived/geo/` | Geofencing, arrival tracking, storage and notifications |

## License

[MIT](LICENSE)
