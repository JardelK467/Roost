# Roost

Roost is a Kotlin Multiplatform user feed app targeting Android and iOS.

The project is built around a shared codebase for data, domain, and presentation logic, with platform-specific entry points for Android and iOS.

## Architecture

The app uses a lightweight Clean Architecture + MVVM structure:

- `data` contains repository implementations, local persistence, remote data sources, and mapping logic
- `domain` contains models, repository contracts, and result/error types
- `presentation` contains Compose UI, ViewModels, UI state, and one-off UI events

The shared repository coordinates local-first reads from SQLDelight with remote sync through the GoRest API. UI state is exposed from the ViewModel using `StateFlow`, while transient UI events such as create success, delete undo prompts, and errors are emitted via `SharedFlow`.

This structure was chosen to keep responsibilities clear, make business logic easier to test, and support reuse across both Android and iOS.

## Offline and sync behaviour

The app follows an offline-friendly approach:

- users are observed from the local database
- refresh syncs remote data into local storage
- create and delete actions are staged locally and flushed when possible
- cached content can remain visible when network calls fail

This keeps the feed usable in poor network conditions while still making sync behaviour explicit and testable.

## Local setup

Authenticated GoRest operations require a personal access token. This is intentionally not committed to source control.


Add the following to your untracked `local.properties` file:

```properties
gorest.token=your_personal_access_token
gorest.api=https://gorest.co.in/public/v2/
```
This project reads those values at build time so secrets stay out of the repository.

## Running the project

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp` in Xcode and run from there

## Running tests

- Android host tests: `./gradlew :shared:testAndroidHostTest`
- iOS simulator tests: `./gradlew :shared:iosSimulatorArm64Test`

## AI usage

AI was used to accelerate implementation.

It was mainly used to:

- help plan the project structure and validate the Clean Architecture / MVVM setup
- speed up implementation of repetitive or boilerplate-heavy pieces
- review key components for missing edge cases and state-handling gaps
- support iteration on UI behavior, offline handling, and state restoration

Final design choices, architecture decisions, trade-offs, and integration details were reviewed and adapted manually to fit the brief.
