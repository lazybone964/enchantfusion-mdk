# Changelog · EnchantFusion

## 1.0.3

**Release date** 2026-12-08

**Minecraft** 1.20.1 · **Forge** 47.x

**File** `enchantfusion-1.0.3.jar`

Two additions: every enchantment in the mod now ships a description that the Enchantment Descriptions mod can display, and the shield gets its own enchantment line built from the mod's existing thorns and reflect families. Nothing from 1.0.2 was removed or rebalanced.



***

### Added — Enchantment Descriptions support

* **All 67 enchantments covered**: each one has a description entry in both English and Chinese, using the standard `enchantment.enchantfusion.<id>.desc` key

* **What players see**: with the Enchantment Descriptions mod installed, hovering an enchanted book or a piece of gear shows what the enchantment actually does — numbers included, not just the name

* **Soft dependency, no code coupling**: the mod only writes language keys. Nothing links against Enchantment Descriptions, it is not required to launch, and the lines simply do not appear when it is absent

* **Written from the real values**: percentages, durations, radii and caps in the text match what the code does, so a rebalance means one more line to edit, not a description that quietly lies

### Added — Shield enchantments

Eight enchantments, grouped into the three families the shield was missing. All of them are made at the anvil from a single-enchantment book plus **any shield**; the shield is consumed as the catalyst and the output is a new enchanted book.

* **Thorn shields (five)** — the armour thorns family moved onto the shield, one per element: Flame, Frost, Venom, Weakening and Lingering Thorn Shield. A successful block applies that effect to whoever hit you, scaled by level (fire 4 s per level, freeze 12 s per level, the rest 3 s per level)

* **Reflective Shield** — the shield counterpart of Reflective Armor. A successful block bounces 20% × level of the blocked damage back at the source. Arrows, fireballs and explosions are reflected too, since the source is whoever fired them; the reflected hit cannot itself be reflected

* **Fractured Shield** — the shield counterpart of Fractured Armor, and the fused form of the five thorn shields. A successful block bursts outward from you: nearby enemies take half the blocked damage (the full amount at level II) and are hit with burning, freezing, poison, weakness and slowness at once

* **Bulwark** — a successful block has a 50% / 75% / 100% chance of costing no shield durability. It changes durability only, never damage, so it stacks with everything above

* **Mutually exclusive within the line**: the five thorn shields, Reflective Shield and Fractured Shield cannot be combined with each other or with vanilla Thorns. Bulwark is the exception and coexists with all of them

* **In JEI**: seven new anvil conversion entries, one per shield enchantment, so the recipe can be looked up like any other

### Added — Configuration file

* **`config/enchantfusion-common.toml`**, created on first launch, with every value documented in-file

* **Acquisition switches**: each of the mod's enchantments can be kept out of the enchanting table, villager trades and loot chests individually. All three default to `false`, so by default the only way to get them is the mod's own anvil recipes

* **Cost tuning**: the fusion cost multiplier and the per-level cost of conversion, copy, decompose and grindstone splitting are all adjustable

* **Anvil default and toggle lock**: the starting conflict mode can be set per pack, and the in-anvil toggle can be disabled entirely for packs that want the rule fixed

### Notes

* Enchantment Descriptions is client-side and optional. On a server without it, players still see the descriptions as long as their own client has the mod installed

* The shield enchantments are books first. The anvil recipe consumes the shield you put in the right slot, so do not use the shield you intend to keep as the catalyst

* Fractured Shield and Reflective Shield read the damage *before* the block absorbs it, not the zero that actually lands. A bigger incoming hit therefore produces a bigger bounce

* The five thorn shields share one template with the armour versions: same durations, same freeze gating. If a mob cannot freeze, the frost shield simply does nothing to it

* Descriptions are plain text in the language file. Packs that rename or retranslate the mod can edit them without touching code

***

### Installation

Forge 1.20.1 (47.x) + drop `enchantfusion-1.0.3.jar` into the `mods` folder. JEI and Enchantment Descriptions are both optional.