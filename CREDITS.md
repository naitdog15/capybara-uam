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

- **Original Name:** Capybara, from **Unnamed Animal Mod** (UAM)
- **Original Authors:** Coda1552 (Koda) and TeamDraco
  - The original mod's own `mods.toml` lists its authors as "Coda, Tazz, Ninni, Esuoh" and credits
    "Sammy;, Ms. Ash". `ninnih_`, named in this repo's `mods.toml`, is taken to be that "Ninni".
- **Licence:** LGPLv3, with Coda1552's written permission (see the Licence section below).
- **Ported From:** TeamDraco's original Unnamed Animal Mod source (`teamdraco.unnamedanimalmod`, Forge 1.16.5 era)
- **Reference Archive:** `../../_reference/capybara-uam/unnamedanimalmod-master/`
- **Structure:** follows TeamDraco's layout (`init/UAMEntities`, `init/UAMItems`, `init/UAMSounds`,
  `client/ClientEvents`, `client/model`, `client/renderer/layer`, `common/entity/util/ai`).
- **Adapted Package:** `com.temog.unnamedanimalmod`
  <!-- source: this repo's own src/main/java tree. The pre-migration placeholder in this file read
       `com.temog.backport.capybara`, which was never the package actually used. -->
- **Adapted Mod ID / Group:** `uam_capybaras` (formerly `capybara_uam`) / `com.temog.backport`
  <!-- source: this repo's gradle.properties (mod_id, mod_group_id). -->
- **Backport Status:** In progress — Capybara armor item + armor/saddle render layers, mount
  events, and a follow-owner goal are implemented in this repo.
- **Redistribution of Original Jar:** No — source-based port only. No upstream compiled jar is
  present in or shipped by this repo.
- **Notes:**
  - The original source snapshot carries no licence file and its `mods.toml` says "All Rights Reserved".
    This port relies on Coda1552's written permission to release under the LGPLv3.
  - The base skins, chest textures and the `ambient_1/2`, `hurt` and `death` sounds are TeamDraco's original files.
  - Wolf-armor-derived art under `../../_reference/capybara-uam/wolf-armor-reference/` originates
    from **Mojang's vanilla Minecraft** wolf armor (1.20.5+). Provenance of those specific PNG
    files and the terms under which vanilla-derived art may ship here are
    **unknown — needs user confirmation.**
  - **Capybara pup (baby) assets** (added 2026-10-29, "Tiny Takeover" alignment): the pup mesh is
    original geometry sized after the proportions of vanilla Minecraft 26.1 baby mobs (no vanilla
    mesh copied); the pup textures are derived (per-face remap, then repainted) from this mod's
    UAM adult skins `capybara.png`, `capybara_albino.png` and `mario.png`; the pup sounds are
    derived (tempo/pitch/filter edits) from UAM's adult `ambient_1/2`, `hurt` and `death` oggs.
    They are covered by the Licence section below. Design notes: `../../_reference/capybara-uam/baby-tiny-takeover-2026-10-29/`.
  - **Mud overlays and sleep voice** (added 2026-10-29): the six mud-coat overlay PNGs
    (`textures/entity/mud/`) are hand-painted to sit on this mod's UAM adult and pup meshes/skins; the
    sleep oggs (snore, breath, yawn, sleep sigh, sleep murmur, wake grumble; second pass 2026-10-31) take their
    voiced parts from vowel frames of UAM's adult `ambient_1` recording (formant-preserving resynthesis) and
    add generated breath noise. The mud-bath `happy_1-4` oggs (2026-10-31) are built the same way from `ambient_1` vowel frames.
    Notes: `../../_reference/capybara-uam/mud-snooze-play-2026-10-29/`.

---

## Licence

Released under the **GNU Lesser General Public License v3 (LGPLv3)**; see `LICENSE` and `COPYING`.
Coda1552, the original Capybara author, gave written permission to release this port, on the
condition that the LGPLv3 is followed. This is a modified port: keep the credits above, and make the
source available wherever the jar is distributed.

---

## Provenance of this file

Original `CREDITS.md` was carried over byte-for-byte from the pre-migration working tree at
`temog-port/capybara_uam/CREDITS.md` (untracked in the monorepo git). The header, Rights &
Ownership Statement, and the entry template below are **unmodified**. Only the three
`*(fill in — …)*` placeholders in the Capybara (UAM) entry were completed, plus the added
notes, and the Licence section.

Filled 2026-08-31 during the temog-port monorepo → per-repo migration. The Capybara (UAM) entry was rewritten
2026-12-23, when the port was reworked against TeamDraco's original source.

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
