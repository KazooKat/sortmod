# Lore Debug Tool Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Remove the manual lore override fields added in commit `1875ac3`, then add a Lore Debug screen and config buttons that extract raw styled lore (text + per-line ARGB hex colors) from all inventory items.

**Architecture:** `LoreDebugScreen` is a standalone Minecraft `Screen` with a scrollable `EntryListWidget` text list and Copy + Back buttons. A static `buildLoreLines()` method on it is also called by the inline Copy button wired into the config screen. `ModMenuIntegration` switches from `AutoConfigClient.getConfigScreen()` to a manual `ConfigBuilder` screen so that two `ActionButtonEntry` widgets (no config value, action-only) can be added to a Debug category.

**Tech Stack:** Fabric 1.21.11, Cloth Config 21.11.153 (`me.shedaniel.clothconfig2.api.*`), AutoConfig (registration + persistence only), Yarn mappings 1.21.11+build.4

---

## File Map

| File | Action |
|------|--------|
| `src/client/java/com/lumamc/sortmod/config/SortModConfig.java` | Modify — remove `loreColorLine` and `loreColorIgnoreText` |
| `src/client/java/com/lumamc/sortmod/util/LoreColorExtractor.java` | Modify — remove params and manual-line branch |
| `src/client/java/com/lumamc/sortmod/mixin/HandledScreenMixin.java` | Modify — update `getColors()` call site |
| `src/main/resources/assets/sortmod/lang/en_us.json` | Modify — remove 4 keys, add 5 debug keys |
| `src/client/java/com/lumamc/sortmod/client/ModMenuIntegration.java` | Modify — replace AutoConfig screen with ConfigBuilder + debug buttons |
| `src/client/java/com/lumamc/sortmod/client/LoreDebugScreen.java` | Create — debug screen with scrollable lore list and clipboard copy |

---

## Task 1: Remove manual lore override fields from SortModConfig

**Files:**
- Modify: `src/client/java/com/lumamc/sortmod/config/SortModConfig.java`

- [ ] **Step 1: Remove `loreColorLine` and `loreColorIgnoreText` fields**

Replace the full file content with:

```java
package com.lumamc.sortmod.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "sortmod")
public class SortModConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public boolean enabled = true;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.ColorPicker(allowAlpha = true)
    public int highlightColor = 0x60FFEE00;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
    public int borderAlpha = 38;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 16)
    public int borderThickness = 2;

    @ConfigEntry.Gui.Tooltip
    public boolean detectByCustomName = true;

    @ConfigEntry.Gui.Tooltip
    public boolean detectByCustomData = true;

    @ConfigEntry.Gui.Tooltip
    public boolean loreColorHighlight = false;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 100, max = 10000)
    public int colorCycleMs = 1000;

    public boolean isLoreColorHighlightEnabled() {
        return loreColorHighlight;
    }
}
```

- [ ] **Step 2: Verify the file compiles in isolation**

```bash
cd "C:\Users\glibp\OneDrive\Desktop\CC projects\sortmod"
./gradlew compileClientJava 2>&1 | tail -20
```

Expected: errors about `config.loreColorLine` and `config.loreColorIgnoreText` in `HandledScreenMixin.java` and `LoreColorExtractor.java` — those are the next tasks.

---

## Task 2: Strip manual-line logic from LoreColorExtractor

**Files:**
- Modify: `src/client/java/com/lumamc/sortmod/util/LoreColorExtractor.java`

- [ ] **Step 1: Replace `getColors` signature and body**

Replace the full file content with:

```java
package com.lumamc.sortmod.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.util.LinkedHashSet;
import java.util.List;

public final class LoreColorExtractor {

    private static final int WHITE = 0xFFFFFF;

    private LoreColorExtractor() {}

    /**
     * Returns distinct non-white RGB colors from lore text, in first-seen order.
     *
     * <p>Pass 1: if any lore line contains "tier" (case-insensitive), collect
     * non-white colors after the · separator on that line.
     * <p>Pass 2: if pass 1 found nothing, fall back to collecting non-white colors
     * after the · separator on all lore lines.
     *
     * <p>Returns {@code [0xFFFFFF]} when no non-white colors are found or lore is absent.
     */
    public static List<Integer> getColors(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return List.of(WHITE);

        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return List.of(WHITE);

        List<Text> lines = lore.lines();
        LinkedHashSet<Integer> colors = new LinkedHashSet<>();

        // Pass 1: tier-aware
        boolean foundTierLine = false;
        for (Text line : lines) {
            if (!line.getString().toLowerCase().contains("tier")) continue;
            foundTierLine = true;
            collectColorsAfterDot(line, colors);
        }

        if (foundTierLine) {
            return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
        }

        // Pass 2: fallback — all lines
        for (Text line : lines) {
            collectColorsAfterDot(line, colors);
        }

        return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
    }

    private static void collectColorsAfterDot(Text line, LinkedHashSet<Integer> colors) {
        boolean[] passed = {false};
        line.asOrderedText().accept((index, style, codePoint) -> {
            if (!passed[0]) {
                if (codePoint == '\u00B7') passed[0] = true;
                return true;
            }
            TextColor tc = style.getColor();
            if (tc != null && tc.getRgb() != WHITE) colors.add(tc.getRgb());
            return true;
        });
    }
}
```

