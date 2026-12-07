# EnchantFusion

**Version 1.0.0** · Minecraft 1.20.1 · Forge 47.x · by lazybones · MIT License

## About

EnchantFusion turns the vanilla anvil into an enchanting workshop. Enchanted books stop being "things you paste onto gear" and become materials themselves — copyable, dissectable, convertible, and fusible into something stronger.

The whole system follows one hard rule: **the left slot always holds the enchantment book, the right slot always holds the medium, and the output is always a new enchantment book.** No swords spawn out of nowhere, and mediums never turn into ingredients.

Most vanilla enchantments are gated behind random enchanting-table rolls or villager luck. This mod turns them into plannable chains: Fire Aspect + a powder snow bucket gives Frost Aspect; five status aspects merge into Rending Blade; eight potion blessings merge into Blessed Body. The higher the chain, the closer the result gets to "an entire enchantment family compressed into a single slot."

## Three core operations

### Copy

Enchantment book (left) + **Copy Medium** (right) → two identical books. Costs 30 levels, consumes 1 medium.

### Dissect

Enchanted equipment (left) + **Decompose Medium** (right) → every enchantment on the item is extracted into a single book. Costs 20 levels; the equipment is consumed.

### Book + book merge

Two enchanted books merge in the anvil. This is the mod's key change: **merging ignores enchantment incompatibility.** Without it, Sharpness, Smite and Bane of Arthropods could never share one book, and every fusion recipe downstream would be impossible.

Everything else follows vanilla:



* Same enchantment, same level → +1 level; different levels → keep the higher one

* Result never exceeds that enchantment's own max level

* Cost uses vanilla's rarity weight times level, and the accumulated repair penalty carries over

A "junk book" built from conflicting enchantments **cannot be applied to gear directly**: equipment plus a book with internal conflicts is rejected outright. Those books exist only to be fusion material.

## Grindstone splitting

Fusion compresses an entire family into one book, which creates a new problem: a book carrying several mutually exclusive enchantments can never be applied. The grindstone solves the way back out.

Put a multi-enchantment book in the **top slot** and leave the bottom slot empty. The output slot immediately offers a single-enchantment book containing one of them. Take it, and the remaining enchantments stay on the original book in the top slot; take again and the next one comes out, until the book is empty.

The order is exactly the order the book's tooltip lists, starting from the **bottom line** and working upward.

Single-enchantment books are not handled by this, and putting a book in the bottom slot falls back to vanilla merge and repair. Stripping a worn item also behaves normally.

Splitting grants **no experience** and costs no player levels.

## Conversion and fusion

Two shapes, identical format, different ingredient counts:



* **Conversion**: 1 source book + 1 medium → 1 new book

* **Fusion**: several source books merged into one combined book, then + 1 **Fusion Medium** → 1 new book

The medium always goes in the right slot — putting it on the left is rejected. It is consumed when the result is taken.

## Recipes

### 1. Empower (damage)



* **Ingredients**: Sharpness + Smite + Bane of Arthropods + Power + Impaling, merged into one book

* **Medium**: Fusion Medium

* **Result**: Empower, up to level V

* **Applies to**: swords and tridents

* **Effect**: +10% attack damage per level (+50% at V)

Empower is incompatible with the five vanilla ingredients, but stacks freely with the rest of the mod.

### 2. Melee status aspects

All start from a **Fire Aspect** book. Max level II, applies a status effect on hit.



* **Powder snow bucket → Frost Aspect**: 240 frozen ticks per level (about 6 seconds of freeze buildup, roughly 2.5 seconds fully frozen)

* **Potion of Poison → Poison Aspect**: poison for 3 seconds per level

* **Potion of Weakness → Weakness Aspect**: weakness for 3 seconds per level

* **Potion of Slowness → Slowness Aspect**: slowness for 3 seconds per level

### 3. Rending Blade



* **Ingredients**: Fire Aspect + Sweeping Edge + Frost, Poison, Weakness and Slowness Aspect, six books merged into one

