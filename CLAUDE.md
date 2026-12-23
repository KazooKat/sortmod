# CLAUDE.md — Custom Item Highlighter

Client-side Fabric mod for Minecraft 26.4.1. Highlights custom Luma MC server items with a colored, animated border wherever item stacks are drawn through the GUI item pipeline — container GUIs, the hotbar, and other mods' HUDs (Inventory HUD+, MiniHUD, Tweakeroo).

26.x development happens on `main`. The legacy 1.21.11 build (Yarn backport) lives on branch `1.21.11` — see the version-context section at the bottom.

---

## Build Commands

```bash
./gradlew build          # produces build/libs/custom-item-highlighter-mc26.4.1-1.2.2.jar
./gradlew runClient      # launches dev Minecraft client
./gradlew clean build    # full clean rebuild
./gradlew runClientGameTest   # boots a real client and runs the end-to-end smoke test (see below)
```

Build output: `build/libs/custom-item-highlighter-mc<minecraft_version>-<mod_version>.jar` — currently `custom-item-highlighter-mc26.4.1-1.2.2.jar` (~1 MB / 991 KiB, Cloth Config bundled inside). `withSourcesJar()` also emits a `-sources.jar`.

The first build auto-downloads a JDK: the foojay toolchain resolver (declared in `settings.gradle`) fetches Eclipse Adoptium/Temurin 25 into `~/.gradle/jdks/`, so you only need a JDK new enough to run Gradle itself.

---

## Version Stack

| Thing | Version |
|---|---|
| Minecraft | 26.4.1 (date-based versioning; unobfuscated, Mojang names) |
| Mappings | none — no `mappings {}` line in build.gradle; Yarn ended at 1.21.11 |
| Fabric Loader | 0.20.1 |
| Fabric Loom | 1.20.2 (plugin id `net.fabricmc.fabric-loom`) |
| Gradle | 9.9.4 (wrapper) |
| Java | 25 toolchain (auto-provisioned via foojay resolver → Adoptium 25) |
| Fabric API | 0.170.1+26.4.1 |
| Mod Menu | 22.0.0-rc.3 |
| Cloth Config | 26.4.173 |

All versions live in `gradle.properties`. `fabric.mod.json` depends: `fabricloader >=0.20.1`, `minecraft ~26.4.1`, `java >=25`, `fabric-api *`; `modmenu` is only in `suggests`.

> **Cloth Config is bundled** via `include()` in build.gradle — players do not need it installed separately.
> **Mod Menu is not bundled** — it is optional; the mod works without it.

---

## Project Structure

```
src/
├── main/resources/
│   ├── fabric.mod.json                                    # mod metadata, entrypoints, mixin config ref
│   ├── custom-item-highlighter.client.mixins.json        # mixin config — "client" array, defaultRequire=1
│   └── assets/custom-item-highlighter/lang/en_us.json   # AutoConfig i18n keys + debug-UI keys
└── client/java/com/lumamc/customitemhighlighter/
    ├── client/
    │   ├── CustomItemHighlighterClient.java   # ClientModInitializer — registers AutoConfig
    │   ├── ModMenuIntegration.java            # ModMenuApi — hand-built Cloth Config screen (incl. Debug category)
    │   └── LoreDebugScreen.java               # scrollable inventory-lore dump + clipboard copy
    ├── config/
    │   └── CustomItemHighlighterConfig.java   # Cloth Config AutoConfig data class
    ├── mixin/
    │   └── GuiGraphicsItemMixin.java          # injects into GuiGraphicsExtractor#item
    └── util/
        ├── CustomItemDetector.java            # item detection logic
        └── LoreColorExtractor.java            # tier-line / display-name color extraction
src/gametest/                                              # client game test source set — NOT in the release jar
├── resources/fabric.mod.json                              # test mod, "fabric-client-gametest" entrypoint
└── java/com/lumamc/customitemhighlighter/gametest/
    └── HighlightClientGameTest.java                       # screenshot/pixel smoke test
```

