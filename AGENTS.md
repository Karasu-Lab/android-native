# AGENTS.md

## Package structure

The Gradle namespace is `com.karasu256.karasulab`. Packages live under `com.karasu256`.

- `karasulab`: The application, activities, `MainScreen`, `SplashScreen`, startup state, `ui.ShellLayout`, `di`, and `init`.
- `navigation`: Core navigation components.
- `auth`: Authentication and sessions. Code outside this package uses only `AuthClient`, `OAuthClient`, `Session`, and `AuthHttpClient` for session management, plus the `dto`, `model`, `credential`, `flow`, and `firebase` subpackages. Never import `auth.internal` from outside `auth`.
- `accounts.pages`: Screens and view models placed next to each other as a set, foldered per page.
- `accounts.repository`: Account domain repositories and flows.
- `accounts.data`: Account data classes. Request and response bodies go in `accounts.data.dto`.
- `accounts.api`: API clients. `ApiClient` for api.karasu256.com and `AccountClient` for the account endpoints of api-auth.karasu256.com.
- `accounts.ui.components`: Shared UI components, foldered by responsibility. They take no domain types, and adjacent view models manage state only.
- `theme`: Themes extending `AbstractTheme`. Colors are split into one data class per component in `theme.components` and per screen in `theme.screens`.
- `utils`: Domain-free data processing, grouped into `...Utils`. `utils.http` holds HTTP errors and `utils.logging` holds logging.

## Rules

- Do not build unless explicitly instructed to.
- Do not commit or push unless explicitly instructed to.
- Do not write content with heredocs.
- When creating a pull request, always branch from `preview` and open it against `preview`.
- Do not include reports or check list items in a pull request body that mention real devices or operation checks.
- Do not work around a dependency failure by downgrading a library version. Fix the root cause instead, for example by adding or updating the missing supporting library.
- Do not invent packages. Place new code within the package structure above.
- Follow the package structure rules above.
- Move single-purpose constants into the defaults of the component that uses them. Inline constants that were created without any plan to extend them.
- Give every variant dummy Firebase classes for the no-GMS pattern, so each pattern can be controlled in detail.
- Show loading UI elements as skeletons.
- Do not turn content that exists in cache into a skeleton.
- Do not hide everything that is loading.
- Show elements that cannot be operated in a disabled state instead of hiding them.
- Show elements that cannot be operated because they are loading in a disabled state instead of hiding them.
