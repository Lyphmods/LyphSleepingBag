# Decisions

One entry per decision: date, title, what is decided, why, what was rejected. What is decided here does not change without Lyphmeno's explicit agreement. Decisions shared by all mods are in Lyphmods/handbook.

## 2026-12-09 — Fabric + NeoForge, Minecraft 26.3, Java 25
Shared Lyph rule (handbook, ENGINEERING.md): two loaders from the start, multiloader layout (Fabric Loom, ModDevGradle), without Architectury. Gradle configuration taken from LyphBackpack (the handbook's template/README.md), same pinned versions.
Version: 26.3, the latest available on both loaders; port to 26.4 as soon as NeoForge publishes it (PORTING.md).

## 2026-12-09 — Module layout
Same layout as LyphBackpack (its DECISIONS.md, 2026-12-08): `common/` compiled against vanilla Minecraft (NeoForm) and included in each loader's jar; `core` is a package checked by `CoreIsolationTest`; client split by package (`client/`).

## 2026-12-09 — Identifiers
Mod ID `lyph_sleepingbag`, package `io.github.lyphmods.sleepingbag` (BRAND.md: `lyph_<name>`, the name in one word as in the mod's name). Items `lyph_sleepingbag:<colour>_sleeping_bag`, modelled on beds (`minecraft:<colour>_bed`). Not to be changed after the first release.

## 2026-12-09 — Basic behaviour (Lyphmeno's request)
- A sleeping bag item in 16 colours, like beds.
- Same rules as a bed: at night or during a thunderstorm, no monster nearby, counts towards the percentage of sleeping players, skips the night, resets the phantom counter.
- **Never a respawn point**: no new point, no message, and the existing point is not touched.
- Nether, End and dimensions where beds explode: simple refusal, without explosion.
- On waking (morning, "Leave Bed", damage, disconnection), it rolls itself up: no block left on the ground. An unrolled bag without a sleeper (after a crash) disappears.
- Nobody else can lie down in a player's sleeping bag.
- A public and stable API for LyphBackpack (unroll and sleep with this sleeping bag, colour, rolling up), usable without a runtime dependency.
- Placeholder visuals; the design will come later (Lyphmeno and his partner).

## 2026-12-09 — Sleeping goes through the vanilla bed code
Since 26.x, the game has an `AbstractBedBlock` class and `ServerPlayer#startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)` receives the bed rule as a parameter (checked in the NeoForge 26.3.x patches and Fabric API 26.3's mixins). The unrolled block extends `AbstractBedBlock`, and we call `startSleepInBed` with a `BedRule` derived from the dimension's: "can sleep" taken as is, "can set spawn" forced to no, "explodes" forced to no.
Why: every bed rule (time, storm, monsters, ceiling, percentage, phantoms, statistics, advancements) stays exactly the game's, on both loaders, **without a mixin or a loader event**, and follows future versions. The loaders' events (Fabric's `EntitySleepEvents`, NeoForge's `CanPlayerSleepEvent`) still apply as for a bed, so other mods that change sleeping work with the sleeping bag too.
Rejected: rewriting the bed checks (divergence at every version); sleeping without a block (the game checks every tick that a bed exists at the sleeping position); forbidding the respawn point through the loaders' events (two implementations instead of one rule).

## 2026-12-09 — The item never leaves the inventory
The unrolled block is temporary and doesn't hold the item: it only keeps the colour (block state) and the owner's UUID. The item stays in the hand, the inventory or the backpack slot during sleep.
Why: no duplication or loss possible, whatever happens to the block (breaking, explosion, crash); nothing to "give back" on waking; LyphBackpack has nothing to handle for the sleeping bag to come back onto the backpack.
Rejected: storing the item in the block and giving it back on waking (loss cases on disconnection, crash, death, full inventory).

## 2026-12-09 — Lyphmeno's answers to the specification's questions
- **Use alone**: unrolled from the hand (right-click on the ground); the item never leaves the inventory (previous entry). Rejected: placing it like a permanent bed.
- **Recipe**: 3 wool of the same colour in a row. Dyeing like beds.
- **Breaking**: the unrolled bag is unbreakable by other players (except in creative); explosions and pistons always destroy it, which wakes the sleeper without dropping anything.

## 2026-12-09 — 26.3's straw bed rule
Minecraft 26.3 adds a straw bed, which has its own environment rule per dimension, `minecraft:gameplay/straw_bed_rule`: in the Overworld, sleeping when it is dark, **respawn point never**, destroyed when left; in the Nether and the End, no sleeping, without explosion (checked in the 26.3 data, misode/mcmeta repository). That is exactly the sleeping bag: `SleepingBagBlock` declares this rule (`getBedEnvironmentAttribute`) instead of building its own.
Why: no rule to maintain, no loader event, and a modpack that tunes the straw bed tunes the sleeping bag at the same time. Rolling up goes through the game's `destroyOnLeave`; the block entity catches it if a modpack's rule doesn't destroy on leaving.
Rejected: creating our own environment attribute (it would need values for every dimension, other mods' included).

## 2026-12-09 — Starting a server in CI
CI starts a dedicated server on each loader (`.github/smoke-server.sh`) and fails if the server doesn't reach "Done" or if its log reports an error concerning us. Why: compilation doesn't see registration errors, block state errors, or JSON recipe and tag errors; a cloud session cannot launch the game. Proposed to the handbook's template.

## 2026-12-09 — Shape of the public API (version 1)
A single class of static methods, `SleepingBags`, and an enum `SleepResult` (API.md). The refusal is already explained to the player by `trySleep`: the caller has no message to handle, hence an enum rather than a rich object. `MOD_ID` and `API_VERSION` are constants so the caller can check presence and version. The build produces an `api` jar (classes and sources of the `api` package only) that another mod compiles against as `compileOnly`.
Rejected: an interface obtained through a service registry (heavier, no gain while there is a single implementation); a `SleepResult` carrying the message (the caller doesn't need it).

## 2026-12-11 — Distribution of the API jar
Settled by the handbook (ENGINEERING.md, 2026-12-10): through the public Lyph Maven repository (`Lyphmods/maven`), published from CI, like LyphCore. Rejected: copying into `libs/`, a GitHub release, Modrinth's Maven.

## Open
- The mod's licence (provisionally "All Rights Reserved", like LyphBackpack).
