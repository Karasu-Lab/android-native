# AGENTS.md

## Package structure

The root package is `com.karasu256.karasulab`.

- `api`: Where interfaces live. Holds the Firebase interfaces and the OAuth flow interfaces.
- `api.client`: Holds the requests, split into the `ApiClient` for api.karasu256.com and the `AuthClient` for api-auth.karasu256.com.
- `components.ui`: UI components, foldered by responsibility.
- `components.pages`: Screens and view models placed next to each other as a set, foldered per page.
- `utils`: Private methods and shared logic that would otherwise be scattered across components and APIs, grouped by responsibility into `...Utils` classes.
- `logging`: Logging.
- `errors`: Custom error classes and enums.
- `routes`: Compose Destinations routing.
- `theme`: The Compose theme.

## Rules

- When creating a pull request, always branch from `preview` and open it against `preview`.
- Do not invent packages. Place new code within the package structure above.
- Follow the package structure rules above.
- Move single-purpose constants into the defaults of the component that uses them. Inline constants that were created without any plan to extend them.
- Give every variant dummy Firebase classes for the no-GMS pattern, so each pattern can be controlled in detail.
- Show loading UI elements as skeletons.
- Do not turn content that exists in cache into a skeleton.
- Do not hide everything that is loading.
- Show elements that cannot be operated in a disabled state instead of hiding them.
- Show elements that cannot be operated because they are loading in a disabled state instead of hiding them.
