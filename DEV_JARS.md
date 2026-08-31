# Dev jars — capybara-uam

This repo needs **no locally-staged jars** to compile or run. Verified by reading `build.gradle`
directly (dependencies block reproduced below).

## Dependency resolution

```groovy
repositories {
    maven { url 'https://modmaven.dev' }
    maven { url 'https://api.modrinth.com/maven' }
}

dependencies {
    minecraft "net.minecraftforge:forge:${minecraft_version}-${forge_version}"

    // MixinExtras — useful for complex backport injection patterns
    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5"))
    implementation(jarJar("io.github.llamalad7:mixinextras-forge:0.3.5")) {
        jarJar.ranged(it, "[0.3.5,)")
    }
}
```

- **Forge** resolves from ForgeGradle's own tooling (`net.minecraftforge:forge:1.20.1-47.4.10`) —
  no local jar.
- **MixinExtras** (`io.github.llamalad7:mixinextras-{common,forge}:0.3.5`) resolves from remote
  Maven (Maven Central via the default ForgeGradle repos, reachable without the two extra
  repositories above) and is **jarJar-bundled into this mod's own output jar** at build time — it
  is not a compile-time local dependency and needs no staging.
- No `compileOnly fg.deobf(files('reference/...'))` line is active (the commented-out template at
  the bottom of `build.gradle` is unused).

## mods.toml dependencies

`src/main/resources/META-INF/mods.toml` declares exactly two mandatory dependencies:
`forge` and `minecraft` (both satisfied by the toolchain itself). **No other mod is required —
`runClient` needs no staged mods** in `run/mods_raw/` or elsewhere.

## Deviation note (resolved 2026-08-31 — supersedes the WF3 note)

The monorepo tracked only **45 paths** under `capybara_uam/`, of which 18 were `reference/` and
just **6 were Java files**. Staging only that list produced a repo that **did not compile**
(`package com.temog.unnamedanimalmod.client.model does not exist` — the mod's main class, entity,
model, renderer and registries were all absent).

**Root cause.** The monorepo's root `.gitignore` (9,465 lines) enumerates these files
individually at lines ~9309-9400, appended under the `# Reference mods (not part of build)`
heading by the unrelated bulk-import commit `91419c60` ("Add modern_1.20.1 build and Naturalist
features"). The block overran its heading and swept up real first-party source alongside the
`reference/` tree — it also caught `settings.gradle`, `capybara_uam.mixins.json` and `sounds.json`,
three files WF3 had already been forced to copy back by hand. So the exclusion is **incidental,
not a deliberate licensing quarantine**: the files were never deleted in history
(`git log --diff-filter=D` over `capybara_uam/src/main/java/**` is empty), they were simply never
committable.

Correction on the earlier note: there is **no** working nested `.git` — `git rev-parse
--show-toplevel` from inside `capybara_uam/` resolves to the parent monorepo, so the stray `.git`
directory there is inert and is not the cause of any tracking gap.

**Resolution.** The full working tree was reconciled into this repo:

- WF3's **12 build-scaffolding files** (`build.gradle`, `settings.gradle`, `gradle.properties`,
  `gradlew`, `gradlew.bat`, `gradle/wrapper/*`, `mods.toml`, `accesstransformer.cfg`,
  `capybara_uam.mixins.json`, `pack.mcmeta`, `sounds.json`) — orchestrator-approved.
- **28 further untracked-but-essential files** (12 Java + 16 resources: `lang/en_us.json`, the four
  capybara `.ogg` sounds, entity textures, spawn-egg model, biome-modifier and tag data).

`src/` is now **byte-identical to the source working tree at 60/60 files** (`diff -r` clean; the
only remaining differences are three *empty* directories, which git cannot track). `CREDITS.md`
was pulled in and its registry filled; `WORKSPACE_CONTEXT.md` was deliberately **not** — its modid
and package claims are stale — and is preserved at
`../../_reference/capybara-uam/WORKSPACE_CONTEXT_original.md` instead.
