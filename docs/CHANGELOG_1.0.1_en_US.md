# Changelog · EnchantFusion

## 1.0.1

**Release date** 2026-12-08

**Minecraft** 1.20.1 · **Forge** 47.x

**File** `enchantfusion-1.0.1.jar`

Two additions: the grindstone now splits a multi-enchantment book into single-enchantment books, and a new survival line of 13 convenience enchantments joins the fusion table. Nothing from 1.0.0 was removed or rebalanced.



***

### Added — Grindstone splitting



* **Splitting**: put a multi-enchantment book in the top slot and leave the bottom slot empty; the output offers a single-enchantment book. Take it and the remaining enchantments stay on the original book. Repeat until the book is empty.

* **Order**: follows the book's tooltip, taking the bottom line first and working upward

* **Cost**: no experience and no levels; the original book is never destroyed, only shortened

* **Boundaries**: single-enchantment books produce nothing; equipment stripping still works as before; a book placed in the bottom slot still falls back to vanilla merge and repair

### Added — Convenience enchantments (13)

**Mining and gathering**



* **Timber (III)**: Efficiency book + any axe. Felling one log takes every connected log of the same type with it — up to 32 / 64 / 128 blocks per level, counting the one you broke.

* **Vein Mining (III)**: Efficiency book + any pickaxe. Breaking one ore takes the whole vein — same-type ores in the full 3×3×3 neighbourhood, up to 32 / 64 / 128 blocks per level. Sneak to disable it.

**Farming**



* **Ripen (III)**: Curse of Binding book + Bone Meal. Right-click a crop with a hoe to push its growth forward, roughly one bone meal per level. Also works on sugar cane, cactus and sweet berry bushes.

* **Harvest (I)**: Curse of Binding book + Shears. Right-click a mature crop with a hoe to harvest it and leave a freshly planted crop in its place.

* **Chain Harvest (III)**: Harvest book + Pumpkin. Left-click a mature crop to harvest a 3×3 / 5×5 / 7×7 area around it, replanting as it goes.

* **Satiety (III)**: Curse of Binding book + Bread. While worn, restores hunger automatically once it drops below 6 / 10 / 14, one point every 3 / 2 / 1 seconds.

**Shears**



* **Quick Shear (III)**: Efficiency book + Shears. Breaks leaves, wool, cobwebs, bee nests, beehives and vines 2× / 3× / 4× faster.

* **Wool Bounty (III)**: Fortune book + Shears. Shearing a sheep drops an extra 0–3 wool of the same colour, rolled exactly like Fortune on ores.

**Mobility**



* **Prone (III)**: Swift Sneak book + any wool block. While sneaking, movement speed rises by 83% / 150% / 233% — crouch-tunnelling at walking pace.

**Combat**



* **Beheading (III)**: Looting book + any axe. Kills have a 15% / 30% / 45% chance to drop the mob's head, but only for mobs that have one: players, zombies, skeletons, wither skeletons, creepers, piglins, the Ender Dragon and the rest of the vanilla head list.

**Fishing**



* **Bountiful Catch (III)**: Fortune book + any fishing rod. Every catch comes up 0–3 extra times, rolled on the same formula as Fortune on ores.

* **Clear Water (III)**: Curse of Vanishing book + Lily Pad. Junk catches are replaced by a fish 34% / 67% / 100% of the time, weighted towards cod.

* **Durable Angler (III)**: Mending book + String. Restores rod durability each time something is caught: level I exactly cancels the wear, higher levels repair the rod over time.



***

### Notes



* Every convenience enchantment is crafted at the anvil from a vanilla enchanted book plus a mundane item on the right; the item on the right is consumed when you take the result

* Timber only chains when leaves are within 6 blocks, so player-built log cabins are safe; Vein Mining only touches blocks in the `forge:ores` tag, so ore blocks used as building material are safe too, and sneaking turns it off

* Both chain enchantments stop when the tool would run out of durability, so a nearly broken axe will not eat your whole forest

* Ripen and Harvest are bound to the hoe and share the same right-click, but they never fire on the same block: Ripen only touches immature crops, Harvest only mature ones

* Bountiful Catch duplicates the catch as-is, including NBT — an enchanted book fished up comes up twice, an enchanted bow comes up twice

* Durable Angler cannot offset the durability lost on an empty cast; there is no event for a reel-in that catches nothing

* Clear Water and Luck of the Sea do not conflict — Luck of the Sea raises the odds of drawing treasure, Clear Water recycles junk after the draw



***

### Installation

Forge 1.20.1 (47.x) + drop `enchantfusion-1.0.1.jar` into the `mods` folder.