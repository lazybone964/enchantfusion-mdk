# Changelog · EnchantFusion

## 1.0.2

**Release date** 2026-12-08

**Minecraft** 1.20.1 · **Forge** 47.x

**File** `enchantfusion-1.0.2.jar`

Two additions: JEI can now show every fusion recipe in the mod, and the anvil gets a per-player switch for whether mutually exclusive enchantments may be merged. Vanilla behaviour is the default, and nothing from 1.0.1 was removed or rebalanced.



***

### Added — JEI support

* **New recipe category**: "Enchant Fusion", with the three anvil variants registered as catalysts, so looking up an anvil in JEI lists every recipe

* **Coverage**: all fusion recipes shipped in the mod's data, all single-enchantment-book conversions (prone, timber, beheading, vein mining, quick shear, wool bounty, the edge / shot / blessing lines), and examples for copy medium and decompose medium

* **Soft dependency**: JEI is not required to launch. Without it the mod behaves exactly as before

### Added — Anvil conflict mode toggle

* **Default**: vanilla rules. Mutually exclusive enchantments cannot be merged, and a conflicting pick is dropped the way vanilla drops it

* **Toggle**: press `V` while the anvil screen is open to allow conflicting enchantments to be merged; press it again to go back

* **Status line**: the anvil screen shows the current mode under the GUI — green for conflicts allowed, grey for vanilla rules

* **Per player**: the setting is stored on the player and survives relogging, so one player's choice does not affect anyone else on a server

* **Rebindable**: the key sits in the mod's own controls category and can be changed like any other key

* **Command fallback**: `/enchantfusion conflicts on|off|toggle` does the same thing when the key is not usable

### Notes

* JEI shows the recipes built into the mod. Fusion recipes added by a datapack will not appear there — the client never receives that data

* Copy and decompose are shown with sample items (any enchanted book, any enchanted gear). JEI has no wildcard ingredient, so the entry is an example of the pattern, not the full input range

* The conflict toggle only affects book + book merging. With the toggle off, the entire operation is handed back to vanilla, including its rule of discarding conflicting enchantments. Tool repair and book + tool merging are untouched either way

* The status line is positioned relative to the anvil screen's own size rather than a fixed pixel offset, so it follows mods that resize or shift the GUI, and moves above the GUI if there is no room below

***

### Installation

Forge 1.20.1 (47.x) + drop `enchantfusion-1.0.2.jar` into the `mods` folder. JEI is optional.