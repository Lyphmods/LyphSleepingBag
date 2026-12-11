# LyphSleepingBag specification

What the mod does, from the player's point of view, and what happens in edge cases. Choices marked **(proposed)** are waiting for Lyphmeno's validation (questions at the bottom of the page); the rest is decided (DECISIONS.md).

_Last updated: 2026-12-09._

## 1. Items and block

| Element | Form | Role |
|---|---|---|
| Sleeping bag | 16 items, one per colour (`lyph_sleepingbag:<colour>_sleeping_bag`), stack of 1 like a bed | What the player owns and carries |
| Unrolled sleeping bag | A **temporary** two-block block (foot and head, like a bed), colour in the block state | Exists only while its owner sleeps in it |

- The unrolled block has **no item**: it can't be obtained, placed by hand, or picked with the creative pick block (middle click → nothing).
- The unrolled block **doesn't hold the item**: the item stays where it was (hand, inventory, backpack slot) during the whole sleep. The block therefore **never drops anything**, however it disappears. That is what makes duplication and loss impossible (DECISIONS.md).
- Low and flat (proposed height: 2/16 of a block), the player lies lower than in a bed.
- Statistic: the one the game gives an `AbstractBedBlock` by default (for now). A statistic of its own, "Nights spent in a sleeping bag", like 26.3's straw bed has its own, remains possible later.
- Placeholder visuals: plain colour of the matching wool, until the design (the handbook's STYLE.md).
- Creative tab: "Colored Blocks" next to the beds **(proposed)**, and "Functional".

## 2. Used alone, without a backpack
Sleeping bag in hand, **right-click on the top of a block**:
1. the bag unrolls: the foot on the block above the targeted one, the head in the direction the player is looking;
2. the player lies down at once;
3. on waking, the block disappears; **the item never left the hand**, so there is nothing to "give back".

If a condition isn't met (§3, §6), nothing unrolls and the player sees the vanilla bed message (or ours, §6). Sneak + right-click on a block with an interaction (chest, door…): the block's interaction comes first, as for any item.

Rejected (Lyphmeno, 2026-12-09): placing the bag like a permanent bed then clicking on it. We would then have to handle a block placed in the world (breaking, explosion, theft by another player), which the "never a block left on the ground" rule is precisely meant to avoid.

## 3. Sleeping rules: those of the bed
Sleeping goes through the **vanilla bed code** (`ServerPlayer#startSleepInBed`), so these rules are exactly those of the bed, including their messages and their future changes:
- **at night or during a thunderstorm** only ("You can sleep only at night or during thunderstorms");
- **no monster nearby** (same area as the bed);
- counts towards the **percentage of sleeping players** (`playersSleepingPercentage`);
- **skips the night** (and the storm) when enough players sleep;
- resets the **phantom counter** (statistic "time since last rest");
- vanilla sleeping statistics and advancements: counted as for a bed.

The only difference with a bed: the sleeping bag follows 26.3's **straw bed rule** (`minecraft:gameplay/straw_bed_rule`), not the bed's. In the base game, it is identical for sleeping ("when it is dark") but **never sets the respawn point** (§4). A modpack can tune it per dimension (DECISIONS.md).

## 4. Respawn point: never
Sleeping in a sleeping bag creates no point, shows no message ("Respawn point set"), and **doesn't touch** the existing point (bed, respawn anchor, or none). That is what the vanilla straw bed rule says (`can_set_spawn: never`) in the game's three dimensions.

## 5. Dimensions
- You can only sleep where **the dimension's straw bed rule** allows sleeping (the game's environment attribute).
- **Nether, End, and any dimension where beds explode**: simple refusal, **without explosion**. Message: "You can't sleep here" (ours, translated), in the action bar.
- Another mod's dimension: its straw bed rule applies, without explosion.

## 6. Where it can be unrolled
Refused, with a message in the action bar, if:
- **Not enough room**: both blocks (foot and head) must be empty or replaceable (tall grass, flowers, thin snow…). What is replaced is lost, as when placing a bed. "Not enough room here".
- **No floor**: both blocks must rest on the top of a full block. "Needs flat ground".
- **Water, lava, any fluid** in one of the two blocks (including a waterlogged block): refused. No waterlogged sleeping bag. "You can't sleep in water".
- **Ceiling**: the same check as the vanilla bed (no suffocation above).
- **The player is not on the ground**: in the air, swimming, gliding with elytra, or on a mount/vehicle → refused. "You must be on the ground".
- **Already lying down** (in a bed or another sleeping bag): nothing happens.

