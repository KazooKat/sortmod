package com.lumamc.customitemhighlighter.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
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
        super(Text.translatable("text.custom-item-highlighter.debug.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        LoreListWidget listWidget = new LoreListWidget(
                this.client, this.width, this.height - 64, 32, 11);
        for (String line : buildLoreLines()) {
            listWidget.addLine(new LoreListWidget.LoreEntry(line));
        }
        this.addDrawableChild(listWidget);

        // Back — bottom left
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("text.custom-item-highlighter.debug.back"),
                btn -> this.client.setScreen(parent))
            .dimensions(this.width / 2 - 155, this.height - 28, 150, 20)
            .build());

        // Copy — bottom right
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("text.custom-item-highlighter.debug.copy"),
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

        void addLine(LoreEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public void appendClickableNarrations(NarrationMessageBuilder builder) {
            // no narration needed for this debug list
        }

        static class LoreEntry extends EntryListWidget.Entry<LoreEntry> {
            private final String text;

            LoreEntry(String text) {
                this.text = text;
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float tickDelta) {
                context.drawTextWithShadow(
                        MinecraftClient.getInstance().textRenderer,
                        text, getX() + 4, getY() + 1, 0xFFFFFF);
            }
        }
    }
}
