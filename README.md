# GROQ Query for JetBrains

GROQ language support and a live Sanity query runner for JetBrains IDEs (WebStorm, IntelliJ IDEA, PyCharm, Rider, and other IntelliJ-based IDEs).

> Status: `plugin/` IntelliJ Platform plugin (version `2026.1.1`) implemented. Target IDE: IntelliJ IDEA 2026.3.x (build 263), platform-only API (`com.intellij.modules.platform`), compatible with IntelliJ IDEA, WebStorm, PyCharm and Rider (`since-build` 253, `until-build` 263.*).

## Why GROQ Query?

- GROQ is the query language used by [Sanity](https://www.sanity.io/), and JetBrains IDEs had no dedicated GROQ plugin when this project started: Marketplace search for "GROQ" returned only unrelated AI plugins.
- Demand signal: [sanity-io/GROQ#28](https://github.com/sanity-io/GROQ/issues/28) ("GROQ Syntax highlighting in Jetbrains WebStorm") has 50 👍 reactions and open requests from WebStorm users since 2020.
- Reference demand: the official Sanity extension for VS Code (`sanity-io.vscode-sanity`) has ~54k installs.
- `GROQ Query` is a small, focused paid plugin: syntax highlighting, completion, and a query runner that executes `.groq` queries against Sanity Content Lake and shows formatted JSON results.

## Features

- **Syntax highlighting** for `.groq` files: comments, strings, numbers, keywords, operator keywords (`in`, `match`, `asc`, `desc`, `fn`), built-in functions, namespaced calls (`pt::text(...)`), parameters (`$slug`), `@`, `^`, wildcards, operators, and punctuation.
- **Color settings page** (`Settings | Editor | Color Scheme | GROQ`) with a demo query and customizable attributes.
- **Code completion** for GROQ keywords, built-in functions, namespaced functions (`pt::text`, `geo::distance`, ...), system fields (`_id`, `_type`, `_rev`, ...), and namespaces.
- **Editor support**: `//` line comments, bracket matching for `()`, `[]`, `{}`.
- **GROQ Query tool window**:
  - Query editor with GROQ syntax highlighting.
  - **Run query** executes against Sanity Content Lake (`https://<projectId>.api.sanity.io/<apiVersion>/data/query/<dataset>?query=...`).
  - JSON result viewer with pretty-printed output, elapsed time, HTTP status, and readable API errors.
  - **Load from editor** loads the selection or whole file from the active editor.
  - License/trial banner and **Buy license** button.
- **Run GROQ Query** action in **Tools** menu and editor context menu: runs the selected text (or the whole file) in the tool window.
- **Automatic configuration detection**: reads `projectId` and `dataset` from `sanity.cli.*` or `sanity.config.*` (`ts`, `js`, `mjs`, `cjs`) and falls back to `.env` / `.env.local` (`SANITY_STUDIO_PROJECT_ID`, `SANITY_STUDIO_DATASET`) when settings are empty.
- **Settings** (`Settings | Tools | GROQ Query`): override project ID, dataset, API version (default `v2021-10-21`), and optional API token for private datasets.
- **Paid plugin licensing**: `product-descriptor` code `PGROQ`, 30-day trial fallback banner, `LicensingFacade` check for `PGROQ`, and a stable Marketplace purchase link.

## Supported IDEs and file types

- **IDEs:** WebStorm, IntelliJ IDEA, PyCharm, Rider and other IntelliJ-based IDEs (plugin depends only on `com.intellij.modules.platform`).
- **File type:** `.groq` files (language id `GROQ`).
- **Target build:** IntelliJ Platform 2026.3.2 (build 263), `since-build` 253, `until-build` 263.*.

## Installation

1. Build the plugin ZIP: `./gradlew :plugin:buildPlugin` (output: `plugin/build/distributions/plugin-2026.1.1.zip`).
2. In the IDE: **Settings | Plugins | ⚙ | Install Plugin from Disk...** and select the ZIP (or install from JetBrains Marketplace once published).
3. Open a `.groq` file, or open the **GROQ Query** tool window (right side) / **Tools | GROQ Query** action.

## Usage

1. Open or create a `.groq` file, for example:

   ```groq
   // Latest posts with authors
   *[_type == "post" && defined(slug.current)] | order(publishedAt desc)[0...10] {
     title,
     "slug": slug.current,
     "author": author->{name, "avatar": image.asset->url}
   }
   ```

2. Open the **GROQ Query** tool window and paste the query, or select a query in the editor and choose **Tools | Run GROQ Query** (also in the editor context menu).
3. **Project ID and dataset** are resolved in this order:
   - Values from **Settings | Tools | GROQ Query** (non-empty values win).
   - `sanity.cli.ts/js/mjs/cjs` or `sanity.config.ts/js/mjs/cjs` in the project root.
   - `.env` / `.env.local` keys `SANITY_STUDIO_PROJECT_ID` and `SANITY_STUDIO_DATASET`.
4. Click **Run query** (or use the editor action). The JSON `result` from Sanity is shown pretty-printed in the **Result (JSON)** pane.
5. For private datasets, add a Sanity API token in **Settings | Tools | GROQ Query**; it is sent as `Authorization: Bearer <token>` and stored in IDE settings.

### Settings

- **Sanity project ID** — for example `abc12345`.
- **Dataset** — for example `production`.
- **API version** — default `v2021-10-21`; a date such as `2024-01-01` is normalized to `v2024-01-01`.
- **API token (optional)** — only needed for private datasets. Leave empty for public datasets.

## How it works

- **Language:** `GroqTokenizer` is a small hand-written lexer for GROQ tokens (comments, strings with escapes, numbers including negative/decimal/exponent forms, ranges `..`/`...`, operators, namespaces `::`, functions, variables, wildcards, brackets). `GroqLexer` adapts it to the IntelliJ lexer API; `GroqSyntaxHighlighter` maps tokens to color attributes.
- **Completion:** `GroqCompletionContributor` offers keywords, operator keywords, built-in functions, namespaced functions, system fields, and namespaces.
- **Query client:** `GroqQueryClient` builds the Sanity Content Lake URL, validates project/dataset/API version, sends the GET request with an optional bearer token, extracts `result` and `ms` from successful responses, and extracts `error.description` / `error.message` from failures.
- **Config detection:** `SanityConfigDetector` scans Sanity CLI/config files and `.env` files in the project root; `SanityConfigResolver` merges them with explicit settings.
- **UI:** `GroqPanel` hosts the query editor, JSON result viewer, license banner, and settings button. `GroqRunAction` loads the selection or file from the active editor and runs it in the tool window. `FileEditorManagerCompat` resolves `FileEditorManager.getInstance(Project)` reflectively (static method or Kotlin `Companion`) so the same ZIP works on IntelliJ Platform 2025.3 through 2026.3 without linking to `FileEditorManager.Companion`.
- **Licensing:** `LicenseService` checks `LicensingFacade` for `PGROQ` (product licenses, confirmation stamps, expiration dates) and tracks a local 30-day trial from first run in `PropertiesComponent`.

## Licensing and pricing

- The plugin is published as a **paid plugin** on JetBrains Marketplace: **Perpetual (one-time) license, $5.00 USD, with a 30-day free trial**.
- Plugin descriptor: `<product-descriptor code="PGROQ" release-date="20261230" release-version="20261" optional="false"/>`, plugin version `2026.1.1`.
- The **Buy license** button opens `https://plugins.jetbrains.com/plugin/index?xmlId=dev.furkancakir.groq`; JetBrains Marketplace redirects this stable `xmlId` URL to the published plugin page once the plugin is live.
- While unlicensed, the tool window remains usable and shows a trial banner; after trial expiry the purchase prompt stays visible.

## Fixtures, tests and verification

Tests are pure JVM JUnit 6 tests in `plugin/src/test/kotlin`:

- `language/GroqTokenizerTest` — 7 tests covering a full query, comments/escaped strings, numbers/ranges/subtraction, functions/namespaced calls/keywords, variables/wildcards/special tokens, contiguous token coverage, and built-in lists.
- `client/SanityConfigDetectorTest` — 5 tests for `sanity.cli.*`, `sanity.config.*`, `.env` fallback, missing config, and settings override/default API version.
- `client/GroqQueryClientTest` — 6 tests for URL building/encoding, success pretty-printing, API error parsing, non-JSON/null results, a local HTTP server round-trip with token and query parameter, and unreachable endpoint handling.
- `license/LicenseTest` — 5 tests for licensed state, 30-day trial countdown/expiry, `LicensingFacade` product license/expiry, stable Marketplace URL/product code, and confirmation stamp.
- `PluginDescriptorTest` — 2 tests for plugin id, name, vendor URL, platform dependency, paid product descriptor, tool window/action/extension registrations, and GROQ file type.
- `ui/FileEditorManagerCompatTest` — 3 tests for static `FileEditorManager.getInstance(Project)` resolution on older platform layouts, `Companion.getInstance(Project)` fallback on IntelliJ IDEA 2026.3, and absence of a direct `FileEditorManager$Companion` field reference in the compiled UI bytecode.

### Running tests and builds

Requirements: JDK 25 (IntelliJ Platform 2026.3 requires Java 25). The Gradle wrapper downloads Gradle 9.9.4; no global Gradle installation is needed. Pass the JDK installation path if Gradle cannot discover it:

```bash
./gradlew clean test build
./gradlew :plugin:buildPlugin
./gradlew :plugin:verifyPlugin
./gradlew :plugin:runIde -PrunWithoutLicense -PrunIdeProject=/path/to/sanity-project
```

Build output: `plugin/build/distributions/plugin-2026.1.1.zip`.

### Verified result on 2026-12-30 (clean build, Linux aarch64)

```text
plugin tests: 28 tests, 0 failures, 0 errors, 0 skipped
./gradlew clean test build: BUILD SUCCESSFUL
./gradlew :plugin:buildPlugin: BUILD SUCCESSFUL
./gradlew :plugin:verifyPlugin: BUILD SUCCESSFUL
  IU-263.9005.84 (IntelliJ IDEA 2026.3.2): Compatible — 6 deprecated, 6 experimental API usages
  IU-262.13339.17 (IntelliJ IDEA 2026.2.7): Compatible — 6 deprecated, 6 experimental API usages
  IU-261.27258.209 (IntelliJ IDEA 2026.1.5.3): Compatible — 6 deprecated, 6 experimental API usages
  IU-253.33813.136 (IntelliJ IDEA 2025.3.6.4): Compatible — 6 deprecated, 6 experimental API usages
ZIP: plugin/build/distributions/plugin-2026.1.1.zip (742,980 bytes)
```

`buildSearchableOptions` is disabled in `plugin/build.gradle.kts` because the IntelliJ Platform Gradle plugin cannot collect searchable options for paid plugins in headless mode (it requires a valid license and UI dialog).

Toolchain: Kotlin 2.5.0, Gradle 9.9.4, JUnit 6.1.3, kotlinx-serialization-json 1.13.0, IntelliJ Platform Gradle Plugin 2.20.1, IntelliJ IDEA 2026.3.2.

### Sandbox (`runIde`) verification (2026.1.0 baseline; 2026.1.1 keeps the same UI and changes only `FileEditorManager` resolution)

- `./gradlew :plugin:runIde -PrunWithoutLicense -PrunIdeProject=/tmp/opencode/groq-sandbox-project` starts IntelliJ IDEA 2026.3.2 on Xvfb and loads `GROQ Query (dev.furkancakir.groq, 2026.1.0)` (`Loaded custom plugins` in `idea.log`); no `SEVERE`/`ERROR` entries were logged during the run.
- Opening `queries/posts.groq` shows GROQ syntax highlighting (comment, numbers, strings, functions, operators, identifiers, brackets).
- The **GROQ Query** tool window opens from Find Action and shows the trial banner (`Trial: 30 day(s) left...`), **Buy license** button, auto-detected config `Sanity: 3do82whm/production (sanity.cli.ts)`, **Run query** / **Load from editor** / **Clear** buttons, the query editor, and the **Result (JSON)** pane.
- Running **Tools | Run GROQ Query** on `posts.groq` executed `*[0...2] { _id, _type, "label": coalesce(title, name, "Untitled") }` against the public Sanity dataset `3do82whm/production` and displayed `Query succeeded in 492 ms (Sanity 3 ms)` with pretty-printed JSON results (2 documents) in the Result pane.
- **Settings | Tools | GROQ Query** opens the configurable with Sanity project ID, dataset, API version (`v2021-10-21`), and optional API token fields.
- Because the descriptor is a paid plugin (`optional="false"`), license-free sandbox runs use `-PrunWithoutLicense`, which patches only the sandbox descriptor to `optional="true"`; the distributed ZIP keeps `optional="false"`.
- `verifyPlugin`: plugin verifier reports **Compatible** for all four configured IntelliJ IDEA builds via `./gradlew :plugin:verifyPlugin` (IU-263.9005.84, IU-262.13339.17, IU-261.27258.209, IU-253.33813.136). Each build reports 6 deprecated and 6 experimental API usages (platform `ToolWindowFactory` defaults and `JPasswordField.getText`); there are no compatibility problems.
- The compiled `GroqPanel` and `FileEditorManagerCompat` classes contain no `FileEditorManager$Companion` field reference; `FileEditorManagerCompatTest` guards this and both reflection branches.

## Publishing to JetBrains Marketplace

1. Use the existing **Furkan Çakır** vendor account in JetBrains Marketplace Vendor Console (Trader verification and USD payout details are already configured for the vendor).
2. Create a new plugin: name **GROQ Query**, product code **PGROQ**, plugin id `dev.furkancakir.groq`.
3. Upload `plugin/build/distributions/plugin-2026.1.1.zip` (or `./gradlew :plugin:publishPlugin` with a Marketplace token).
4. Confirm `product-descriptor` code `PGROQ` matches the plugin product code and `release-version="20261"` matches plugin version `2026.1.1`.
5. Set pricing: **Paid plugin**, **Perpetual / one-time license**, **$5.00 USD**, **30-day free trial**; add EULA and English listing text from this README; icon: `plugin/src/main/resources/META-INF/pluginIcon.svg`.
6. Submit for review; stable URL after publishing: `https://plugins.jetbrains.com/plugin/index?xmlId=dev.furkancakir.groq`.

Suggested Marketplace keywords: `GROQ`, `Sanity`, `GROQ query`, `Sanity CMS`, `query runner`, `syntax highlighting`, `WebStorm`, `JetBrains`, `JSON`.

## Known limitations

- Syntax highlighting and completion currently apply to `.groq` files. GROQ tagged template literals (`groq\`...\``) inside JavaScript/TypeScript files are not injected yet.
- Completion is static (keywords, functions, system fields, namespaces); it does not read the Sanity schema for document types and field names yet.
- No formatter, linter, query history, or schema-aware diagnostics yet.
- Query execution uses the Sanity Content Lake HTTP API and requires network access; private datasets need an API token with read access.
- The API token is stored in IDE settings (`PropertiesComponent`), not in the OS keychain/password safe.
- The plugin is verified against IntelliJ IDEA 2025.3.6.4, 2026.1.5.3, 2026.2.7 and 2026.3.2 on Linux aarch64; WebStorm, PyCharm, and Rider rely on the platform-only descriptor and were not individually run on this host.