---

## Task 3: Fix HandledScreenMixin call site

**Files:**
- Modify: `src/client/java/com/lumamc/sortmod/mixin/HandledScreenMixin.java`

- [ ] **Step 1: Update the `getColors` call to drop the two removed arguments**

In `onDrawSlot`, find:
```java
List<Integer> loreColors = LoreColorExtractor.getColors(slot.getStack(), config.loreColorLine, config.loreColorIgnoreText);
```
Replace with:
```java
List<Integer> loreColors = LoreColorExtractor.getColors(slot.getStack());
```

- [ ] **Step 2: Build to confirm Tasks 1–3 compile clean**

```bash
./gradlew compileClientJava 2>&1 | tail -20
```

Expected: `BUILD SUCCESSFUL` (or only deprecation warnings — no errors).

- [ ] **Step 3: Commit**

```bash
git add src/client/java/com/lumamc/sortmod/config/SortModConfig.java \
        src/client/java/com/lumamc/sortmod/util/LoreColorExtractor.java \
        src/client/java/com/lumamc/sortmod/mixin/HandledScreenMixin.java
git commit -m "refactor: remove loreColorLine and loreColorIgnoreText manual overrides"
```

---

## Task 4: Update en_us.json

**Files:**
- Modify: `src/main/resources/assets/sortmod/lang/en_us.json`

- [ ] **Step 1: Remove the 4 loreColorLine/loreColorIgnoreText keys and add 5 debug keys**

Replace the full file with:

```json
{
  "text.autoconfig.sortmod.title": "SortMod Configuration",
  "text.autoconfig.sortmod.option.enabled": "Enable Highlight",
  "text.autoconfig.sortmod.option.enabled.@Tooltip": "Toggle the custom item slot highlight on or off.",
  "text.autoconfig.sortmod.option.highlightColor": "Highlight Color (ARGB)",
  "text.autoconfig.sortmod.option.highlightColor.@Tooltip": "Color of the overlay as a 32-bit ARGB integer. Default: 0x60FFEE00.",
  "text.autoconfig.sortmod.option.borderAlpha": "Border Opacity (%)",
  "text.autoconfig.sortmod.option.borderAlpha.@Tooltip": "Opacity of the border highlight, 0–100%. Overrides the alpha channel from the color picker. Default: 38.",
  "text.autoconfig.sortmod.option.borderThickness": "Border Thickness (px)",
  "text.autoconfig.sortmod.option.borderThickness.@Tooltip": "Thickness of the border highlight in pixels. Range: 1–16. Default: 2.",
  "text.autoconfig.sortmod.option.detectByCustomName": "Detect by Custom Name",
  "text.autoconfig.sortmod.option.detectByCustomName.@Tooltip": "Highlight items that have a custom display name (CUSTOM_NAME component).",
  "text.autoconfig.sortmod.option.detectByCustomData": "Detect by Plugin Data",
  "text.autoconfig.sortmod.option.detectByCustomData.@Tooltip": "Highlight items with server plugin NBT data (CUSTOM_DATA component).",
  "text.autoconfig.sortmod.option.loreColorHighlight": "Lore Color Highlight",
  "text.autoconfig.sortmod.option.loreColorHighlight.@Tooltip": "Match the border color to the item's lore text color. Cycles through multiple colors if present.",
  "text.autoconfig.sortmod.option.colorCycleMs": "Color Cycle Speed (ms)",
  "text.autoconfig.sortmod.option.colorCycleMs.@Tooltip": "Milliseconds per color when cycling through multiple lore colors. Default: 1000 (1 second).",
  "text.sortmod.debug.title": "Lore Debug",
  "text.sortmod.debug.category": "Debug",
  "text.sortmod.debug.open": "Open Lore Debug",
  "text.sortmod.debug.copy": "Copy to Clipboard",
  "text.sortmod.debug.back": "Back"
}
```

