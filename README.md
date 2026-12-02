# zlib-android

Personal Android app (Kotlin + Jetpack Compose) that talks directly to the
Z-Library EAPI, inspired by [heartleo/zlib](https://github.com/heartleo/zlib).

## Phase 1 (this PR)

- EAPI client (OkHttp): login, search, domain probing
- Auth envelope handling (`success`/`error`), session-expiry and bot-wall detection
- Credentials stored encrypted via `EncryptedSharedPreferences` (Android Keystore)
- Compose UI: login screen + "domain doctor" screen (probe mirrors, pick a working one)

## Requirements

- JDK 17
- Android Studio Ladybug+ (or any IDE with the Android SDK), `compileSdk 35`, `minSdk 26`

## Build

```bash
./gradlew assembleDebug
```

The Gradle wrapper jar is not committed; generate it once with a local Gradle 8.10+:

```bash
gradle wrapper --gradle-version 8.10.2
```

## Protocol notes (from heartleo/zlib `internal/zlib/eapi.go`)

- Login: `POST /eapi/user/login` (form `email`, `password`) returns `remix_userid` / `remix_userkey`
- Search: `POST /eapi/book/search` (form `message`, `page`, `limit`, optional `e`, `yearFrom`, `yearTo`, `languages[]`, `extensions[]`, `order`)
- Download: `GET /eapi/book/{id}/{hash}/file`
- Every request sends `Accept: application/json`, `source: android`, `User-Agent`,
  `remix-userid` / `remix-userkey` headers and matching cookies
- Session rejection: HTTP 400 with `{"success":0,"error":"Invalid credentials" | "Please login"}`
- Responses are bounded to 32 MiB

## Roadmap

1. EAPI client + login + doctor (this PR)
2. Search UI: filters, order, pagination, book detail
3. Downloads with WorkManager, progress, resume
4. Local library with Room (history, favorites, feeds)
5. Polish: quota, themes, proxy settings

Personal use only. Requires your own Z-Library account.
