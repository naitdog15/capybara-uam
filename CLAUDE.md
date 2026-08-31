# CLAUDE.md — capybara-uam

## Identity

This repo is **`capybara-uam`** (modid `capybara_uam`): a **standalone Forge 1.20.1 backport** of the
Capybara from **Unnamed Animal Mod**, whose upstream is NeoForge 1.21.

- Java package root: **`com.temog.unnamedanimalmod`**
- Gradle group: `com.temog.backport` · archivesName `capybara_uam` · version `1.0.0`
- Mixin config: `capybara_uam.mixins.json` (package `com.temog.unnamedanimalmod.mixin`;
  currently declares **no mixins** — the config is wired but empty)

### This is NOT an NML module

Read this before wiring anything:

- It does **not** depend on `notminelegacy` (NML), and must never `import com.temog.notminelegacy.*`.
- `src/main/resources/META-INF/mods.toml` declares exactly **two** mandatory dependencies:
  `forge` and `minecraft`. Both are satisfied by the toolchain — **no jars need staging** to
  compile or run. There is no `run/mods_raw/` and no `stageRunMods` task here.
- The NML module-ownership rules (enchant compat → OverdueOverhauls, cross-mod bridges →
  BuildingBridges, etc.) **do not apply** to this repo. It is its own mod.
- None of `../../_context/rules/path-scoped/*.md` apply here — every one of them is scoped to
  `com.temog.notminelegacy.**` paths. (`chest-bridge-donkey-containers.md` mentions capybaras, but
  it governs the *BuildingBridges* side of that bridge in the NML repo, not this mod's own
  `CapybaraChestLayer`.) Do not copy them in.

## ⚠ Licensing — read before distributing anything

The upstream mod's `LICENSE` reads, in full: **`All Rights Reserved to TeamDraco`**.
That is **not** an open-source license and grants no rights to copy, adapt, or redistribute.

- Treat this repo as **local development only**. Do **not** publish, distribute, or upload the
  built jar, and do not add a git remote.
- Full evidence, citations, and the unresolved questions are in **`CREDITS.md`** — read it before
  doing any porting work.
- This repo does **not** publish a jar to `_tools/built-jars/`; it is not part of the NML ecosystem.

## Backport workflow (non-negotiable)

1. **Record credit BEFORE porting.** Add/complete the mod's entry in `CREDITS.md` — original name,
   authors, license, source URL, version ported from — *before* writing code.
2. **Source-based reimplementation only.** Read upstream source as reference and re-write it
   against Forge 1.20.1 APIs. Never copy a compiled upstream jar into the build, and never
   redistribute one.
3. **Preserve copyright notices** in any file adapted closely from upstream.
4. Adapt NeoForge → Forge (registry events, `IEventBus`, `DeferredRegister`), 1.21 → 1.20.1
   official mappings, and changed/removed APIs.

## Reference material (read-only)

Everything upstream lives at **`../../_reference/capybara-uam/`** — never inside this repo, and
never modified from here:

| Path | What it is |
|---|---|
| `Capybara-UAM-1.21-nf/` | Upstream NeoForge 1.21.1 source (v3.0.0) — the port target. Has `LICENSE`, `README.md`, `gradle.properties`, `src/main/templates/META-INF/neoforge.mods.toml` |
| `unnamedanimalmod-master/` | Parent Unnamed Animal Mod snapshot (1.16.5 era). **No LICENSE, no README** — parent license unknown |
| `wolf-armor-reference/` | Vanilla wolf-armor art used while deriving the capybara armor textures |
| `reports/`, `session_context/`, `2026-06-10/`, `2026-06-30/` | Prior design/diagnostic notes from the monorepo era |
| `WORKSPACE_CONTEXT_original.md` | The pre-migration `WORKSPACE_CONTEXT.md`, kept for provenance only — **its modid (`backport_sandbox`) and package root (`com.temog.backport`) claims are STALE and wrong for this repo.** Do not follow it |

Workspace-wide context: `../../_context/` (see `LEADER_PROTOCOL.md`, `memory/`).

## Build & run

All commands run from the repo root. The Gradle daemon is **disabled** in `gradle.properties`.

```powershell
.\gradlew.bat compileJava --offline   # fast compile check
.\gradlew.bat build --offline         # full jar -> build/libs/capybara_uam-1.0.0.jar
.\gradlew.bat runClient               # dev client
.\gradlew.bat runServer               # dedicated server (--nogui; needs run/eula.txt = eula=true)
.\gradlew.bat runData                 # data generators -> src/generated/resources
```

Drop `--offline` only when a new dependency must be resolved. MixinExtras 0.3.5 resolves from
remote Maven and is **jarJar-bundled into the output jar** — it is not a local jar.

Toolchain: Minecraft 1.20.1 · Forge 47.4.10 · ForgeGradle `[6.0,6.2)` · Java 17 · official 1.20.1
mappings.

### Gradle concurrency

This workspace shares one Gradle cache. Before any gradle invocation acquire a slot file
(`../../_tools/.gradle-slot-A` or `-B`) containing `<repo> <task> <timestamp>`; if both are busy and
under 15 minutes old, wait and retry; a file older than 15 minutes is stale and may be replaced.
**Delete your slot file immediately after gradle exits.**

## Repo boundaries

- Write boundary is **this repo only**. Sibling repos under `../` may be read, never written.
- `../../_reference/` is read-only during feature work.
- `C:\Users\Nathan\Documents\Minecraft\Temog3Workspace\temog-port` (no trailing dash) is the
  **read-only** pre-migration backup. Never write there and never run gradle there.
- `run/`, `run-data/`, `build/`, `.gradle/`, and `reference/` are gitignored — keep them out of commits.

## Migration note

Migrated from the `temog-port` monorepo (`@1cedd534`). The monorepo's root `.gitignore` had
enumerated most of this project's real source files, so the tracked-file list alone produced a
**non-buildable** repo; the full working tree was reconciled during migration. See `CREDITS.md`
and the migration report for the details.
