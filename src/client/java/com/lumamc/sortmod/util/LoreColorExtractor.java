package com.lumamc.sortmod.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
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
     * <p>Strategy:
     * <ol>
     *   <li>If any lore line contains "tier" (case-insensitive), collect non-white colors
     *       starting at the first color change that occurs after the word "tier".</li>
     *   <li>Otherwise, fall back to the original behavior: collect non-white colors that
     *       appear after the middle-dot separator (·, U+00B7) on each lore line.</li>
     * </ol>
     * Returns {@code [0xFFFFFF]} if no non-white colors are found or lore is absent.
     */
    public static List<Integer> getColors(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return List.of(WHITE);

        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return List.of(WHITE);

        List<Text> lines = lore.lines();
        LinkedHashSet<Integer> colors = new LinkedHashSet<>();

        // Pass 1: tier-aware extraction
        boolean foundTierLine = false;
        for (Text line : lines) {
            String lowerLine = line.getString().toLowerCase();
            if (!lowerLine.contains("tier")) continue;

            foundTierLine = true;
            int tierEnd = lowerLine.indexOf("tier") + 4;
            int[] refColor = {-1};
            boolean[] collecting = {false};

            line.asOrderedText().accept((index, style, codePoint) -> {
                if (index < tierEnd) return true;
                TextColor tc = style.getColor();
                int rgb = tc != null ? tc.getRgb() : WHITE;
                if (refColor[0] == -1) {
                    refColor[0] = rgb; // capture color immediately after "tier"
                    return true;
                }
                if (!collecting[0]) {
                    if (rgb != refColor[0]) collecting[0] = true;
                }
                if (collecting[0] && rgb != WHITE) colors.add(rgb);
                return true;
            });
        }

        if (foundTierLine) {
            return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
        }

        // Pass 2: fallback — colors after middle-dot separator
        for (Text line : lines) {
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

        return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
    }
}