* **Medium**: Fusion Medium

* **Result**: Rending Blade, up to level II

On hit, a shockwave bursts around the target. Everything caught in it takes splash damage and all five statuses.



* **Level I**: 1 block radius, 50% of the hit's damage, 80 ticks of status

* **Level II**: 1.75 block radius, 100% damage, 160 ticks of status

### 4. Edges

Any **aspect book** plus **any sword**. The sword is consumed as the medium, and the output is a book. Level carries over, capped at II.



* **Fire Aspect → Fire Edge**: +20% damage per level while the target is burning

* **Frost Aspect → Frost Edge**: +20% damage per level while the target is frozen

* **Poison Aspect → Poison Edge**: +20% damage per level while the target is poisoned

* **Weakness Aspect → Weakness Edge**: +20% damage per level while the target is weakened

* **Slowness Aspect → Slowness Edge**: +20% damage per level while the target is slowed

### 5. Weakening Edge

Five edge books + Fusion Medium → Weakening Edge, up to level III.

For every debuff stack on the target (burning and frozen included), +8% damage per level, capped at +150%. It folds the entire edge line into one book and rewards stacking statuses.

### 6. The Sharpness trio

All start from a **Sharpness** book.



* **Potion of Healing (including strong) → Lifesteal**, max V: heal 10% of actual damage dealt per level

* **Potion of Regeneration (including long or strong) → Overheal**, max III: 10% of damage becomes healing, overflow becomes absorption, capped at 10% max health per level

* **Bottle o' Enchanting → Experience Power**, max V: +1% damage per level per experience level, capped at +100%

### 7. Magic Protection

Protection book + Potion of Harming (including strong) → Magic Protection, up to level IV.

Cuts magic damage by 8% per level (32% at IV), capped at 80%. It keys off the witch-resistant damage tag plus specific types such as warden sonic boom, dragon breath, fireballs and wither skulls.

### 8. Potion blessings

All start from a **Curse of Binding** book, trading a curse for a blessing. Each blessing goes up to level III.



* **Potion of Strength → Strength Blessing**

* **Potion of Swiftness → Swiftness Blessing**

* **Potion of Regeneration → Regeneration Blessing**

* **Potion of Fire Resistance → Fire Resistance Blessing**

* **Potion of Water Breathing → Water Breathing Blessing**

* **Potion of Night Vision → Night Vision Blessing**

* **Potion of Leaping → Leaping Blessing**

* **Potion of Slow Falling → Slow Falling Blessing**

While worn on armor, each one grants an **infinite-duration potion effect**; the enchantment level sets the effect strength. It refreshes every 20 ticks, so swapping armor or being overwritten by a temporary potion recovers on its own.

The eight blessings are mutually compatible, and also compatible with Magic Protection and Blessed Body, so one piece of armor can carry several of them. When multiple armor pieces provide the same effect, the highest strength wins; they do not stack into a higher tier.

### 9. Blessed Body, Blessing Power, Blessing Shot



* **8 blessings + Fusion Medium → Blessed Body**, max III: grants all 8 permanent potion effects at once, strength equal to the level

* **Blessed Body book + any sword → Blessing Power**, max V: +5% damage per level per active positive effect, capped at +150%

* **Blessed Body book + any bow → Blessing Shot**, max V: same scaling, applied to arrow damage

### 10. Arrow aspects

All start from a **Flame** book, max level II.



* **Powder snow bucket → Frost Arrow**: applies freeze on hit

* **Potion of Poison → Venom Arrow**: applies poison on hit

* **Potion of Weakness → Weakness Arrow**: applies weakness on hit

* **Potion of Slowness → Slowing Arrow**: applies slowness on hit

The bow's enchantment levels are stamped onto the arrow the moment it leaves the string, so switching weapons mid-flight never loses the effect.

### 11. Fractured Arrow

Flame plus Frost, Venom, Weakness and Slowing Arrow (five books merged) plus Fusion Medium → Fractured Arrow, up to level II.