- [ ] **Step 2: Commit**

```bash
git add src/main/resources/assets/sortmod/lang/en_us.json
git commit -m "lang: remove manual lore override keys, add debug screen keys"
```

---

## Task 5: Create LoreDebugScreen

**Files:**
- Create: `src/client/java/com/lumamc/sortmod/client/LoreDebugScreen.java`

- [ ] **Step 1: Create the file**

```java
package com.lumamc.sortmod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class LoreDebugScreen extends Screen {

    private final Screen parent;

    public LoreDebugScreen(Screen parent) {
        super(Text.translatable("text.sortmod.debug.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        LoreListWidget listWidget = new LoreListWidget(
                this.client, this.width, this.height - 64, 32, 11);
        for (String line : buildLoreLines()) {
            listWidget.addEntry(new LoreListWidget.LoreEntry(line));
        }
        this.addDrawableChild(listWidget);

        // Back — bottom left
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("text.sortmod.debug.back"),
                btn -> this.client.setScreen(parent))
            .dimensions(this.width / 2 - 155, this.height - 28, 150, 20)
            .build());

        // Copy — bottom right
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("text.sortmod.debug.copy"),
                btn -> this.client.keyboard.setClipboard(
                        String.join("\n", buildLoreLines())))
            .dimensions(this.width / 2 + 5, this.height - 28, 150, 20)
            .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFF);
    }

    /**
     * Builds one display line per lore line across all non-empty inventory slots.
     * Also called by the inline Copy button in ModMenuIntegration.
     *
     * Format:
     *   [Item Name]
     *     Line N: <plain text>    | #RRGGBB #RRGGBB …
     *     (no lore)
     */
    static List<String> buildLoreLines() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return List.of("(no player)");

        List<String> result = new ArrayList<>();
        var inventory = mc.player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) continue;

            result.add("[" + stack.getName().getString() + "]");

            LoreComponent loreComp = stack.get(DataComponentTypes.LORE);
            if (loreComp == null || loreComp.lines().isEmpty()) {
                result.add("  (no lore)");
            } else {
                int lineIdx = 1;
                for (Text loreLine : loreComp.lines()) {
                    // Collect every distinct color on this line (all characters, no filtering)
                    LinkedHashSet<Integer> lineColors = new LinkedHashSet<>();
                    loreLine.asOrderedText().accept((index, style, codePoint) -> {
                        TextColor tc = style.getColor();
                        if (tc != null) lineColors.add(tc.getRgb());
                        return true;
                    });

                    StringBuilder sb = new StringBuilder("  Line ")
                            .append(lineIdx).append(": ")
                            .append(loreLine.getString());

                    if (!lineColors.isEmpty()) {
                        sb.append("    |");
                        for (int rgb : lineColors) {
                            sb.append(String.format(" #%06X", rgb));
                        }
                    }
                    result.add(sb.toString());
                    lineIdx++;
                }
            }
            result.add(""); // blank separator between items
        }

        if (result.isEmpty()) result.add("(inventory is empty)");
        return result;
    }

    // Scrollable text list ---------------------------------------------------

    static class LoreListWidget extends EntryListWidget<LoreListWidget.LoreEntry> {

        LoreListWidget(MinecraftClient client, int width, int height, int y, int itemHeight) {
            super(client, width, height, y, itemHeight);
        }

        static class LoreEntry extends EntryListWidget.Entry<LoreEntry> {
            private final String text;

            LoreEntry(String text) {
                this.text = text;
            }

            @Override
            public void render(DrawContext context, int index, int y, int x,
                               int entryWidth, int entryHeight,
                               int mouseX, int mouseY, boolean hovered, float tickDelta) {
                context.drawTextWithShadow(
                        MinecraftClient.getInstance().textRenderer,
                        text, x + 4, y + 1, 0xFFFFFF);
            }

            @Override
            public List<? extends Element> children() { return List.of(); }

            @Override
            public List<? extends Selectable> selectableChildren() { return List.of(); }
        }
    }
}
```

- [ ] **Step 2: Build to confirm the new file compiles**

```bash
./gradlew compileClientJava 2>&1 | tail -20
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add src/client/java/com/lumamc/sortmod/client/LoreDebugScreen.java
git commit -m "feat: add LoreDebugScreen with scrollable lore list and clipboard copy"
```

---

