package com.lumamc.customitemhighlighter.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.LinkedHashSet;
import java.util.List;

public final class LoreColorExtractor {

    private static final int WHITE = 0xFFFFFF;

    private LoreColorExtractor() {}

    /**
     * Returns distinct non-white RGB colors for highlight purposes, in first-seen order.
     *
     * <p>If the second-to-last lore line contains "tier" (case-insensitive), collects
     * non-white colors from the alphanumeric characters on that line after stripping
     * the word "tier", spaces, and non-alphanumeric symbols.
     *
     * <p>Falls back to the first non-white color in the item's display name.
     *
     * <p>Returns an empty list when no non-white colors are found, so the caller
     * can fall back to the configured highlight color.
     */
    public static List<Integer> getColors(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return List.of();

        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore != null) {
            List<Component> lines = lore.lines();
            if (lines.size() >= 2) {
                Component tierLine = lines.get(lines.size() - 2);
                if (tierLine.getString().toLowerCase().contains("tier")) {
                    LinkedHashSet<Integer> colors = new LinkedHashSet<>();
                    collectColorsStrippingTier(tierLine, colors);
                    if (!colors.isEmpty()) return List.copyOf(colors);
                }
            }
        }

        // Fallback: first color from item display name
        LinkedHashSet<Integer> nameColors = new LinkedHashSet<>();
        collectFirstNameColor(stack.getHoverName(), nameColors);
        return List.copyOf(nameColors);
    }

    private static void collectColorsStrippingTier(Component line, LinkedHashSet<Integer> colors) {
        String raw = line.getString();
        String lower = raw.toLowerCase();
        boolean[] skip = new boolean[raw.length()];

        // Mark all "tier" occurrences as positions to skip
        int i = lower.indexOf("tier");
        while (i >= 0) {
            for (int j = i; j < i + 4 && j < skip.length; j++) skip[j] = true;
            i = lower.indexOf("tier", i + 4);
        }

        int[] pos = {0};
        line.getVisualOrderText().accept((index, style, codePoint) -> {
            // advance by UTF-16 unit count so p stays aligned with skip[]
            // (raw-string indices) when the line contains surrogate pairs
            int p = pos[0];
            pos[0] += Character.charCount(codePoint);
            if (p < skip.length && skip[p]) return true;        // part of "tier"
            if (!Character.isLetterOrDigit(codePoint)) return true; // space / symbol
            TextColor tc = style.getColor();
            if (tc != null && tc.getValue() != WHITE) colors.add(tc.getValue());
            return true;
        });
    }

    private static void collectFirstNameColor(Component name, LinkedHashSet<Integer> colors) {
        name.getVisualOrderText().accept((index, style, codePoint) -> {
            TextColor tc = style.getColor();
            if (tc != null && tc.getValue() != WHITE) {
                colors.add(tc.getValue());
                return false; // stop after first color
            }
            return true;
        });
    }
}
