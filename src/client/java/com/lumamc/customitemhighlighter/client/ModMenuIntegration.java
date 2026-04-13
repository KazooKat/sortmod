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
            CustomItemHighlighterConfig cfg = AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.translatable("text.autoconfig.custom-item-highlighter.title"))
                    .setSavingRunnable(() -> AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).save());

            ConfigEntryBuilder eb = builder.entryBuilder();

            // ── General ──────────────────────────────────────────────────────
            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));

            general.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.enabled"), cfg.enabled)
                    .setDefaultValue(true)
                    .setTooltip(Text.translatable("text.autoconfig.custom-item-highlighter.option.enabled.@Tooltip"))
                    .setSaveConsumer(v -> cfg.enabled = v)
                    .build());

            general.addEntry(eb.startColorField(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.highlightColor"),
                            cfg.highlightColor & 0x00FFFFFF)
                    .setDefaultValue(0x00FFEE00)
                    .setTooltip(Text.translatable("text.autoconfig.custom-item-highlighter.option.highlightColor.@Tooltip"))
                    .setSaveConsumer(v -> cfg.highlightColor = v & 0x00FFFFFF)
                    .build());

            general.addEntry(eb.startIntSlider(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.borderAlpha"),
                            cfg.borderAlpha, 0, 100)
                    .setDefaultValue(38)
                    .setTooltip(Text.translatable("text.autoconfig.custom-item-highlighter.option.borderAlpha.@Tooltip"))
                    .setSaveConsumer(v -> cfg.borderAlpha = v)
                    .build());

            general.addEntry(eb.startIntSlider(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.borderThickness"),
                            cfg.borderThickness, 1, 16)
                    .setDefaultValue(2)
                    .setTooltip(Text.translatable("text.autoconfig.custom-item-highlighter.option.borderThickness.@Tooltip"))
                    .setSaveConsumer(v -> cfg.borderThickness = v)
                    .build());

            // ── Detection ────────────────────────────────────────────────────
            ConfigCategory detection = builder.getOrCreateCategory(Text.literal("Detection"));

            detection.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.detectByCustomName"),
                            cfg.detectByCustomName)
                    .setDefaultValue(true)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.custom-item-highlighter.option.detectByCustomName.@Tooltip"))
                    .setSaveConsumer(v -> cfg.detectByCustomName = v)
                    .build());

            detection.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.detectByCustomData"),
                            cfg.detectByCustomData)
                    .setDefaultValue(true)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.custom-item-highlighter.option.detectByCustomData.@Tooltip"))
                    .setSaveConsumer(v -> cfg.detectByCustomData = v)
                    .build());

            // ── Highlight ────────────────────────────────────────────────────
            ConfigCategory highlight = builder.getOrCreateCategory(Text.literal("Highlight"));

            highlight.addEntry(eb.startBooleanToggle(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.loreColorHighlight"),
                            cfg.loreColorHighlight)
                    .setDefaultValue(false)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.custom-item-highlighter.option.loreColorHighlight.@Tooltip"))
                    .setSaveConsumer(v -> cfg.loreColorHighlight = v)
                    .build());

            highlight.addEntry(eb.startIntSlider(
                            Text.translatable("text.autoconfig.custom-item-highlighter.option.colorCycleMs"),
                            cfg.colorCycleMs, 100, 10000)
                    .setDefaultValue(1000)
                    .setTooltip(Text.translatable(
                            "text.autoconfig.custom-item-highlighter.option.colorCycleMs.@Tooltip"))
                    .setSaveConsumer(v -> cfg.colorCycleMs = v)
                    .build());

            // ── Debug ────────────────────────────────────────────────────────
            ConfigCategory debug = builder.getOrCreateCategory(
                    Text.translatable("text.custom-item-highlighter.debug.category"));

            // Forward-reference holder: builder.build() creates the screen after all entries
            // are added. The lambda captures the holder and reads it at click time.
            Screen[] screenHolder = new Screen[1];

            debug.addEntry(new ActionButtonEntry(
                    Text.translatable("text.custom-item-highlighter.debug.open"),
                    btn -> MinecraftClient.getInstance().setScreen(
                            new LoreDebugScreen(screenHolder[0]))));

            debug.addEntry(new ActionButtonEntry(
                    Text.translatable("text.custom-item-highlighter.debug.copy"),
                    btn -> MinecraftClient.getInstance().keyboard.setClipboard(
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
        @Override public List<? extends Selectable> narratables() { return List.of(button); }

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
