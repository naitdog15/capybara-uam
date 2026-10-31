# Backport Collection — Credits & Licensing Disclaimer

This is a **standalone** community project. It is not affiliated with any existing mod pack,
modding team, or project. It contains **community backports** of third-party mods adapted for
Forge 1.20.1, each an independent reimplementation written from open-source reference material.
This project is **not affiliated with, endorsed by, or an official release from** any of the
original mod authors listed below.

---

## Rights & Ownership Statement

All original gameplay designs, art assets, models, textures, sounds, and source code
referenced during porting remain the **exclusive intellectual property of their respective
original authors and contributors**. This project:

- Makes **no claim of ownership** over any original mod's content, design, or code.
- Does **not** bundle or redistribute original compiled mod jars unless the applicable
  open-source license explicitly permits redistribution and full attribution is given.
- Adapts open-source code as a **derivative work** under the terms of each mod's own license.
- Preserves all original copyright notices in any directly adapted source files.
- Credits all original authors clearly and links to original source repositories.

These backports exist solely because the original authors have not published a Forge 1.20.1
release of their mod. They are a community effort to bring that work to players on that
version — not a replacement for, or competition with, the original.

If you are an original mod author and have concerns about this project's use of your work,
please open an issue or contact the maintainer directly. We will respond promptly and
respect any takedown or modification request.

---

## Backport Registry

One entry per mod. Add a new entry when starting work on a new backport.

---

### Capybara (UAM)

- **Original Name:** Capybara — a standalone release of the Capybara mob from Unnamed Animal Mod
  <!-- source: _reference/capybara-uam/Capybara-UAM-1.21-nf/README.md — "The Capybara mob from
       Unnamed Animal Mod in a standalone mod"; gradle.properties mod_name=Capybara -->
- **Original Authors:** Coda1552, TeamDraco, ZestyBlaze
  <!-- source: _reference/capybara-uam/Capybara-UAM-1.21-nf/gradle.properties —
       mod_authors=Coda1552, TeamDraco, ZestyBlaze
       Corroborated by src/main/templates/META-INF/neoforge.mods.toml —
       credits="Thank you for Coda and TeamDraco for the original Capybara mod"
       Reading: the original Capybara mob is Coda1552 + TeamDraco's work; the standalone
       1.21/NeoForge repackage is maintained by ZestyBlaze (whose GitHub hosts the repo). -->
  - Additional UAM author **`ninnih_`** — *unknown, needs user confirmation.* Claimed by this
    repo's own `mods.toml`/`gradle.properties` (`Coda1552, ninnih_, and TeamDraco`) but **not
    corroborated by any file in `_reference/capybara-uam/`**. Do not treat as evidenced.
- **Original License:** **All Rights Reserved to TeamDraco** — ⚠ **NOT an open-source license**
  <!-- source: _reference/capybara-uam/Capybara-UAM-1.21-nf/LICENSE — entire file is the single
       line: "All Rights Reserved to TeamDraco"
       Corroborated by gradle.properties mod_license=All Rights Reserved, which is injected into
       neoforge.mods.toml as license="${mod_license}". -->
  - See **Licensing caution** below — this conflicts with the Rights & Ownership Statement above,
    which presumes an open-source upstream license.
- Port permission: obtained from the mod owner (user-confirmed 2026-08-31).
- **Original Source URL:**
  - GitHub (canonical): <https://github.com/ZestyBlaze/Capybara-UAM> — branch `1.21-nf`
    <!-- source: neoforge.mods.toml issueTrackerURL="https://github.com/ZestyBlaze/Capybara-UAM/issues"
         and updateJSONURL="https://raw.githubusercontent.com/ZestyBlaze/Capybara-UAM/refs/heads/1.21-nf/updates.json"
         Repo/branch names are derived from those two URLs; the repo itself was not fetched. -->
  - CurseForge: <https://www.curseforge.com/minecraft/mc-mods/capybara-uam>
    <!-- source: neoforge.mods.toml displayURL, and updates.json "homepage" — identical value. -->
- **Original Version Ported From:** `3.0.0` for Minecraft **1.21.1** / **NeoForge 21.1.161**
  <!-- source: Capybara-UAM-1.21-nf/gradle.properties — mod_version=3.0.0,
       minecraft_version=1.21.1, neo_version=21.1.161.
       updates.json lists 3.0.0 as latest+recommended for 1.21.1 ("Initial Neoforge Port"). -->
- **Reference Archive:** `../../_reference/capybara-uam/Capybara-UAM-1.21-nf/` (extracted source
  tree; formerly `reference/Capybara-UAM-1.21-nf.zip` in the monorepo)
- **Adapted Package:** `com.temog.unnamedanimalmod`
  <!-- source: this repo's own src/main/java tree. The pre-migration placeholder in this file read
       `com.temog.backport.capybara`, which was never the package actually used. -->
