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
