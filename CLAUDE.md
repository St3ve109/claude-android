# Claude Android — Developer Guide

This is a native Android app built with **Jetpack Compose** that acts as a mobile client for the Anthropic API. Read this before touching the codebase.

---

## Architecture overview

```
app/src/main/java/com/claude/android/
├── ClaudeApplication.kt          — Application subclass (singleton init)
├── MainActivity.kt               — Single activity; hosts ClaudeApp composable
├── data/
│   ├── api/AnthropicClient.kt    — OkHttp SSE streaming to Anthropic API
│   ├── local/DataStoreManager.kt — Preferences DataStore singleton
│   ├── model/Models.kt           — All data classes + SampleData
│   └── repository/
│       ├── ChatRepository.kt     — In-memory chat sessions (StateFlow)
│       └── ProjectRepository.kt  — In-memory projects CRUD (StateFlow)
├── ui/
│   ├── components/               — Shared Composables (TopBar, BottomNavBar, Drawer, Composer…)
│   ├── navigation/NavGraph.kt    — All routes + NavHost
│   ├── screens/                  — One file per full screen
│   ├── theme/                    — ClaudeTheme, ClaudeColors, typography, custom fonts
│   └── viewmodel/                — ChatViewModel, LoginViewModel, DesignViewModel
└── util/UpdateChecker.kt         — GitHub releases update check
```

**No Hilt / no Dagger.** Dependency injection is done manually:
- `DataStoreManager.get(context)` — singleton
- `ChatRepository` / `ProjectRepository` — Kotlin `object` singletons
- `AnthropicClient` — Kotlin `object` singleton
- ViewModels use `AndroidViewModel(application)` so they can call `DataStoreManager.get(application)`

---

## Authentication flow

1. `ClaudeApp` reads `apiKeyFlow` from DataStore on startup.
   - If blank → `startDestination = Screen.Login`
   - If set → `startDestination = Screen.Home`
2. **LoginScreen** offers two paths:
   - **Continue with Google** — uses `AccountPicker.newChooseAccountIntent()` (no OAuth client ID required, no `google-services.json` needed). Returns the device Google account email via `AccountManager.KEY_ACCOUNT_NAME`. The name is derived from the email prefix.
   - **Continue with API Key** — skips account selection entirely.
3. Both paths navigate to **ApiKeySetupScreen** (URL-encoded `email` + `name` params).
4. `ApiKeySetupScreen` validates the key via `LoginViewModel.submit()`, which calls `AnthropicClient.stream()` with a single ping message. On success it saves the key and navigates to Home, clearing the back stack.

> **Do NOT replace `AccountPicker` with `GoogleSignIn` / `GoogleSignInOptions`.** That requires a `google-services.json`, a registered OAuth client in Google Cloud Console, and a matching SHA-1 fingerprint. The current approach requires none of those.

---

## Navigation

All routes are defined in `NavGraph.kt` as `sealed class Screen`.

| Screen | Route | Notes |
|---|---|---|
| Login | `login` | Start when no API key |
| ApiKeySetup | `api_key_setup?email={email}&name={name}` | URL-encoded params |
| Home | `home` | Bottom nav tab |
| Chat | `chat?chatId={chatId}` | `chatId` nullable — null = new chat |
| Library | `library` | Bottom nav tab |
| Settings | `settings` | Bottom nav tab |
| Projects | `projects` | |
| Voice | `voice` | |
| Design | `design` | |
| Code | `code` | |

Bottom nav is shown only when `currentRoute` matches `bottomNavScreens` (Home, Chat, Library, Settings). TopBar is shown only on Home, Library, Settings. Chat/Projects/Voice/Design/Code screens draw their own header with a back button.

The `ClaudeNavHost` is called from `MainActivity.kt` inside `ClaudeAppContent`. All overlay UI (drawer, profile popup, Hey Claude overlay, update dialog) is layered in a `Box` above the NavHost in `ClaudeAppContent`.

---

## Theme system

- **ClaudeTheme** in `Theme.kt` wraps Material3 `MaterialTheme` and provides `LocalClaudeColors` (a custom `CompositionLocal`).
- `ClaudeColors` has semantic tokens: `bg`, `bg2`, `surface`, `ink`, `ink2`, `muted`, `muted2`, `accent`, `accentSoft`, `accentInk`. Use these instead of hardcoded colors.
- Theme mode is stored in DataStore as `THEME_MODE` string: `"system"` | `"light"` | `"dark"`.
- In `ClaudeApp`, `isSystemInDarkTheme()` from Material3 provides the OS value, and the stored mode overrides it when set to `"light"` or `"dark"`.
- `SettingsScreen` lets the user change the mode via a dialog; it calls `onThemeModeChange(mode)` which writes to DataStore via `MainActivity`.

---

## DataStore keys

All preferences live in `DataStoreManager`. The keys:

| Key | Type | Default | Purpose |
|---|---|---|---|
| `api_key` | String | null | Anthropic API key |
| `dark_theme` | Boolean | false | Legacy, superseded by `theme_mode` |
| `model` | String | `claude-sonnet-4-6` | Active model ID |
| `theme_mode` | String | `"system"` | `"system"` / `"light"` / `"dark"` |
| `last_seen_release` | String | null | Suppresses repeated update dialogs |
| `user_email` | String | null | Stored after account pick |
| `user_name` | String | null | Stored after account pick |
| `custom_instructions` | String | `""` | Prepended as system prompt |
| `notifications_on` | Boolean | true | UI toggle only (no FCM wired) |
| `haptics_on` | Boolean | true | UI toggle only |
| `voice_name` | String | `"Aria"` | TTS voice selection |

Logout calls `dataStore.clearAll()` (wipes all keys) then navigates to Login.