## 7. Waking and rolling up
The block disappears **as soon as** its owner wakes up (like the straw bed, which is destroyed when it is left), and at the latest on the next tick, whatever the cause:
- **morning** (night skipped);
- **"Leave Bed"** button;
- **damage** (the game wakes a hurt sleeper);
- **death** during sleep (items drop as usual, sleeping bag included; the block disappears without leaving anything);
- **disconnection**;
- **teleport** or dimension change (command, another mod);
- any other mod that wakes the player.

**Orphan block** (server crash, chunk unloaded during sleep, a mod moving the block): each unrolled block checks every tick that its owner is online, sleeping, and sleeping **at this spot**; otherwise it disappears. On restart after a crash, it disappears as soon as its chunk is loaded.

## 8. Multiplayer
- **Nobody else can lie down in it**: another player's right-click on an unrolled sleeping bag → nothing (proposed message: "This sleeping bag is occupied", like an occupied bed).
- Two players can sleep side by side, each in their own, on different blocks.
- The owner is identified by their UUID, saved in the block; the block knows nothing else about them.
- Every rule is applied by the server. A client without the mod cannot join (registered content).

## 9. The unrolled bag and the world
The block only lives during sleep, but another player or the world can touch it:
- **Unbreakable by other players** (Lyphmeno, 2026-12-09) in survival and adventure, to protect sleep against pranks. A player in creative can break it (cleanup by an administrator): the sleeper wakes up, nothing drops.
- **Explosion**: the block is destroyed, the sleeper wakes up, nothing drops.
- **Piston**: the block is destroyed (like a bed), same effect.
- **Water or lava flowing onto it**: washed away (tag `minecraft:washed_away_by_fluids`, like the straw bed), same effect. Not flammable.
- **Hoppers, comparators, redstone**: no effect.
- Never counts as a bed for villagers (no point of interest), and is not in the `#minecraft:beds` tag.

## 10. Colours and recipes
- 16 colours, those of wool and beds.
- **Recipe** (Lyphmeno, 2026-12-09): **3 wool of the same colour in a row** → 1 sleeping bag of that colour. No vanilla conflict (the carpet takes 2 wool, the bed 3 wool above 3 planks).
- **Dyeing**: sleeping bag of another colour + dye → bag of that colour (shapeless), exactly like beds (the name given at the anvil is lost, as for a bed).
- Item tag `lyph_sleepingbag:sleeping_bags`: the 16 bags (filter of LyphBackpack's slot, modpacks).

## 11. Public API (for LyphBackpack)
Package `io.github.lyphmods.sleepingbag.api`, **stable**: any mod uses it without depending on LyphSleepingBag at runtime, by first checking that the mod is loaded (`FabricLoader.isModLoaded` / `ModList.isLoaded("lyph_sleepingbag")`) and then calling the API only from a class loaded at that moment (`compat/`).

What LyphBackpack expects (its SPEC.md §5: dedicated slot, rendering on the backpack, key to sleep that delegates, rolling back up onto the backpack) and what the API offers:

| Need | API (version 1) |
|---|---|
| Know whether an item is a sleeping bag (filter of the dedicated slot) | `SleepingBags.isSleepingBag(ItemStack)` |
| Know its colour (rendering on the backpack) | `SleepingBags.color(ItemStack) → Optional<DyeColor>` |
| Unroll and sleep here with this sleeping bag (key) | `SleepingBags.trySleep(ServerPlayer, ItemStack) → SleepResult` |
| Know whether a player sleeps in a sleeping bag (hide the roll on the backpack during sleep), server-side **and client-side** | `SleepingBags.isInSleepingBag(Player)` |
| Roll up, wake the player (if the backpack is taken off, for instance) | `SleepingBags.rollUp(ServerPlayer)` |

- `trySleep` applies **all** the rules of §3 to §6: the foot on the block at the player's feet, the head in the direction they are looking. The item stays where the caller keeps it (the backpack slot); the sleeping bag "comes back onto the backpack" on waking without LyphBackpack having anything to do.
- `SleepResult`: `ASLEEP`, `ALREADY_SLEEPING`, `NOT_A_SLEEPING_BAG` or `REFUSED`. When refused, `trySleep` has already shown the reason to the player.
- `rollUp` doesn't touch a player sleeping in a real bed.
- `isInSleepingBag` on the client reads the player's sleeping position (synced by the game) and the block there: no extra networking.
- Only common Minecraft types and API types are exposed (`ItemStack`, `ServerPlayer`, `Player`, `DyeColor`). A public signature doesn't change without a major version (CLAUDE.md).
- Integration (API jar, call without runtime dependency): [API.md](API.md).

## 12. Out of scope (for now)
Optional respawn point (game rule), healing or effects during sleep, a sleeping bag for two, sleeping in the day (nap): none of this without an explicit decision.

## Open questions (Lyphmeno)
Answered on 2026-12-09 (DECISIONS.md): use alone, recipe, breaking by others. Remaining:
1. The mod's licence.
