# Changelog

## 2026.1.1 (2026-12-30)

- Fixed "Load from editor" on IntelliJ IDEA 2025.3, 2026.1 and 2026.2 by resolving `FileEditorManager.getInstance(Project)` without a version-specific `Companion` field reference.

## 2026.1.0 (2026-12-30)

- First Marketplace release of GROQ Query for JetBrains IDEs.
- GROQ language support for `.groq` files: hand-written lexer, syntax highlighting, color settings page, completion, line comments, and bracket matching.
- GROQ Query tool window with a syntax-highlighted query editor, Run query button, Load from editor, Clear, and a formatted JSON result viewer.
- Run GROQ Query action in Tools menu and editor context menu (runs selection or whole file).
- Sanity Content Lake query execution with optional bearer token, API error extraction, elapsed/server timing, and readable failure messages.
- Automatic projectId/dataset detection from `sanity.cli.*`, `sanity.config.*`, `.env`, and `.env.local`, with manual settings overrides and configurable API version.
- Paid plugin licensing via JetBrains Marketplace (`product-descriptor` code `PGROQ`) with a 30-day trial banner and Buy license button.
- Unit tests for tokenizer, config detection, HTTP client, licensing, and plugin descriptor.
