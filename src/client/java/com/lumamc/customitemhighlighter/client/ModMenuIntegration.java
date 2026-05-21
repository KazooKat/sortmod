package com.lumamc.customitemhighlighter.client;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            CustomItemHighlighterConfig cfg = AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.translatable("text.autoconfig.custom-item-highlighter.title"))
                    .setSavingRunnable(() -> AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).save());

            ConfigEntryBuilder eb = builder.entryBuilder();

            // ── General ──────────────────────────────────────────────────────
            ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));

            general.addEntry(eb.startBooleanToggle(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.enabled"), cfg.enabled)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable("text.autoconfig.custom-item-highlighter.option.enabled.@Tooltip"))
                    .setSaveConsumer(v -> cfg.enabled = v)
                    .build());

            general.addEntry(eb.startEnumSelector(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.outlineMode"),
                            CustomItemHighlighterConfig.OutlineMode.class, cfg.outlineMode)
                    .setDefaultValue(CustomItemHighlighterConfig.OutlineMode.RECTANGLE)
                    .setTooltip(Component.translatable("text.autoconfig.custom-item-highlighter.option.outlineMode.@Tooltip"))
                    .setEnumNameProvider(e -> Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.outlineMode." + ((Enum<?>) e).name()))
                    .setSaveConsumer(v -> cfg.outlineMode = v)
                    .build());

            // ── Outline ──────────────────────────────────────────────────────
            ConfigCategory outline = builder.getOrCreateCategory(Component.literal("Outline"));

            outline.addEntry(eb.startIntSlider(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.borderThickness"),
                            cfg.borderThickness, 1, 16)
                    .setDefaultValue(2)
                    .setTooltip(Component.translatable("text.autoconfig.custom-item-highlighter.option.borderThickness.@Tooltip"))
                    .setSaveConsumer(v -> cfg.borderThickness = v)
                    .build());

            outline.addEntry(eb.startEnumSelector(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.outlineSharpness"),
                            CustomItemHighlighterConfig.SharpnessMode.class, cfg.outlineSharpness)
                    .setDefaultValue(CustomItemHighlighterConfig.SharpnessMode.MEDIUM)
                    .setTooltip(Component.translatable("text.autoconfig.custom-item-highlighter.option.outlineSharpness.@Tooltip"))
                    .setEnumNameProvider(e -> Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.outlineSharpness." + ((Enum<?>) e).name()))
                    .setSaveConsumer(v -> cfg.outlineSharpness = v)
                    .build());

            outline.addEntry(eb.startBooleanToggle(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.scaleToBlockModel"),
                            cfg.scaleToBlockModel)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.scaleToBlockModel.@Tooltip"))
                    .setSaveConsumer(v -> cfg.scaleToBlockModel = v)
                    .build());

            outline.addEntry(eb.startBooleanToggle(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.clipToSlot"),
                            cfg.clipToSlot)
                    .setDefaultValue(false)
                    .setTooltip(Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.clipToSlot.@Tooltip"))
                    .setSaveConsumer(v -> cfg.clipToSlot = v)
                    .build());

            // ── Color ────────────────────────────────────────────────────────
            ConfigCategory color = builder.getOrCreateCategory(Component.literal("Color"));

            color.addEntry(eb.startColorField(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.highlightColor"),
                            cfg.highlightColor & 0x00FFFFFF)
                    .setDefaultValue(0x00FFEE00)
                    .setTooltip(Component.translatable("text.autoconfig.custom-item-highlighter.option.highlightColor.@Tooltip"))
                    .setSaveConsumer(v -> cfg.highlightColor = v & 0x00FFFFFF)
                    .build());

            color.addEntry(eb.startIntSlider(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.borderAlpha"),
                            cfg.borderAlpha, 0, 100)
                    .setDefaultValue(38)
                    .setTooltip(Component.translatable("text.autoconfig.custom-item-highlighter.option.borderAlpha.@Tooltip"))
                    .setSaveConsumer(v -> cfg.borderAlpha = v)
                    .build());

            color.addEntry(eb.startBooleanToggle(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.loreColorHighlight"),
                            cfg.loreColorHighlight)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.loreColorHighlight.@Tooltip"))
                    .setSaveConsumer(v -> cfg.loreColorHighlight = v)
                    .build());

            color.addEntry(eb.startIntSlider(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.colorCycleMs"),
                            cfg.colorCycleMs, 100, 10000)
                    .setDefaultValue(1000)
                    .setTooltip(Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.colorCycleMs.@Tooltip"))
                    .setSaveConsumer(v -> cfg.colorCycleMs = v)
                    .build());

            // ── Detection ────────────────────────────────────────────────────
            ConfigCategory detection = builder.getOrCreateCategory(Component.literal("Detection"));

            detection.addEntry(eb.startBooleanToggle(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.detectByCustomName"),
                            cfg.detectByCustomName)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.detectByCustomName.@Tooltip"))
                    .setSaveConsumer(v -> cfg.detectByCustomName = v)
                    .build());

            detection.addEntry(eb.startBooleanToggle(
                            Component.translatable("text.autoconfig.custom-item-highlighter.option.detectByCustomData"),
                            cfg.detectByCustomData)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable(
                            "text.autoconfig.custom-item-highlighter.option.detectByCustomData.@Tooltip"))
                    .setSaveConsumer(v -> cfg.detectByCustomData = v)
                    .build());

            // ── Debug ────────────────────────────────────────────────────────
            ConfigCategory debug = builder.getOrCreateCategory(
                    Component.translatable("text.custom-item-highlighter.debug.category"));

            // Forward-reference holder: builder.build() creates the screen after all entries
            // are added. The lambda captures the holder and reads it at click time.
            Screen[] screenHolder = new Screen[1];

            debug.addEntry(new ActionButtonEntry(
                    Component.translatable("text.custom-item-highlighter.debug.open"),
                    btn -> Minecraft.getInstance().setScreen(
                            new LoreDebugScreen(screenHolder[0]))));

            debug.addEntry(new ActionButtonEntry(
                    Component.translatable("text.custom-item-highlighter.debug.copy"),
                    btn -> Minecraft.getInstance().keyboardHandler.setClipboard(
                            String.join("\n", LoreDebugScreen.buildLoreLines()))));

            Screen configScreen = builder.build();
            screenHolder[0] = configScreen;
            return configScreen;
        };
    }

    /**
     * A Cloth Config list entry that renders a single centered action button.
     * It carries no config value — save() is a no-op.
     */
    private static final class ActionButtonEntry extends AbstractConfigListEntry<Void> {
        private final Button button;

        ActionButtonEntry(Component label, Button.OnPress action) {
            super(label, false);
            this.button = Button.builder(label, action)
                    .bounds(0, 0, 150, 20)
                    .build();
        }

        @Override public Void getValue() { return null; }
        @Override public Optional<Void> getDefaultValue() { return Optional.empty(); }
        @Override public void save() {}
        @Override public boolean isRequiresRestart() { return false; }
        @Override public List<? extends GuiEventListener> children() { return List.of(button); }
        @Override public List<? extends NarratableEntry> narratables() { return List.of(button); }

        @Override
        public void extractRenderState(GuiGraphicsExtractor guiGraphics, int index, int y, int x,
                                       int entryWidth, int entryHeight,
                                       int mouseX, int mouseY, boolean hovered, float tickDelta) {
            button.setX(x + entryWidth / 2 - 75);
            button.setY(y);
            button.setWidth(Math.min(150, entryWidth - 20));
            button.extractRenderState(guiGraphics, mouseX, mouseY, tickDelta);
        }
    }
}
