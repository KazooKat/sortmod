# CLAUDE.md — Custom Item Highlighter

Client-side Fabric mod for Minecraft 1.21.11. Highlights custom Luma MC server items with a semi-transparent yellow overlay whenever a container GUI is open.

---

## Build Commands

```bash
./gradlew build          # produces build/libs/custom-item-highlighter-1.0.0.jar
./gradlew runClient      # launches dev Minecraft client
./gradlew clean build    # full clean rebuild
```

Build output: `build/libs/custom-item-highlighter-1.0.0.jar` (~991 KB, Cloth Config bundled inside)

---

## Version Stack

| Thing | Version |
|---|---|
| Minecraft | 1.21.11 |
| Yarn mappings | 1.21.11+build.4 |
| Fabric Loader | 0.18.6 |
| Fabric Loom | 1.16-SNAPSHOT |
| Gradle | 9.4.1 |
| Java | 21 (compile target) / 23 (runtime) |
| Fabric API | 0.141.3+1.21.11 |
| Mod Menu | 17.0.0 |
| Cloth Config | 21.11.153 |

> **Cloth Config is bundled** via `include()` in build.gradle — players do not need it installed separately.
> **Mod Menu is not bundled** — it is optional; the mod works without it.

---

## Project Structure

```
src/
├── main/resources/
│   ├── fabric.mod.json                                    # mod metadata, entrypoints, mixin config ref
│   ├── custom-item-highlighter.client.mixins.json        # mixin config — "client" array, defaultRequire=1
│   └── assets/custom-item-highlighter/lang/en_us.json   # AutoConfig i18n keys
└── client/java/com/lumamc/customitemhighlighter/
    ├── client/
    │   ├── CustomItemHighlighterClient.java   # ClientModInitializer — registers AutoConfig
    │   └── ModMenuIntegration.java            # ModMenuApi — exposes config screen
    ├── config/
    │   └── CustomItemHighlighterConfig.java   # Cloth Config AutoConfig data class
    ├── mixin/
    │   └── HandledScreenMixin.java            # injects into HandledScreen.drawSlot
    └── util/
        └── CustomItemDetector.java            # item detection logic
```

There is **no `src/main/java/`** — this is a pure client mod and all code lives in `src/client/java/`.
`splitEnvironmentSourceSets()` is enabled in `build.gradle`; the `client` source set maps to `src/client/java/`.

---

## How It Works

### Item Detection (`CustomItemDetector.java`)
An item is flagged as "custom" if any enabled detection method matches:

| Method | Component checked | Config field |
|---|---|---|
| Custom name | `DataComponentTypes.CUSTOM_NAME` | `detectByCustomName` |
| Plugin data | `DataComponentTypes.CUSTOM_DATA` | `detectByCustomData` |

Both checks use Minecraft 1.20.5+ **DataComponent API** (`net.minecraft.component.*`).
- `CUSTOM_NAME` — non-null means a server plugin (or anvil rename) set a custom `Text` display name
- `CUSTOM_DATA` — non-null and non-empty `NbtComponent` means a server plugin stored arbitrary NBT

### Rendering (`HandledScreenMixin.java`)
- Target: `net.minecraft.client.gui.screen.ingame.HandledScreen`
- Method: `drawSlot(DrawContext, Slot)` — injected at `@At("RETURN")`
- Drawing at RETURN means the overlay renders **on top of** the item sprite, count, and cooldown
- Color is read from `CustomItemHighlighterConfig.highlightColor` (ARGB int, default `0x60FFEE00`)
- `@Shadow protected int x` / `@Shadow protected int y` — `HandledScreen`'s own fields for the screen's top-left corner; slot absolute position is `this.x + slot.x`, `this.y + slot.y`

### Config (`CustomItemHighlighterConfig.java`)
Cloth Config AutoConfig. Fields:

| Field | Type | Default | Description |
|---|---|---|---|
| `enabled` | boolean | `true` | Master toggle |
| `highlightColor` | int (ARGB) | `0x60FFEE00` | Overlay color; `@ColorPicker(allowAlpha=true)` |
| `detectByCustomName` | boolean | `true` | Check CUSTOM_NAME component |
| `detectByCustomData` | boolean | `true` | Check CUSTOM_DATA component |

Config file location: `.minecraft/config/custom-item-highlighter.json`
Accessed at runtime via: `AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig()`

---

## Important Gotchas

1. **`splitEnvironmentSourceSets()` is required** — any attempt to reference client-only classes (e.g. `HandledScreen`, `DrawContext`) from `src/main/java/` will fail to compile.

2. **`DataComponentTypes` is in `net.minecraft.component`** — NOT `net.minecraft.item`. This is a common wrong import.

3. **`NbtComponent.isEmpty()`** — always check both `!= null` AND `!isEmpty()` for CUSTOM_DATA. A present-but-empty compound is not a custom item.

4. **`@ColorPicker(allowAlpha = true)` is required** — without `allowAlpha`, Cloth Config strips the alpha byte and the overlay becomes opaque, covering items entirely.

5. **AutoConfig tooltip lang key format**: `text.autoconfig.custom-item-highlighter.option.<fieldName>.@Tooltip` — the `@Tooltip` suffix is literal.

6. **Cloth Config API**: Use `AutoConfigClient.getConfigScreen(...)` (not the deprecated `AutoConfig.getConfigScreen(...)`). The import is `me.shedaniel.autoconfig.AutoConfigClient`.

7. **Mixin `"client"` array vs `"mixins"` array**: The mixin config uses the `"client"` array because `HandledScreen` is a client-only class. Using `"mixins"` would attempt to load it on server environments and crash.

8. **Mod Menu entrypoint**: The entrypoint key is `"modmenu"` in `fabric.mod.json`. `ModMenuIntegration` implements `com.terraformersmc.modmenu.api.ModMenuApi`.

9. **`drawSlot` signature in 1.21.11**: The method is `drawSlot(DrawContext, Slot, int mouseX, int mouseY)` — two extra `int` parameters were added compared to earlier 1.21.x versions. The mixin inject method **must** include them or Mixin will throw `InvalidInjectionException` on launch with exit code 1.

---

## Dependencies (Maven coords)

```groovy
// build.gradle
modImplementation "net.fabricmc.fabric-api:fabric-api:0.141.3+1.21.11"
modImplementation "com.terraformersmc:modmenu:17.0.0"
modApi("me.shedaniel.cloth:cloth-config-fabric:21.11.153") { exclude group: "net.fabricmc.fabric-api" }
include("me.shedaniel.cloth:cloth-config-fabric:21.11.153") { exclude group: "net.fabricmc.fabric-api" }
```

Maven repos needed:
- `https://maven.shedaniel.me/` (Cloth Config)
- `https://maven.terraformersmc.com/releases/` (Mod Menu)

---

## Adding New Detection Methods

To add a new way to identify custom items, edit `CustomItemDetector.java`:
1. Add a `boolean` field to `CustomItemHighlighterConfig` with `@ConfigEntry.Gui.Tooltip`
2. Add the corresponding lang keys to `en_us.json` (follow the existing `@Tooltip` key pattern)
3. Add the check in `CustomItemDetector.isCustomItem()` gated on the new config field

---

## 1.21.11 Context

1.21.11 (released Dec 9, 2025) is the **final obfuscated Minecraft version** and the **final version with Yarn mappings**. Versions after this use Mojang mappings and unobfuscated bytecode. The Fabric Loom plugin ID remains `fabric-loom` (not `fabric-loom-remap`) for this version.
