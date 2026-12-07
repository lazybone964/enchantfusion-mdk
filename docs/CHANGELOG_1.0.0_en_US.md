# Changelog · EnchantFusion

## 1.0.0

**Release date** 2026-11-29

**Minecraft** 1.20.1 · **Forge** 47.x

**File** `enchantfusion-1.0.0.jar`

First stable release. This version ships the entire anvil conversion / fusion system at once: 46 custom enchantments, 3 mediums, 5 experience items and 33 data-driven recipes.



***

### Added — Anvil system



* **Copy**: enchanted book + Copy Medium → two identical books (30 levels)

* **Dissect**: enchanted equipment + Decompose Medium → all of its enchantments extracted into a single book (20 levels)

* **Book + book merge**: **ignores enchantment incompatibility**; same level → +1, otherwise keep the higher, never past the enchantment's max level; cost follows vanilla rarity weights and carries the repair penalty

* **Junk-book block**: equipment + a book containing internally conflicting enchantments is rejected outright; those books exist only as fusion material

* **Conversion / fusion**: left slot holds the book, right slot holds the medium, output is always a new book; the medium may only sit on the right and is consumed by 1 when the result is taken

### Added — Grindstone splitting



* **Splitting**: a multi-enchantment book in the top slot with an empty bottom slot offers a single-enchantment book in the output slot; take one and the remaining enchantments stay on the original book, repeat until the book is empty

* **Order**: matches the book's tooltip, starting from the bottom line and working upward

* **Boundaries**: single-enchantment books are untouched; a book in the bottom slot still falls back to vanilla merge and repair; stripping equipment is unaffected

* **Experience**: splitting yields no experience and costs no levels

### Added — Enchantments (46)

**Damage**



* Empower (V): five damage enchantments + Fusion Medium

**Melee status aspects (II)**



* Frost / Poison / Weakness / Slowness Aspect: Fire Aspect + powder snow bucket / poison / weakness / slowness potion

**Melee fusion results**



* Rending Blade (II): Fire Aspect + Sweeping Edge + four aspects; splash burst applying all five statuses

* Fire / Frost / Poison / Weakness / Slowness Edge (II): aspect book + any sword; +20% per level while the target carries the matching status

* Weakening Edge (III): five edges + Fusion Medium; +8% per debuff stack per level, capped at +150%

**Sharpness derivatives**



* Lifesteal (V): Potion of Healing; heal 10% of actual damage per level

* Overheal (III): Potion of Regeneration; overflow healing becomes absorption, capped at 10% max health per level

* Experience Power (V): Bottle o' Enchanting; +1% damage per level per experience level, capped at +100%

**Armor defense**



* Magic Protection (IV): Protection book + Potion of Harming; 8% magic damage reduction per level, capped at 80%

**Potion blessings (III, permanent while worn)**



* Strength / Swiftness / Regeneration / Fire Resistance / Water Breathing / Night Vision / Leaping / Slow Falling: Curse of Binding book + the matching potion

* Blessed Body (III): eight blessings + Fusion Medium; grants the whole set at once

* Blessing Power (V): Blessed Body book + any sword; +5% per active positive effect per level, capped at +150%

* Blessing Shot (V): Blessed Body book + any bow; same, applied to arrow damage

**Bow line**



* Frost / Venom / Weakness / Slowing Arrow (II): Flame book + medium

* Fractured Arrow (II): Flame + four arrows + Fusion Medium; splash at impact with all five statuses

* Flame / Frost / Venom / Weakening / Hindering Shot (II): arrow book + any sword

* Weakening Arrow (III): five shots + Fusion Medium; +8% per debuff stack per level, capped at +150%

**Armor retaliation (thorns family)**



* Fire / Frost / Venom / Weakening / Hindering Thorns (III): vanilla Thorns book + flint and steel / powder snow bucket / three potions; returns the status to the melee attacker

* Fractured Armor (II): five thorns + Fusion Medium; on a melee hit, bursts around you and applies all five statuses

* Reflective Armor (III): Thorns book + cactus; reflects received damage back to its living source at 20% per level — melee, arrows, thrown tridents, fireballs and explosions included; sourceless damage cannot be reflected

**Trident**



* Poseidon's Wrath (III): Loyalty + Channeling + Riptide + Impaling + Fusion Medium; absorbs Impaling (+2.5 per level against water mobs) and Channeling (lightning on a thrown hit during a thunderstorm); Loyalty and Riptide are not reproduced, so it stays compatible with both and only conflicts with Channeling and Impaling

### Added — Items



* **Fusion Medium**: required for every fusion recipe

* **Copy Medium**: duplicates an enchanted book

* **Decompose Medium**: extracts enchantments from equipment

* **Stardust, Star Gravel, Starstone, Meteorite, Star River**: right-click for 1, 5, 20, 50 and 100 experience levels respectively

### Added — Data and localization



* 33 JSON fusion recipes supporting `level_mode` (FIXED / MAX\_INPUT), `cost_per_level` and `catalyst_variant` (potion subtype matching with automatic `long_` / `strong_` normalization)

* Full English and Chinese localization, including the "Enchant Fusion" creative tab



***

### Notes



* Arrows stamp the bow's enchantment levels onto themselves the moment they leave the string, so switching weapons mid-flight never loses the effect

* Reflective Armor's reflected amount is based on damage actually taken after armor reduction

* The thorns family replaces vanilla Thorns and conflicts with it

* The crossbow line (Piercing + Multishot + Quick Charge → rapid fire) is not part of this release



***

### Installation

Forge 1.20.1 (47.x) + drop `enchantfusion-1.0.0.jar` into the `mods` folder.