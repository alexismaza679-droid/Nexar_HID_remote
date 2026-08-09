# NEXAR HID Bridge

Native Android controller bridge in Kotlin and Jetpack Compose. Detects real Bluetooth/USB gamepads, reads input, maps it to a Switch-style internal test state, and clearly reports Android HID limitations.

## Run & Operate

- Open `android-app` in Android Studio to sync, install, and run the native Android application.
- Use a physical Android device for real Bluetooth and USB OTG controller testing.
- The current Replit container does not include the Android SDK, so Android Studio is the supported local build environment.

- `pnpm --filter @workspace/api-server run dev` — run the API server (port 5000)
- `pnpm run typecheck` — full typecheck across all packages
- `pnpm run build` — typecheck + build all packages
- `pnpm --filter @workspace/api-spec run codegen` — regenerate API hooks and Zod schemas from the OpenAPI spec
- `pnpm --filter @workspace/db run push` — push DB schema changes (dev only)
- Required env: `DATABASE_URL` — Postgres connection string

## Stack

- pnpm workspaces, Node.js 24, TypeScript 5.9
- API: Express 5
- DB: PostgreSQL + Drizzle ORM
- Validation: Zod (`zod/v4`), `drizzle-zod`
- API codegen: Orval (from OpenAPI spec)
- Build: esbuild (CJS bundle)

## Where things live

- `android-app/app/src/main/java/com/nexar/hidbridge/input` — Android InputDevice, KeyEvent, MotionEvent, and USB detection.
- `android-app/app/src/main/java/com/nexar/hidbridge/mapping` — profiles, persistence, and mapping engine.
- `android-app/app/src/main/java/com/nexar/hidbridge/switching` — internal Switch-style output state.
- `android-app/app/src/main/java/com/nexar/hidbridge/hid` — HID preparation layer that never claims an unavailable connection.
- `android-app/app/src/main/java/com/nexar/hidbridge/ui` — Compose screens and MVVM state.
- `android-app/README.md` — Android Studio setup and version-one scope.

## Architecture decisions

- The app deliberately stops at an internal Switch Controller Engine; it does not claim a Nintendo Switch connection.
- Physical controller input comes from Android's InputDevice APIs, not simulated UI state.
- Profiles are stored locally with DataStore Preferences and are independent of the Replit backend.
- Bluetooth HID is represented as an explicit capability/preparation layer so unsupported Android devices report the limitation.

## Product

NEXAR HID Bridge detects compatible Bluetooth and USB OTG gamepads, shows real buttons/axes/triggers, applies editable Xbox-to-Switch mappings, saves custom profiles, calibrates sticks, and provides a device diagnostic console.

## User preferences

The user explicitly requested a native Kotlin Android application, not a web app, PWA, visual mockup, fake buttons, or a simulated Nintendo Switch connection.

## Gotchas

- Use Android Studio with an Android SDK installed to compile and install `android-app`.
- Test controller input on physical hardware; emulators cannot validate Bluetooth/USB behavior.
- Keep unsupported HID capabilities visible instead of silently falling back to a fake connection.

## Pointers

- See the `pnpm-workspace` skill for workspace structure, TypeScript setup, and package details
