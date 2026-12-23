package com.lumamc.customitemhighlighter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class LoreDebugScreen extends Screen {

    /** Opaque white. Text colors are ARGB: an alpha byte of 0 makes the text draw call a no-op. */
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private final Screen parent;

    public LoreDebugScreen(Screen parent) {
        super(Component.translatable("text.custom-item-highlighter.debug.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        LoreListWidget listWidget = new LoreListWidget(
                this.minecraft, this.width, this.height - 64, 32, 11);
        for (String line : buildLoreLines()) {
            listWidget.addLine(new LoreListWidget.LoreEntry(line));
        }
        this.addRenderableWidget(listWidget);

        // Back — bottom left
        this.addRenderableWidget(Button.builder(
                Component.translatable("text.custom-item-highlighter.debug.back"),
                btn -> this.minecraft.gui.setScreen(parent))
            .bounds(this.width / 2 - 155, this.height - 28, 150, 20)
            .build());

        // Copy — bottom right
        this.addRenderableWidget(Button.builder(
                Component.translatable("text.custom-item-highlighter.debug.copy"),
                btn -> this.minecraft.keyboardHandler.setClipboard(
                        String.join("\n", buildLoreLines())))
            .bounds(this.width / 2 + 5, this.height - 28, 150, 20)
            .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        super.extractRenderState(guiGraphics);
        guiGraphics.centeredText(this.font, this.title, this.width / 2, 12, TEXT_COLOR);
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
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return List.of("(no player)");

        List<String> result = new ArrayList<>();
        var inventory = mc.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;

            result.add("[" + stack.getHoverName().getString() + "]");

            ItemLore loreComp = stack.get(DataComponents.LORE);
            if (loreComp == null || loreComp.lines().isEmpty()) {
                result.add("  (no lore)");
            } else {
                int lineIdx = 1;
                for (Component loreLine : loreComp.lines()) {
                    // Collect every distinct color on this line (all characters, no filtering)
                    LinkedHashSet<Integer> lineColors = new LinkedHashSet<>();
                    loreLine.getVisualOrderText().accept((index, style, codePoint) -> {
                        TextColor tc = style.getColor();
                        if (tc != null) lineColors.add(tc.getValue());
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

    static class LoreListWidget extends ObjectSelectionList<LoreListWidget.LoreEntry> {

        LoreListWidget(Minecraft minecraft, int width, int height, int y, int itemHeight) {
            super(minecraft, width, height, y, itemHeight);
        }

        void addLine(LoreEntry entry) {
            this.addEntry(entry);
        }

        static class LoreEntry extends ObjectSelectionList.Entry<LoreEntry> {
            private final String text;

            LoreEntry(String text) {
                this.text = text;
            }

            @Override
            public void extractContent(GuiGraphicsExtractor guiGraphics, boolean hovered) {
                guiGraphics.text(
                        Minecraft.getInstance().font,
                        text, getX() + 4, getY() + 1, TEXT_COLOR);
            }

            @Override
            public Component getNarration() {
                return Component.literal(text);
            }
        }
    }
}