It splashes around the impact point with the same profile as Rending Blade: level I is a 1 block radius at half damage, level II is 1.75 blocks at full damage, and everything inside takes all five statuses (80 and 160 ticks).

### 12. Shots

Any **arrow aspect book** plus **any sword**, capped at II.



* **Flame Shot**: +20% arrow damage per level while the target is burning

* **Frost Shot**: +20% arrow damage per level while the target is frozen

* **Venom Shot**: +20% arrow damage per level while the target is poisoned

* **Weakening Shot**: +20% arrow damage per level while the target is weakened

* **Hindering Shot**: +20% arrow damage per level while the target is slowed

### 13. Weakening Arrow

Five shot books + Fusion Medium → Weakening Arrow, up to level III. Same profile as Weakening Edge: +8% per debuff stack per level, capped at +150%.

### 14. Thorns family

All start from a vanilla **Thorns** book, max level III. When hit, they return a status to the **melee attacker**.



* **Flint and steel → Fire Thorns**: attacker burns for 4 seconds per level

* **Powder snow bucket → Frost Thorns**: 240 frozen ticks per level

* **Potion of Poison → Venom Thorns**: poison for 3 seconds per level

* **Potion of Weakness → Weakening Thorns**: weakness for 3 seconds per level

* **Potion of Slowness → Hindering Thorns**: slowness for 3 seconds per level

Two finished enchantments:



* **Fractured Armor** (5 thorns books + Fusion Medium, max II): when hit in melee, bursts around you — 1 or 1.75 block radius, 50% or 100% damage, all five statuses at 80 or 160 ticks

* **Reflective Armor** (Thorns book + cactus, max III): reflects damage back to its living source at 20% per level (60% at III); melee, arrows, thrown tridents, fireballs and explosions all qualify, while fall, hunger, void and other sourceless damage cannot be reflected

The five thorns enchantments are mutually incompatible, and all of them conflict with Fractured Armor, Reflective Armor and vanilla Thorns. They are replacements for vanilla Thorns, not add-ons.

### 15. Poseidon's Wrath (trident)



* **Ingredients**: Loyalty + Channeling + Riptide + Impaling, merged into one book

* **Medium**: Fusion Medium

* **Result**: Poseidon's Wrath, up to level III

Effects:



* **Impaling**: +2.5 damage per level against water mobs, for both melee and thrown attacks

* **Channeling**: on a thrown hit, if it is thundering and the impact point can see the sky, a lightning bolt strikes there, credited to the thrower

Poseidon's Wrath only absorbs Channeling and Impaling. **Loyalty and Riptide are not reproduced**, because their behavior is hard-coded into the projectile and right-click logic, so it stays compatible with both and you can paste them back on afterward. It only conflicts with Channeling and Impaling, which would be redundant.

## Items



* **Fusion Medium**: required medium for all fusion recipes

* **Copy Medium**: duplicates an enchanted book

* **Decompose Medium**: extracts enchantments from equipment

* **Stardust, Star Gravel, Starstone, Meteorite, Star River**: right-click for 1, 5, 20, 50 and 100 experience levels respectively

The star items only grant experience and take part in no enchantment conversion.

## Compatibility and limits



* Requires **Minecraft 1.20.1 and Forge 47.x**. Pure Forge, no dependencies.

* Every recipe runs in the anvil UI; both client and server need the mod.

* A combined book used for fusion must match the recipe's ingredient list **exactly** — one extra or one missing enchantment and it will not fire.

* Impaling is also one of Empower's ingredients, so a single Impaling book plus Fusion Medium still produces Empower. Poseidon's Wrath requires all four books merged first.

* Vanilla enchanted books work as usual; the mod only adds conversion routes on top and leaves the enchanting table and trading untouched.

## Installation



1. Install Minecraft Forge 1.20.1 (47.x).

2. Drop `enchantfusion-1.0.0.jar` into the `.minecraft/mods` folder.

3. Launch the game and try any recipe in an anvil.

## License

MIT License.