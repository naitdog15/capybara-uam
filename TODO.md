# TODO — UAM's Capybaras Reborn

Split from the monorepo TODO_TREE.md on 2026-08-31 — master copy preserved at ../../_reference/docs/TODO_TREE.md

## Done

- [x] TODO[FX-24](capybaras): Implement Capybara's.
- [x] TODO[FX-24a](capybaras): Mob riding, improve dramatically. 2026-10-01: implemented (compiles, NOT yet tested in-game). Pending: live test; vanilla bat wing-flap still animates while riding (ageInTicks-driven model, needs a mixin/render hook).

## Open

- [ ] **Update the other mods for the new mod ID** (`capybara_uam` -> `uam_capybaras`, renamed 2026-12-23). On hold: do these together, at release.
  - Remnant Stars: `data/remnantstars/recipes/starwell/cp_summon_capybara.json` (lines 8, 14, 44) and
    `data/remnantstars/remnantstars_skill_nodes/beasts/cp_summon_capybara.json` (line 9). Until then the summoning ritual and skill node do not work.
  - The Dunes: move `data/capybara_uam/tags/blocks/mud_bath_spots.json` to `data/uam_capybaras/tags/blocks/`, and update
    `gametest/terrain/MonsoonMudBedChecks.java` (lines 54, 497, 499). Until then capybaras do not bathe in silt mud.
  - Building Bridges: done in its 1.3.2 working tree. Release it together with this mod; 1.3.1 only knows the old ID.
  - Packs and `_dev-env/mods`: remove `capybara_uam-1.2.0.jar` when adding `uam_capybaras-1.2.0.jar`. Never keep both.