---

## Chat / messaging

- `ChatRepository` holds a `Map<String, ChatSession>` in a `MutableStateFlow`. Sessions are **in-memory only** — they reset on app restart.
- `ChatViewModel(key = chatId ?: "new_chat")` — the `key` parameter is critical. Without it, navigating to different chats reuses the same ViewModel instance and shows the wrong messages.
- `AnthropicClient.stream()` uses OkHttp with Server-Sent Events (SSE). It reads `data:` lines, parses `SseEvent` / `SseDelta`, and emits text chunks into a Kotlin `Flow<String>`.
- The active model is read from DataStore each time `sendMessage()` is called. Default is `claude-sonnet-4-6`.
- `custom_instructions` from DataStore is **not yet wired** into `ChatViewModel.sendMessage()` as a system prompt — this is a known gap.

---

## Projects

`ProjectRepository` is a Kotlin `object` with a `MutableStateFlow<List<Project>>`. All CRUD is in-memory (resets on restart). `ProjectsScreen` provides full create / edit / delete dialogs. Opening a project navigates to `ChatScreen` with the project's ID as `chatId`.

---

## Voice mode

`VoiceScreen` uses:
- `android.speech.SpeechRecognizer` for speech-to-text (requires `RECORD_AUDIO` permission).
- `android.speech.tts.TextToSpeech` to read assistant replies aloud.
- State machine: `IDLE → LISTENING → THINKING → SPEAKING → IDLE`.

The selected TTS voice name from DataStore (`voice_name`) is matched against available `TextToSpeech.Voice` objects by name prefix.

---

## Branding

The app icon (`R.mipmap.ic_launcher_round`) is used throughout instead of the old `✦` diamond text:
- Chat bubble avatar (28dp circle)
- Chat empty state (64dp rounded square)
- Drawer header logo (30dp)
- Typing indicator avatar
- Code screen Claude suggestion

Do **not** re-add `Text("✦")` anywhere. If you need a Claude avatar, use:
```kotlin
Image(
    painter = painterResource(R.mipmap.ic_launcher_round),
    contentDescription = null,
    modifier = Modifier.size(28.dp).clip(CircleShape),
)
```

---

## Key libraries

| Library | Version | Purpose |
|---|---|---|
| Jetpack Compose BOM | latest | All Compose modules |
| Navigation Compose | — | `NavHost`, `composable()` |
| Material3 | — | UI components, `isSystemInDarkTheme()` |
| DataStore Preferences | — | Persistent settings |
| OkHttp | — | HTTP + SSE streaming |
| Gson | — | JSON parsing |
| Coil Compose | 2.7.0 | Image loading (picker preview in Composer) |
| play-services-auth | 21.3.0 | `AccountPicker` for Google account selection |
| Core Splashscreen | — | Splash screen |
| Activity Compose | — | `rememberLauncherForActivityResult` |

---

## What's real vs. placeholder

| Feature | Status |
|---|---|
| API key auth + validation | Real |
| Chat with streaming | Real |
| Library (chat history) | Real (in-memory, resets on restart) |
| Projects CRUD | Real UI, in-memory only |
| Voice STT/TTS | Real |
| Settings (theme, model, custom instructions) | Real |
| Design screen | Placeholder UI |
| Code screen | Placeholder UI |
| Notifications | Toggle only, no FCM |
| Haptics | Toggle only, no implementation |
| Custom instructions → system prompt | Stored but not sent to API yet |
| Chat persistence across restarts | Not implemented |

---

## Common pitfalls

1. **"File has not been read yet"** — The `Edit` tool requires a prior `Read` of the same file in the session. If you get this error, `Read` the file first, then `Edit`.

2. **`Image` composable vs `Icons.Outlined.Image`** — Files that import `androidx.compose.material.icons.outlined.*` will have `Icons.Outlined.Image` (an extension property, not a function) in scope. If you add an `Image(painter = ...)` composable call in such a file and the file does NOT have `import androidx.compose.foundation.*`, the compiler will pick `Icons.Outlined.Image` and fail with "None of the following candidates is applicable because of a receiver type mismatch". Fix: add `import androidx.compose.foundation.Image` explicitly (or use the `foundation.*` wildcard). This already bit `ChatDrawer.kt`.

3. **`isSystemInDarkTheme()` is not importable from `material3`** — Despite being listed in Material3 docs, `import androidx.compose.material3.isSystemInDarkTheme` fails to compile in this project setup. Use the platform API instead:
   ```kotlin
   import android.content.res.Configuration
   import androidx.compose.ui.platform.LocalConfiguration
   // Inside a composable:
   val configuration = LocalConfiguration.current
   val systemDark = configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
   ```
   This is what `MainActivity.kt` uses. Do not change it back to the material3 import.

4. **Adding a new Screen** — Add it to `sealed class Screen` in `NavGraph.kt`, add a `composable()` block in `ClaudeNavHost`, and add navigation calls wherever needed. If it should appear in the bottom nav, add it to `bottomNavScreens`.

5. **ViewModel scope** — Always pass `key = chatId ?: "new_chat"` to `viewModel()` in `ChatScreen`. Without this, back-navigating and re-opening a chat can show stale state.

6. **URL-encoding nav args** — The Login→ApiKeySetup route passes email/name as query params. Always `URLEncoder.encode(..., "UTF-8")` before navigating and `URLDecoder.decode(..., "UTF-8")` in the receiving composable.

7. **No Hilt** — Do not add Hilt. Use `DataStoreManager.get(context)` or `remember { DataStoreManager.get(context) }` inside composables.

8. **Theme colors** — Always use `LocalClaudeColors.current` tokens. Never hardcode colors except for one-off accent shades inside static content (diff viewer, code blocks).