There is **no `src/main/java/`** — this is a pure client mod and all code lives in `src/client/java/`.
`splitEnvironmentSourceSets()` is enabled in `build.gradle`; the `client` source set maps to `src/client/java/`. Both source sets are registered under the Loom mod id `sortmod` in the `loom { mods { ... } }` block. A third source set, `gametest`, is created by `fabricApi { configureTests { ... } }` and holds only the smoke test.

Other top-level dirs: `testenv/` (per-MC-version manual test environments — see below), `releases/` (shipped jars per MC version), `docs/superpowers/` (historical design docs, written in Yarn-era names — do not copy API names from them).

---

## How It Works

### Item Detection (`CustomItemDetector.java`)
An item is flagged as "custom" if any enabled detection method matches (empty stacks and `enabled=false` short-circuit to false):

| Method | Component checked | Config field |
|---|---|---|
| Custom name | `DataComponents.CUSTOM_NAME` | `detectByCustomName` |
| Plugin data | `DataComponents.CUSTOM_DATA` | `detectByCustomData` |

Both checks use the **DataComponent API**, which under Mojang mappings lives in `net.minecraft.core.component.DataComponents`.
- `CUSTOM_NAME` — non-null means a server plugin (or anvil rename) set a custom `Component` display name
- `CUSTOM_DATA` — non-null and non-empty `CustomData` means a server plugin stored arbitrary NBT