## Task 6: Rewrite ModMenuIntegration with ConfigBuilder + debug buttons

**Files:**
- Modify: `src/client/java/com/lumamc/sortmod/client/ModMenuIntegration.java`

**Why ConfigBuilder instead of AutoConfigClient:** `AutoConfigClient.getConfigScreen()` returns a fully-built `Screen` with no hook points for injecting action buttons. `ConfigBuilder` lets us add `ActionButtonEntry` widgets to a "Debug" category alongside the regular config fields.

**`AbstractConfigListEntry` import:** The import used below is `me.shedaniel.clothconfig2.api.AbstractConfigListEntry`. If the compiler reports this package as missing, try `me.shedaniel.clothconfig2.gui.entries.AbstractConfigListEntry` instead (package location varies between Cloth Config versions).

**Note on `highlightColor`:** The mixin derives alpha from `borderAlpha`, so only the RGB component of `highlightColor` is ever used in rendering. `startColorField` (24-bit RGB) is the correct builder entry. On save, the alpha byte is zeroed (`& 0x00FFFFFF`); this has no effect on rendering behavior.

**Forward-reference holder:** The "Open Lore Debug" button lambda needs to pass the config screen as the parent. Since `builder.build()` creates the screen *after* all entries are added, a single-element `Screen[]` holder captures the reference; the lambda reads `screenHolder[0]` at click time (after `build()` has populated it).

- [ ] **Step 1: Replace ModMenuIntegration.java entirely**

```java
package com.lumamc.sortmod.client;

import com.lumamc.sortmod.config.SortModConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            SortModConfig cfg = AutoConfig.getConfigHolder(SortModConfig.class).getConfig();

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.translatable("text.autoconfig.sortmod.title"))
                    .setSavingRunnable(() -> AutoConfig.getConfigHolder(SortModConfig.class).save());

            ConfigEntryBuilder eb = builder.entryBuilder();

            // ── General ──────────────────────────────────────────────────────
            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));

            general.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.sortmod.option.enabled"), cfg.enabled)
                    .setDefaultValue(true)
                    .setTooltip(Text.translatable("text.autoconfig.sortmod.option.enabled.@Tooltip"))
                    .setSaveConsumer(v -> cfg.enabled = v)
                    .build());

            general.addEntry(eb.startColorField(
                            Text.translatable("text.autoconfig.sortmod.option.highlightColor"),
                            cfg.highlightColor & 0x00FFFFFF)
                    .setDefaultValue(0x00FFEE00)
                    .setTooltip(Text.translatable("text.autoconfig.sortmod.option.highlightColor.@Tooltip"))
                    .setSaveConsumer(v -> cfg.highlightColor = v & 0x00FFFFFF)
                    .build());

            general.addEntry(eb.startIntSlider(
                            Text.translatable("text.autoconfig.sortmod.option.borderAlpha"),
                            cfg.borderAlpha, 0, 100)
                    .setDefaultValue(38)
                    .setTooltip(Text.translatable("text.autoconfig.sortmod.option.borderAlpha.@Tooltip"))
                    .setSaveConsumer(v -> cfg.borderAlpha = v)
                    .build());

            general.addEntry(eb.startIntSlider(
                            Text.translatable("text.autoconfig.sortmod.option.borderThickness"),
                            cfg.borderThickness, 1, 16)
                    .setDefaultValue(2)
                    .setTooltip(Text.translatable("text.autoconfig.sortmod.option.borderThickness.@Tooltip"))
                    .setSaveConsumer(v -> cfg.borderThickness = v)
                    .build());

            // ── Detection ────────────────────────────────────────────────────
            ConfigCategory detection = builder.getOrCreateCategory(Text.literal("Detection"));

            detection.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.sortmod.option.detectByCustomName"),
                            cfg.detectByCustomName)
                    .setDefaultValue(true)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.sortmod.option.detectByCustomName.@Tooltip"))
                    .setSaveConsumer(v -> cfg.detectByCustomName = v)
                    .build());

            detection.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.sortmod.option.detectByCustomData"),
                            cfg.detectByCustomData)
                    .setDefaultValue(true)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.sortmod.option.detectByCustomData.@Tooltip"))
                    .setSaveConsumer(v -> cfg.detectByCustomData = v)
                    .build());

            // ── Highlight ────────────────────────────────────────────────────
            ConfigCategory highlight = builder.getOrCreateCategory(Text.literal("Highlight"));

            highlight.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.sortmod.option.loreColorHighlight"),
                            cfg.loreColorHighlight)
                    .setDefaultValue(false)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.sortmod.option.loreColorHighlight.@Tooltip"))
                    .setSaveConsumer(v -> cfg.loreColorHighlight = v)
                    .build());

            highlight.addEntry(eb.startIntSlider(
                            Text.translatable("text.autoconfig.sortmod.option.colorCycleMs"),
                            cfg.colorCycleMs, 100, 10000)
                    .setDefaultValue(1000)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.sortmod.option.colorCycleMs.@Tooltip"))
                    .setSaveConsumer(v -> cfg.colorCycleMs = v)
                    .build());

            // ── Debug ────────────────────────────────────────────────────────
            ConfigCategory debug = builder.getOrCreateCategory(
                    Text.translatable("text.sortmod.debug.category"));

            // The config screen must be built AFTER entries are added, but the
            // "Open Lore Debug" button needs a reference to it as parent.
            // Use a holder populated right after build().
            Screen[] screenHolder = new Screen[1];

            debug.addEntry(new ActionButtonEntry(
                    Text.translatable("text.sortmod.debug.open"),
                    btn -> MinecraftClient.getInstance().setScreen(
                            new LoreDebugScreen(screenHolder[0]))));

            debug.addEntry(new ActionButtonEntry(
                    Text.translatable("text.sortmod.debug.copy"),
                    btn -> MinecraftClient.getInstance().keyboard.setClipboard(
                            String.join("\n", LoreDebugScreen.buildLoreLines()))));

            Screen configScreen = builder.build();
            screenHolder[0] = configScreen;
            return configScreen;
        };
    }

    /**
     * A Cloth Config list entry that renders a single full-width action button.
     * It carries no config value — save() is a no-op.
     */
    private static final class ActionButtonEntry extends AbstractConfigListEntry<Void> {
        private final ButtonWidget button;

        ActionButtonEntry(Text label, ButtonWidget.PressAction action) {
            super(label, false);
            this.button = ButtonWidget.builder(label, action)
                    .dimensions(0, 0, 150, 20)
                    .build();
        }

        @Override public Void getValue() { return null; }
        @Override public Optional<Void> getDefaultValue() { return Optional.empty(); }
        @Override public void save() {}
        @Override public boolean isRequiresRestart() { return false; }
        @Override public List<? extends Element> children() { return List.of(button); }
        @Override public List<? extends Selectable> selectableChildren() { return List.of(button); }

        @Override
        public void render(DrawContext context, int index, int y, int x,
                           int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            button.setX(x + entryWidth / 2 - 75);
            button.setY(y);
            button.setWidth(Math.min(150, entryWidth - 20));
            button.render(context, mouseX, mouseY, tickDelta);
        }
    }
}
```

