# Test environments

Per-MC-version dev clients with the universal-item-render highlight, **Inventory HUD+**, **MiniHUD**, **Tweakeroo**, and **malilib** preinstalled. The `customitems` datapack drops a curated set of test items into your inventory so every code path (custom_name, custom_data, tier-color lore cycling, lore-color fallback, vanilla negative control, 3D-block highlight) is exercised at a glance.

## Prerequisites

- Any recent JDK on `PATH` (or set `JAVA_HOME`) — just enough to run Gradle; the Java 25 build toolchain is auto-downloaded via the foojay resolver.
- Mods downloaded to `testenv/<mcver>/mods/`. If your checkout doesn't have them yet, run:

  ```bash
  bash testenv/download-mods.sh
  ```

## Launch

| MC version | Required branch | Launch script |
|---|---|---|
| 26.4.1 | `main` | `bash testenv/26.4.1/launch.sh` |
| 26.2   | `main` | `bash testenv/26.2/launch.sh` |
| 26.1.2 | `main` | `bash testenv/26.1.2/launch.sh` |
| 26.1.1 | `main` | `bash testenv/26.1.1/launch.sh` |
| 26.1   | `main` | `bash testenv/26.1/launch.sh` |
| 1.21.11 | `1.21.11` | `bash testenv/1.21.11/launch.sh` |

The 26.x scripts mutate `gradle.properties` to swap the targeted MC version. Run `git checkout gradle.properties` to revert.

> **Only the newest 26.x row is expected to build on `main`.** The scripts pin just `minecraft_version` and `fabric_version`; they do not swap Loader, Loom, Cloth Config or Mod Menu, and `main`'s sources use the current version's GUI API (26.2 removed `Minecraft.setScreen`, 26.4 changed the `extractRenderState`/`extractContent` signatures). To test an older version, use the jar from its GitHub release instead.

The 1.21.11 build is a Yarn-mappings backport on its own branch. `git checkout 1.21.11` before running its launch script.

The launch script populates `run/mods/` and prints the world-creation walkthrough. Then:

```bash
./gradlew runClient
```

## In-game setup (once per test world)

After running the launch script, the right datapack for your MC version is staged at `run/customitems/`.

1. Click **Singleplayer** → **Create New World**.
2. Set **Game Mode = Creative** and **Allow Cheats = ON**.
3. Click **More** → **Data Packs** → **Open Pack Folder**.
4. Copy `run/customitems` (the entire folder) into the opened directory.
5. Back in the Data Packs screen, click **Refresh**, then drag `customitems` from the Available list to the Selected list.
6. **Create New World**.
7. Once in-game, run:

   ```
   /function customitems:give
   ```

Your inventory will be cleared and refilled with the test items. The chat will confirm.

Per-MC-version `pack_format`:

| MC version | pack_format | Datapack source |
|---|---|---|
| 1.21.11 | 94 | `testenv/shared/customitems-1.21.11/` |
| 26.1, 26.1.1, 26.1.2 | 101 | `testenv/shared/customitems-{ver}/` |
| 26.2 | 107 | `testenv/shared/customitems-26.2/` |
| 26.4.1 | 129 | `testenv/shared/customitems-26.4.1/` |

## Test items

Mirrors the real Luma MC item style (enchantments at top, description in the middle, two `·•✦ ★ ✦•·` decorative lines flanking the tier line). The tier line is the **second-to-last lore entry**, which is what `LoreColorExtractor` scans.

| Slot | Item | Detection path | Tier-line color count | What it exercises |
|---|---|---|---|---|
| 1 | **Hell Striders** (netherite_boots) | name + custom_data | 12 (rainbow `Lumalympics 2025`) | Direct mirror of the real Luma reference — long color cycle. |
| 2 | **Lumalympics Sword** (diamond_sword) | name + custom_data | 12 | Same tier on a 2D-sprite weapon — confirms cycle works on any item type. |
| 3 | **Trio Pickaxe** (iron_pickaxe) | name + custom_data | 3 (red/yellow/green `SSS`) | Fast-to-read 3-color rotation. |
| 4 | **Duo Shield** | name + custom_data | 2 (blue/light_purple `AA`) | 2-color alternation. |
| 5 | **Solo Chestplate** | name + custom_data | 1 (`#FF55FF` magenta `B`) | Static, no animation. |
| 6 | **Cookie ×16** | custom_data only | — | `detectByCustomData` path; falls back to `highlightColor`. |
| 7 | **Plain Custom Apple ×8** | custom_name only | — | `detectByCustomName` path; same fallback. |
| 8 | **Diamond Block ×4** | custom_data | — | 3D-block-model highlight check. |
| 9 | **Stick ×32** | none | — | **Negative control** — must NOT be highlighted. |

## What to verify

- **Vanilla inventory (E)**: every item except the stick gets a colored border frame around its slot (drawn behind the item sprite and count number).
- **Hotbar**: same items in slots 1–7 of the hotbar are highlighted on the HUD.
- **Inventory HUD+**: open with its keybind (default `i`); highlights should appear there too.
- **MiniHUD inventory preview**: place a chest, put a custom item in it, look at the chest — preview opens and items are highlighted.
- **Tweakeroo player inventory peek**: hold the configured key (set in Tweakeroo's config under `tweakPlayerInventoryPeek`) to draw the player inventory on the HUD; items are highlighted there.

## Notes / known limitations

- The highlight is a hollow 4-rectangle border, `borderThickness` px thick, inset inside the 16×16 slot area and drawn behind the item. It's not a true GPU-silhouette outline — see `CLAUDE.md` for why.
- Mod Menu auto-detected configs for Inventory HUD+, MiniHUD, Tweakeroo, malilib — open the Mod Menu mod list (key `M` by default if Mod Menu is installed; this dev env doesn't ship Mod Menu by default but `cloth-config` ships its own keybind).
- Tweakeroo's inventory preview is **off by default**; toggle `tweakInventoryPreview` in its config first.
- MiniHUD shows infoLines by default — open its config screen via the malilib master hotkey (default `H`) to toggle features.
