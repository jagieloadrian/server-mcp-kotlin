# Android and Material skills

How to use the `android-skills` and `material-3` agent skills (Claude Code plugins) together with these
standards. The skills hold platform detail and traps. The standards hold the decisions.

## Precedence

- These standards win over a skill. A skill's house defaults apply only where no standard decides.
- When a skill says "follow the project's convention", the convention is these standards.
- Sizes, spacing, contrast and touch targets come from [general/05](../general/05-ui-ux.md). The skills add
  component APIs, theming code and the M3 audit.

## Overrides

- DI (`android-skills:android-dev`, `android-skills:koin`): not Hilt and not `koin-ksp-compiler`. Koin with the
  Koin Compiler Plugin ([06](06-compose-multiplatform.md), Dependency injection).
- Errors (`android-skills:android-data-layer`, `android-skills:kotlin-coroutines`): the repository stays the error
  boundary, but it throws typed exceptions instead of returning `Result<T>` ([01](01-language.md), Errors). The
  ViewModel catches them and puts the error into `UiState`.
- Networking (`android-skills:android-retrofit`): Ktor client ([06](06-compose-multiplatform.md), Networking).
  Retrofit only in an Android-only project that already uses it.
- Auth (`android-skills:kmp-ktor`): the bearer refresh calls the OIDC provider's token endpoint, never an
  `auth/refresh` endpoint of the app ([general/04](../general/04-backend.md), Identity and roles).
- Tests (`android-skills:android-testing`): Kotest assertions and MockK ([07](07-testing.md)) instead of
  `assertEquals` and the skill's fakes-first default. Its Compose test rules (v2 test APIs, one shared scheduler,
  semantics selectors, test clock) apply as written.
- Screenshots (`android-skills:android-testing`): only local screenshot tests that write PNGs into the build
  directory, such as Roborazzi or Paparazzi. Never a hosted screenshot service ([general/05](../general/05-ui-ux.md),
  Checking UI changes).

## Which skill when

- Any Android or KMP task starts with `android-skills:android-dev`. It routes to the specific skill. Load only
  the skills the task needs: each one costs a few thousand tokens.
- Building UI: `material-3:material-3` for components, theming and tokens, `android-skills:compose` for state,
  side effects and performance. Reviewing UI: `android-skills:android-ux` and its M3 audit.
- `android-retrofit`, `rxjava-migration`, `pdf-annotations` and the Hilt parts only when the project already uses
  that technology.
- `android-skills:android-source-search` downloads public AOSP and AndroidX source. Use the sources that the IDE or
  Gradle already downloaded first.
- Skills and tools that a skill points to but that are not installed (Google's `testing-setup` skill, the
  `android-sources` MCP server) are installed only after asking.

## Setup and updates

- A project that wants the skills for every clone enables them in `.claude/settings.json`: `enabledPlugins` with
  `android-skills@android-skills` and `material-3@material-3-skill`, from the marketplaces
  `rcosteira79/android-skills` and `hamen/material-3-skill`.
- Reviewed versions: `android-skills` 5.9.0 and `material-3` 1.1.1, both markdown only, with no hooks, scripts or
  MCP servers. Review a new version before using it, hooks, scripts and MCP servers first, and update this line.
