# Roadmap

Each step ends with CI green on both loaders and an in-game check by Lyphmeno (IN_GAME_TESTING.md). Expected behaviour: [SPEC.md](SPEC.md).

## Current step: 0. Setup
- [x] Starter docs and specification
- [x] Multiloader repository (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3, CI green on both loaders
- [x] Answers to the specification's open questions
- [ ] In-game check: the mod loads on both loaders

## Next steps
1. ✅ coded, CI green (2026-12-09), to check in game — **The item**: registration shared by both loaders (`platform`), 16 items, placeholder textures, recipe and dyeing, creative tabs, translations (English, French).
2. ✅ coded, CI green and server started on both loaders (2026-12-09), to check in game — **Sleeping**: unrolled block (`AbstractBedBlock`) and its block entity, placing from the hand with the refusals of §6, sleeping through `startSleepInBed` with the `BedRule` without a respawn point, refused without explosion outside the Overworld, rolled up on the next tick, orphan cleanup, owner only. Pure rules in `core` with tests; server GameTests if time allows.
3. ✅ coded and CI green (2026-12-09); tested in game with LyphBackpack at its step 5 — **Public API**: `SleepingBags` (SPEC.md §11), integration docs for LyphBackpack. Distribution of the API jar: through the Lyph Maven repository (handbook, 2026-12-10); publishing from CI still to do.
4. **Final visuals** (design by Lyphmeno and his partner).

## Technical debt
- No recipe unlock advancements (`advancement/recipes/...`): the recipe book only shows the recipes once made. To add with data generation.