- [ ] **Step 2: Full build**

```bash
./gradlew build 2>&1 | tail -30
```

Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add src/client/java/com/lumamc/sortmod/client/ModMenuIntegration.java
git commit -m "feat: add lore debug buttons to config screen via ConfigBuilder"
```

---

## Task 7: Smoke test in dev client

- [ ] **Step 1: Launch dev client**

```bash
./gradlew runClient
```

- [ ] **Step 2: Verify config screen**
  - Open ModMenu → SortMod settings
  - Confirm all existing fields appear (General / Detection / Highlight categories)
  - Confirm "Debug" category exists with "Open Lore Debug" and "Copy to Clipboard" buttons

- [ ] **Step 3: Verify LoreDebugScreen**
  - Fill inventory with some items (including any with custom lore)
  - Click "Open Lore Debug"
  - Confirm each non-empty slot is listed, lore lines show plain text + `| #RRGGBB` hex colors
  - Items with no lore show `(no lore)`

- [ ] **Step 4: Verify clipboard copy (both paths)**
  - In `LoreDebugScreen`: click "Copy to Clipboard", paste into chat — confirm content matches what's displayed
  - Back in config screen: click "Copy to Clipboard" in the Debug category — confirm same output

- [ ] **Step 5: Verify Back button**
  - From `LoreDebugScreen`, click Back — returns to config screen without crash or black screen

- [ ] **Step 6: Verify existing highlight behavior is unaffected**
  - Open a chest with custom items — border highlight still renders correctly
  - Lore color cycling still works when `loreColorHighlight` is enabled

- [ ] **Step 7: Final build**

```bash
./gradlew build 2>&1 | tail -10
```

Expected: `BUILD SUCCESSFUL`, `build/libs/sortmod-1.0.0.jar` produced.
