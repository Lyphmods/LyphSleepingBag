# In-game testing

What Lyphmeno must check himself, one section per feature, **on both loaders**: `./gradlew :fabric:runClient` and `./gradlew :neoforge:runClient`.

## Setup (2026-12-09)
- The game starts on each loader, and LyphSleepingBag shows up in the mod list (Mod Menu on Fabric if installed, "Mods" button on NeoForge).
- The log contains the line `LyphSleepingBag loaded`.

## Step 1 — The item (2026-12-09)
- "Colored Blocks" and "Functional Blocks" creative tabs: the 16 sleeping bags right after the pink bed, in the order of the beds.
- Each bag has its colour (placeholder texture: a tinted roll with two leather straps), and its name in English and French ("Red Sleeping Bag", "Sac de couchage rouge").
- Stack of 1.
- Crafting table: 3 wool of the same colour in a row (any row) → 1 bag of that colour. 2 wool still give carpets.
- Crafting table: a bag + a dye of another colour → the bag of the dye's colour.
- Known limit: the recipes only show in the recipe book after being crafted once (no unlocking yet, ROADMAP "Technical debt").

## Step 2 — Sleeping (2026-12-09)
Test world in survival, at night (`/time set night`). To do on both loaders; most points can be seen alone, those marked **(2 players)** need a second client (`./gradlew :fabric:runClient` twice, or a friend on the `runServer` server).

**Sleeping**
- Bag in hand, right-click on the top of a block: the bag unrolls in front of you (foot on the targeted block, head in the direction you are looking, white pillow at the head) and you lie down. The item stays in your hand.
- The night passes; in the morning the bag is gone, nothing on the ground, the item still in hand.
- **Respawn point**: first sleep in a real bed, then go far away and sleep in the bag; no "Respawn point set" message; `/kill` → you respawn at the bed. Without a bed: respawn at the world spawn.
- "Leave Bed" button: the bag disappears at once.
- Get hit during sleep (zombie, or `/damage @s 1`): you wake up, the bag disappears.
- Death during sleep (`/kill`): the sleeping bag drops with the inventory, the block disappears, nothing duplicated.
- Disconnect during sleep, then reconnect: no bag on the ground, the item still there.

**Refusals (message at the top of the action bar)**
- In the day: "You can sleep only at night or during thunderstorms". During a daytime thunderstorm (`/weather thunder`): you sleep.
- Monster nearby: the vanilla monster message.
- In the Nether and the End: "You cannot sleep here", **no explosion**.
- In water or placing on a water block: "You cannot sleep in water".
- Wall or block in front of you where the head goes: "There is not enough room here". Tall grass or thin snow: replaced, you sleep.
- Edge of the void, half slab or fence under one of the two blocks: "You need flat ground".
- Jumping, in a boat, with elytra: "You need to stand on the ground".
- One-block-high space under a low ceiling: the vanilla message "This bed is obstructed".

**The world around**
- **(2 players)** The second player clicks the unrolled bag: "This bed is occupied". They try to break it in survival: impossible. In creative: it breaks, the sleeper wakes up, nothing drops.
- **(2 players)** Both players sleep in their bags, or one in a bed and the other in a bag: the night passes (default percentage 100%).
- TNT next to the bag during sleep (`/summon tnt`, in creative to place it): the bag disappears, the sleeper wakes up, nothing drops.
- Water poured next to the bag: it is washed away, the sleeper wakes up.
- Phantoms: stay awake 3 nights (`/time add 72000` repeated), sleep one night in the bag, then no more phantoms the next night.

**Known limits**
- Placeholder visuals: a flat wool mattress of the colour, with a white pillow.
- The statistic counted is the one the game gives this type of bed by default (to see in the statistics: which one).

## Step 3 — Public API (2026-12-09)
Nothing visible alone: it is tested with LyphBackpack at its step 5 ("sleep" key from the backpack, roll hidden during sleep, rolling up if the backpack is taken off). The rules applied are those of step 2.