### Rendering (`GuiGraphicsItemMixin.java`)
- Target class: `net.minecraft.client.gui.GuiGraphicsExtractor`
- Target method (full descriptor, required): `item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V`, injected at `@At("HEAD")`
- That method is the **single funnel for all GUI item rendering**: the public overloads `item(ItemStack,II)`, `item(ItemStack,III)`, `item(LivingEntity,ItemStack,III)` (the last passing `entity.level()`) and both `fakeItem(...)` overloads all delegate into it. One injection therefore covers vanilla inventories, the hotbar, and any mod HUD that renders stacks.
- HEAD injection means the border is drawn **before** (i.e. behind) the item sprite, count, and cooldown.
- The border is a **hollow 4-rectangle frame** (four `gfx.fill(...)` calls: top/bottom/left/right) inset inside the 16×16 slot area, `borderThickness` px thick. It is plain axis-aligned fills — not a GPU silhouette/outline of the item model (that's the "known limitation" `testenv/README.md` refers to).
- Final ARGB = alpha byte from `borderAlpha` (0–100% → 0–255, shifted into bits 24–31) OR'd with an RGB from the color logic below (always masked `& 0x00FFFFFF`).

### Color Selection (`LoreColorExtractor.java` + mixin)
When `loreColorHighlight` is on:
1. If the **second-to-last lore line** contains "tier" (case-insensitive): strip every "tier" occurrence, skip non-alphanumeric codepoints, and collect the **distinct non-white** colors of the remaining characters, in first-seen order.
2. Fallback: the first non-white color in the item's display name.
3. Final fallback: `getColors` returns an **empty list**, and the mixin falls back to the static `highlightColor`.

The mixin animates multi-color results: each color is shown for `colorCycleMs` ms, with a linear RGB lerp (`lerpRgb`) into the next color, wrapping around. A single color renders statically. When `loreColorHighlight` is off, the static `highlightColor` is used.

### Config (`CustomItemHighlighterConfig.java`)
Cloth Config AutoConfig (`@Config(name = "custom-item-highlighter")`, Gson serializer). Fields:

| Field | Type | Default | Description |
|---|---|---|---|
| `enabled` | boolean | `true` | Master toggle |
| `borderThickness` | int, `@BoundedDiscrete(1–16)` | `2` | Border thickness in px |
| `highlightColor` | int (**RGB only**) | `0xFFEE00` | Static border color; alpha intentionally masked off |
| `borderAlpha` | int, `@BoundedDiscrete(0–100)` | `38` | Border opacity in % — the only source of alpha |
| `loreColorHighlight` | boolean | `true` | Use lore/tier colors instead of `highlightColor` |
| `colorCycleMs` | int, `@BoundedDiscrete(100–10000)` | `1000` | ms per color when cycling multiple lore colors |
| `detectByCustomName` | boolean | `true` | Check CUSTOM_NAME component |
| `detectByCustomData` | boolean | `true` | Check CUSTOM_DATA component |

Config file location: `.minecraft/config/custom-item-highlighter.json`
Accessed at runtime via: `AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig()`

### Debug Tooling (`LoreDebugScreen.java` + `ModMenuIntegration.java`)
`ModMenuIntegration` builds the config screen **manually** with Cloth's `ConfigBuilder` (categories: General, Color, Detection, Debug) instead of using the AutoConfig-generated screen — precisely so the **Debug** category can host two custom `ActionButtonEntry` rows (a value-less `AbstractConfigListEntry<Void>` wrapping a `Button`):
- **Open Lore Debug** — opens `LoreDebugScreen`, a scrollable `ObjectSelectionList` dumping every non-empty player-inventory stack: name, each lore line's text, and its distinct colors as `#RRGGBB`.
- **Copy to Clipboard** — copies the same dump via `Minecraft.getInstance().keyboardHandler.setClipboard(...)` without opening the screen.

---

## Important Gotchas

1. **`splitEnvironmentSourceSets()` is required** — any attempt to reference client-only classes (e.g. `GuiGraphicsExtractor`, `Screen`) from `src/main/java/` will fail to compile.

2. **The mixin target is a PRIVATE method.** `GuiGraphicsExtractor#item(LivingEntity, Level, ItemStack, int, int, int)` is private (verified with `javap` in every locally cached 26.x jar — 26.1, 26.1.2, 26.2, 26.3, 26.4.1); only the delegating overloads (`item(ItemStack,II)`, `item(ItemStack,III)`, `item(LivingEntity,ItemStack,III)`, `fakeItem(...)`) are public. That is fine — **mixins may target private methods**, and the descriptor has been stable across 26.x. Do not "fix" the target to a public overload; you would lose coverage of the other delegation paths.

3. **`Minecraft.setScreen(Screen)` was REMOVED in 26.2.** Screen navigation is now `Minecraft.getInstance().gui.setScreen(screen)`; `Gui` also has a `screen()` getter, and `Screen.onClose()` routes through `gui.setScreen(null)`. (`Minecraft.setScreenAndShow(Screen)` exists, but `gui.setScreen` is the standard path — it's what this mod and vanilla use.)

4. **Render-state-extraction era**: screens and widgets override `extractRenderState(...)` rather than `render(...)`; list entries override `extractContent(...)`. Actual drawing happens later in `GuiRenderer`/`GuiRenderState`, so getting a state element's setup wrong crashes in `GuiRenderer.prepare`, not in your own stack frame. **26.4 dropped the mouse/delta parameters** from all of these: it is now `Screen#extractRenderState(GuiGraphicsExtractor)`, `AbstractWidget#extractRenderState(GuiGraphicsExtractor)`, `AbstractSelectionList.Entry#extractContent(GuiGraphicsExtractor, boolean hovered)`, and Cloth's `AbstractConfigListEntry#extractRenderState(gfx, index, y, x, entryWidth, entryHeight, boolean hovered)`. If you need the cursor, read `gfx.mouseX()` / `gfx.mouseY()`. (Through 26.3 these took `mouseX, mouseY, delta`.)

5. **`DataComponents` is in `net.minecraft.core.component`** — under Mojang mappings. The Yarn-era `net.minecraft.component.DataComponentTypes` no longer exists on `main`; only the `1.21.11` branch uses it.

6. **`CustomData.isEmpty()`** — always check both `!= null` AND `!isEmpty()` for CUSTOM_DATA. A present-but-empty compound is not a custom item.

7. **`highlightColor` is RGB-only by design.** The Cloth color field is created without alpha, and both the save consumer and the mixin mask `& 0x00FFFFFF`. Opacity comes exclusively from `borderAlpha`. (This inverts the old 1.21.x `allowAlpha=true` gotcha — do not reintroduce an alpha byte here.)

8. **`highlightColor` is the fallback even with `loreColorHighlight` on.** `LoreColorExtractor.getColors()` returns an empty list when it finds no non-white lore/name color, and the mixin then falls back to the static `highlightColor` (fixed in 1.2.1 — older builds silently rendered a white border here because `getColors` returned `[0xFFFFFF]` and the fallback branch was dead). Keep this contract: an empty list is the "use `highlightColor`" signal.

9. **Lang key formats**: AutoConfig option keys are `text.autoconfig.custom-item-highlighter.option.<fieldName>` with a literal `.@Tooltip` suffix for tooltips. The debug UI uses plain `text.custom-item-highlighter.debug.*` keys (not under `autoconfig`).

10. **The ModMenu screen is hand-built** — `ModMenuIntegration` uses `ConfigBuilder` directly, NOT `AutoConfig.getConfigScreen(...)`. Consequence: a new config field does not appear in the ModMenu screen until you add an entry for it there (see "Adding New Detection Methods"). Entrypoint key in `fabric.mod.json` is `"modmenu"`; the class implements `com.terraformersmc.modmenu.api.ModMenuApi`.

11. **Mixin config**: uses the `"client"` array (never `"mixins"` — `GuiGraphicsExtractor` is client-only and would crash a server). `compatibilityLevel` is `JAVA_25`, matching the official 26.2 fabric-example-mod template (which also drops `minVersion` and sets `"overwrites": {"requireAnnotations": true}` — we mirror all three). `defaultRequire=1` means a failed injection crashes at launch instead of silently doing nothing.

12. **Text colors are ARGB and alpha 0 draws nothing.** `GuiGraphicsExtractor#text(...)` / `centeredText(...)` begin with `if (ARGB.alpha(color) == 0) return;`, so `0xFFFFFF` is *invisible* text, not white — use `0xFFFFFFFF`. This does not crash or log; `LoreDebugScreen` rendered a blank list this way until it was fixed in 1.2.2. (`fill(...)` is unaffected only because the mixin always ORs in the `borderAlpha` byte.)

13. **Mouse buttons are 1-based.** `InputConstants.MOUSE_BUTTON_LEFT == 1` (middle 2, right 3) and `MouseButtonInfo#isLeftMouse()` checks `button == 1`. A click sent with button `0` is silently ignored by every widget — always use the constants, including in game tests (`pressMouse(InputConstants.MOUSE_BUTTON_LEFT)`).

14. **Stale dev config leftovers**: `run/config/custom-item-highlighter.json` may contain fields from older experimental builds (`outlineMode`, `outlineSharpness`, `scaleToBlockModel`, `clipToSlot`). Gson ignores unknown fields on load; the config class defines what actually exists.

---

## Dependencies (Maven coords)

```groovy
// build.gradle — versions interpolated from gradle.properties
minecraft "com.mojang:minecraft:26.4.1"       // no mappings dependency — 26.x ships unobfuscated
implementation "net.fabricmc:fabric-loader:0.20.1"
implementation "net.fabricmc.fabric-api:fabric-api:0.170.1+26.4.1"
implementation "com.terraformersmc:modmenu:22.0.0-rc.3"
implementation("me.shedaniel.cloth:cloth-config-fabric:26.4.173") { exclude group: "net.fabricmc.fabric-api" }
include("me.shedaniel.cloth:cloth-config-fabric:26.4.173") { exclude group: "net.fabricmc.fabric-api" }
```

Note these are plain `implementation` (not the Yarn-era `modImplementation`/`modApi`) — nothing needs remapping anymore.

Maven repos needed:
- `https://maven.shedaniel.me/` (Cloth Config)
- `https://maven.terraformersmc.com/releases/` (Mod Menu)
- `https://maven.fabricmc.net/` (Loom — declared in `settings.gradle` `pluginManagement`)

---

## Adding New Detection Methods

To add a new way to identify custom items:
1. Add a `boolean` field to `CustomItemHighlighterConfig` with `@ConfigEntry.Gui.Tooltip`
2. Add the corresponding lang keys to `en_us.json` (follow the existing `.@Tooltip` key pattern)
3. Add the check in `CustomItemDetector.isCustomItem()` gated on the new config field
4. Add a `startBooleanToggle` entry for it in `ModMenuIntegration` (Detection category) — the screen is hand-built, so nothing appears automatically

---

## Test Environments

`testenv/` holds per-MC-version manual test setups (26.4.1, 26.2, 26.1.2, 26.1.1, 26.1 on `main`; 1.21.11 on its branch). Only the newest 26.x one is expected to build on `main` — the launch scripts pin just `minecraft_version`/`fabric_version`, while the sources track the current GUI API. Each `testenv/<ver>/launch.sh` stages companion mods (Inventory HUD+, MiniHUD, Tweakeroo, malilib) into `run/mods/` and — for 26.x — **mutates `gradle.properties`** to retarget the MC version (`git checkout gradle.properties` to revert). A `customitems` datapack gives a curated inventory covering every code path, including a stick as negative control.

Datapack `pack_format` per version (`pack.mcmeta` now uses `min_format`/`max_format` arrays):

| MC version | pack_format |
|---|---|
| 1.21.11 | 94 |
| 26.1 / 26.1.1 / 26.1.2 | 101 |
| 26.2 | 107 |
| 26.4.1 | 129 |

`pack_format` is read from `version.json` inside the Minecraft client jar (`pack_version.data_major`) — look it up there for a new version rather than guessing.

Full walkthrough, mod list, and per-item expectations: `testenv/README.md`.

### Automated smoke test (`./gradlew runClientGameTest`)

`src/gametest/.../HighlightClientGameTest.java` uses Fabric's client game test API to boot a real client, create a world, and give a compact version of the testenv items. It then checks **pixels in real screenshots**:

- HUD hotbar and the survival inventory screen: tier-line color, `highlightColor` fallback, display-name color, an animated multi-color item, and the stick as negative control (compared against an empty slot).
- Config screen → mouse-click the Debug tab → click **Open Lore Debug** → assert the title and lore lines are actually visible → **Back**.

It opens a Minecraft window for ~30 s and exits non-zero on failure. Keep the real mouse off that window while it runs: OS cursor events still reach the client, and a hovered slot's overlay can change a sampled pixel (a false failure, not a mod bug). Screenshots are written to `build/run/clientGameTest/screenshots/` — look at them after touching anything that renders. `configureTests` deliberately omits `eula = true` (only needed for dedicated-server tests) and sets `enableGameTests = false` (no server-side tests in a client-only mod). To run it with the companion mods loaded too, add them via Fabric Loader's `fabric.addMods` property (the path must not contain spaces), e.g. `JAVA_TOOL_OPTIONS="-Dfabric.addMods=/path/to/mods" ./gradlew runClientGameTest`.

The test covers what it samples; it does **not** exercise the companion mods' own HUDs (Inventory HUD+, MiniHUD preview, Tweakeroo peek) — those remain manual checks from `testenv/README.md`.

---

## 26.x / 1.21.11 Version Context

1.21.11 (released Dec 9, 2025) is the **final obfuscated Minecraft version** and the **final version with Yarn mappings**. Starting with 26.1, Minecraft uses date-based version numbers and ships unobfuscated with Mojang's own names, so there is no mappings step at all — Loom's plugin id on `main` is `net.fabricmc.fabric-loom` (the old `fabric-loom` id belongs to the Yarn era).

The 1.21.11 build of this mod is a Yarn-mappings backport maintained on branch `1.21.11` (Yarn-era names: `MinecraftClient`, `HandledScreen`, `DrawContext`, `net.minecraft.component.DataComponentTypes`, ...). Everything in this document describes `main` (26.4.1); do not port API names across branches in either direction.
