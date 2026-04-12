# Lore Debug Tool — Design Spec

**Date:** 2026-04-12  
**Status:** Approved

---

## Context

SortMod detects custom Luma MC server items by extracting colors from lore text. The tier-color detection heuristic has been unreliable, leading to a series of patches and workarounds. The most recent commit (`1875ac3`) added `loreColorLine` and `loreColorIgnoreText` config fields as manual overrides — a brittle stop-gap.

The goal of this change is to:
1. Remove those manual override fields (they treat symptoms, not the cause)
2. Add a proper debug tool so the developer can inspect raw lore data directly from the game and use it to fix the underlying detection logic

---

## What Gets Removed

The `loreColorLine` and `loreColorIgnoreText` fields introduced in `1875ac3` are removed entirely:

- `SortModConfig.java` — remove `loreColorLine` (int) and `loreColorIgnoreText` (String) fields
- `LoreColorExtractor.java` — remove those two parameters from `getColors()` and drop the manual-line branch; keep the auto tier-detection logic (pass 1: tier keyword + · separator, pass 2: fallback all lines)
- `HandledScreenMixin.java` — update `getColors()` call site to drop the two removed args
- `en_us.json` — remove the two corresponding lang keys

No other behavior changes.

---

## Config Screen Changes

`ModMenuIntegration` switches from `AutoConfigClient.getConfigScreen()` to a manually-built screen using Cloth Config's `ConfigBuilder` + `ConfigEntryBuilder`. AutoConfig continues to handle registration and persistence (`AutoConfig.register`, `GsonConfigSerializer`); only the GUI is built manually.

**Why:** AutoConfig's auto-generated screen provides no hook to inject action buttons. The manual builder gives full control while keeping all field annotations (`@BoundedDiscrete`, `@ColorPicker`, etc.) usable via entry builder equivalents.

All existing config fields are re-wired in the builder under a "General" category. A new **"Debug"** category is added with two entries:

| Entry | Behavior |
|---|---|
| **Open Lore Debug** button | Opens `LoreDebugScreen` (pushes onto screen stack) |
| **Copy Lore to Clipboard** button | Runs extraction immediately, writes result to system clipboard, shows brief confirmation text |

---

## `LoreDebugScreen`

A new `Screen` subclass at `src/client/java/com/lumamc/sortmod/client/LoreDebugScreen.java`.

**Data source:** `MinecraftClient.getInstance().player.getInventory()` — all 36 inventory slots + offhand. Read once when the screen is initialized (no live refresh).

**Display format** (scrollable text list):

```
[Item Name]
  Line 1: §6Tier: §cLegendary       #FFAA00  #FF0000
  Line 2: §7Attack Damage: §f+8     #AAAAAA  #FFFFFF

[Iron Chestplate]
  (no lore)
```

- Items with no lore are included with a `(no lore)` note so the developer can confirm the mod sees them
- Colors shown are **all** distinct ARGB values (including white) extracted per lore line in order, by walking every styled character via `asOrderedText()`. No separator filtering, no color filtering — raw complete picture
- Colors are formatted as `#RRGGBB` (alpha stripped for readability)

**Controls:**

| Button | Position | Behavior |
|---|---|---|
| Copy to Clipboard | Bottom center | Copies the full formatted text to system clipboard |
| Back | Bottom left | Returns to the config screen (`client.setScreen(parent)`) |

**Clipboard format:** Same as the display, plain text with `§` codes preserved and colors as `#RRGGBB` hex, newline-separated.

---

## Files Touched

| File | Change |
|---|---|
| `SortModConfig.java` | Remove `loreColorLine`, `loreColorIgnoreText` |
| `LoreColorExtractor.java` | Remove manual-line branch and params |
| `HandledScreenMixin.java` | Update `getColors()` call |
| `ModMenuIntegration.java` | Switch to manual `ConfigBuilder` screen with debug buttons |
| `LoreDebugScreen.java` | New file |
| `en_us.json` | Remove two keys, add `loreDebug.open` and `loreDebug.copy` button labels |

---

## Verification

1. `./gradlew build` — clean compile, no errors
2. `./gradlew runClient` — launch dev client
3. Open a chest containing custom items; open ModMenu settings
4. Confirm the two removed fields are gone from the config screen
5. Click "Open Lore Debug" — screen opens, all inventory items listed with lore and hex colors
6. Click "Copy to Clipboard" (from both the debug screen and the config screen) — paste into a text editor and confirm output is correct
7. Click "Back" from `LoreDebugScreen` — returns to config screen without crash
8. Confirm existing highlight behavior (border rendering, color cycling) is unaffected
