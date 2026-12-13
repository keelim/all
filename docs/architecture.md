# Android and multiplatform architecture

Six Android application modules compose shared libraries and independently own app navigation and release workflows. `composeApp` is a separate Compose Multiplatform host. The Gradle module registry and included `build-logic` build determine build membership; the Rust crate and iOS host have separate manifests.

UI events flow from a Screen through its Route/host callbacks and ViewModel. ViewModels expose StateFlow/Flow; repositories coordinate persistence/network data and return state to lifecycle-aware Compose collectors. App features consume repository contracts rather than constructing DAOs.

`core:data:data-api` supplies repository interfaces. `core:data:data-impl` implements them using Room/DAOs in `shared` and bindings/mapping in `core:database`, DataStore, and network clients. `core:model` carries shared models and `core:domain` holds deterministic wellness rules. `core:common` holds platform-neutral helpers in `commonMain`, Java-backed contracts and formatters in `jvmAndAndroidMain`, and Android lifecycle and framework integration in `androidMain`. `core:device` owns device permissions, broadcasts, and SDK integrations in `androidMain`. Network policy stays in the network DI/interceptor boundary.

`core:designsystem` supplies canonical Android Compose tokens/themes/primitives; `core:component` delegates compatibility APIs and hosts larger reusable widgets. Each Gradle feature exposes its contract through `feature:<name>:api` and keeps screens, entry registration, and runtime integration in `feature:<name>:impl`. Settings feature APIs alias the existing serializable keys in `core:navigation`. The settings hub navigates through those APIs, and `feature:ui-setting:impl` composes the individual entry registrations.

`shared` uses common and platform source sets for models, Room, and platform abstractions. Desktop window code is used only in desktop Compose contexts. `widget` and `benchmarks` provide Glance integration and isolated performance fixtures. They do not own product rules.

Firebase services, Google Maps, ads, and HTTP providers sit behind their app/device/network boundaries. The Rust cdylib provides an experimental native surface and the Xcode host supplies an Apple shell. Their presence is not proof of end-to-end integration.

## Android app lock

```mermaid
flowchart LR
    nanda[":app-nanda"]
    authentication[":core:authentication"]
    common[":core:common"]

    nanda -->|implementation| authentication
    nanda -->|implementation| common
    authentication -->|api| common
```

`:app-nanda` owns the saved lock preference and decides when to show protected screens. `:core:authentication` runs the Android system prompt and returns an authentication result. `:core:common` defines the `PrivacyAuthenticator` contract and provides the privacy settings repository and lock session controller.