- **Adapted Mod ID / Group:** `capybara_uam` / `com.temog.backport`
  <!-- source: this repo's gradle.properties (mod_id, mod_group_id). -->
- **Backport Status:** In progress — Capybara armor item + armor/saddle render layers, mount
  events, and a follow-owner goal are implemented in this repo.
- **Redistribution of Original Jar:** No — source-based port only. No upstream compiled jar is
  present in or shipped by this repo.
- **Notes:**
  - The upstream *parent* mod, **Unnamed Animal Mod** (group `teamdraco.unnamedanimalmod`), has a
    separate snapshot at `../../_reference/capybara-uam/unnamedanimalmod-master/`. That snapshot
    contains **no LICENSE and no README** — the parent mod's license is therefore
    **unknown — needs user confirmation**.
    <!-- verified: find on unnamedanimalmod-master maxdepth 1 for *licen*/*readme* returned nothing. -->
  - Wolf-armor-derived art under `../../_reference/capybara-uam/wolf-armor-reference/` originates
    from **Mojang's vanilla Minecraft** wolf armor (1.20.5+). Provenance of those specific PNG
    files and the terms under which vanilla-derived art may ship here are
    **unknown — needs user confirmation.**
  - **Capybara pup (baby) assets** (added 2026-10-29, "Tiny Takeover" alignment): the pup mesh is
    original geometry sized after the proportions of vanilla Minecraft 26.1 baby mobs (no vanilla
    mesh copied); the pup textures are derived (per-face remap, then repainted) from this mod's
    UAM adult skins `capybara.png`, `capybara_albino.png` and `mario.png`; the pup sounds are
    derived (tempo/pitch/filter edits) from UAM's adult `ambient_1/2`, `hurt` and `death` oggs.
    They inherit the adult art's **All Rights Reserved to TeamDraco** status (see the Licensing
    caution below). Design notes: `../../_reference/capybara-uam/baby-tiny-takeover-2026-10-29/`.
  - **Mud overlays and sleep voice** (added 2026-10-29): the six mud-coat overlay PNGs
    (`textures/entity/mud/`) are hand-painted to sit on this mod's UAM adult and pup meshes/skins; the
    sleep oggs (snore, breath, yawn, sleep sigh, sleep murmur, wake grumble; second pass 2026-10-31) take their
    voiced parts from vowel frames of UAM's adult `ambient_1` recording (formant-preserving resynthesis) and
    add generated breath noise. The mud-bath `happy_1-4` oggs (2026-10-31) are built the same way from `ambient_1` vowel frames.
    Same **All Rights Reserved to TeamDraco** caveat as the pup assets.
    Notes: `../../_reference/capybara-uam/mud-snooze-play-2026-10-29/`.

---

## Licensing caution — read before shipping

⚠ The only license evidence available for **Capybara (UAM)** is the verbatim line
`All Rights Reserved to TeamDraco`. **All Rights Reserved grants no permission to copy, adapt,
or redistribute.** That directly conflicts with this document's Rights & Ownership Statement,
which assumes each backported mod carries an open-source license permitting derivative works.

Consequences that have **not** been resolved and require a decision from the project owner:

1. A source-based reimplementation from an All-Rights-Reserved codebase is **not** covered by the
   "adapts open-source code as a derivative work" clause above.
2. No permission grant, exemption, or author contact has been recorded anywhere in
   `_reference/capybara-uam/`.
3. Until that is resolved, this backport should be treated as **local development only** — do not
   publish, distribute, or upload the built jar.

**Action required:** obtain and record explicit permission from TeamDraco / ZestyBlaze, or
confirm a different applicable license, before any distribution.

---

## Provenance of this file

Original `CREDITS.md` was carried over byte-for-byte from the pre-migration working tree at
`temog-port/capybara_uam/CREDITS.md` (untracked in the monorepo git). The header, Rights &
Ownership Statement, and the entry template below are **unmodified**. Only the three
`*(fill in — …)*` placeholders in the Capybara (UAM) entry were completed, plus the added
notes, the Licensing caution, and this section.

Every filled value carries an inline `<!-- source: … -->` comment naming the exact reference file
it was read from, all under `../../_reference/capybara-uam/`. **No value was inferred from memory
or from the network** — nothing was fetched; URLs above are quoted as they appear in upstream
metadata files, not visited. Anything not evidenced by a file in `_reference/` is explicitly
marked *unknown — needs user confirmation* rather than guessed.

Filled 2026-08-31 during the temog-port monorepo → per-repo migration.

---

<!--
TEMPLATE — copy this block for each new mod:

### Mod Display Name

- **Original Name:**
- **Original Authors:**
- **Original License:**
- **Original Source URL:**
- **Original Version Ported From:**
- **Reference Archive:** `reference/<filename>`
- **Adapted Package:** `com.temog.backport.<modname>`
- **Backport Status:** Not started / In progress / Complete
- **Redistribution of Original Jar:** No — source-based port only
- **Notes:**
-->
