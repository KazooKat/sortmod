# Test environments

Per-MC-version dev clients with the universal-item-render highlight, **Inventory HUD+**, **MiniHUD**, **Tweakeroo**, and **malilib** preinstalled. The `customitems` datapack drops a curated set of test items into your inventory so every code path (custom_name, custom_data, tier-color lore cycling, lore-color fallback, vanilla negative control, 3D-block highlight) is exercised at a glance.

## Prerequisites

- JDK 21 on `PATH` (or set `JAVA_HOME`).
- Mods downloaded to `testenv/<mcver>/mods/`. If your checkout doesn't have them yet, run:

  ```bash
  bash testenv/download-mods.sh
  ```

## Launch

| MC version | Required branch | Launch script |
|---|---|---|
| 26.1.2 | `main` | `bash testenv/26.1.2/launch.sh` |
| 26.1.1 | `main` | `bash testenv/26.1.1/launch.sh` |
| 26.1   | `main` | `bash testenv/26.1/launch.sh` |
| 1.21.11 | `1.21.11` | `bash testenv/1.21.11/launch.sh` |

The 26.1.x scripts mutate `gradle.properties` to swap the targeted patch version. Run `git checkout gradle.properties` to revert.

The 1.21.11 build is a Yarn-mappings backport on its own branch. `git checkout 1.21.11` before running its launch script.

The launch script populates `run/mods/` and prints the world-creation walkthrough. Then:

```bash
./gradlew runClient
```

## In-game setup (once per test world)

1. Click **Singleplayer** → **Create New World**.
2. Set **Game Mode = Creative** and **Allow Cheats = ON**.
3. Click **More** → **Data Packs** → **Open Pack Folder**.
4. Copy `testenv/shared/customitems` into the opened folder.
5. Back in the Data Packs screen, click **Refresh**, then drag `customitems` from the Available list to the Selected list.
6. **Create New World**.
7. Once in-game, run:

   ```
   /function customitems:give
   ```

Your inventory will be cleared and refilled with the test items. The chat will confirm.

## Test items

| Slot | Item | Detection path | What it exercises |
|---|---|---|---|
| 1 | Triple-Tier Sword (diamond_sword) | custom_name + custom_data | Lore cycling through red/yellow/green — fastest visual confirmation of the multi-color animation. |
| 2 | Dual-Tier Pickaxe (iron_pickaxe) | custom_name | Two-color alternation between blue and light_purple. |
| 3 | Single-Tier Armor (diamond_chestplate) | custom_name | Single static color (`#FF55FF` magenta) — should not animate. |
| 4 | Cookie ×16 | custom_data only | `detectByCustomData` path; falls back to `highlightColor` (no lore). |
| 5 | Plain Custom Apple ×8 | custom_name only | `detectByCustomName` path; same fallback color. |
| 6 | Diamond Block ×4 | custom_data | 3D-block-model halo check (vs. 2D-sprite items). |
| 7 | Stick ×32 | none | **Negative control** — must NOT be highlighted. |

## What to verify

- **Vanilla inventory (E)**: every item except the stick gets a colored backdrop drawn behind it (and behind the count number).
- **Hotbar**: same items in slots 1–7 of the hotbar are highlighted on the HUD.
- **Inventory HUD+**: open with its keybind (default `i`); highlights should appear there too.
- **MiniHUD inventory preview**: place a chest, put a custom item in it, look at the chest — preview opens and items are highlighted.
- **Tweakeroo player inventory peek**: hold the configured key (set in Tweakeroo's config under `tweakPlayerInventoryPeek`) to draw the player inventory on the HUD; items are highlighted there.

## Notes / known limitations

- The highlight is a colored backdrop sized `(16 + 2·borderThickness)` pixels behind each item. It's not a true GPU-silhouette outline — see `CLAUDE.md` for why.
- Mod Menu auto-detected configs for Inventory HUD+, MiniHUD, Tweakeroo, malilib — open the Mod Menu mod list (key `M` by default if Mod Menu is installed; this dev env doesn't ship Mod Menu by default but `cloth-config` ships its own keybind).
- Tweakeroo's inventory preview is **off by default**; toggle `tweakInventoryPreview` in its config first.
- MiniHUD shows infoLines by default — open its config screen via the malilib master hotkey (default `H`) to toggle features.
