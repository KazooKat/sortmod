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
     * <p>When {@code manualLine > 0}, uses that specific 1-indexed lore line directly.
     *
     * <p>When {@code manualLine == 0} (auto mode):
     * <ol>
     *   <li>If any lore line contains "tier" (case-insensitive) and does not contain
     *       {@code ignoreText} (when non-empty), collect non-white colors after the
     *       · separator on that line.</li>
     *   <li>Otherwise, fall back to collecting non-white colors after the · separator
     *       on any lore line that does not contain {@code ignoreText}.</li>
     * </ol>
     * Returns {@code [0xFFFFFF]} if no non-white colors are found or lore is absent.
     */
    public static List<Integer> getColors(ItemStack stack, int manualLine, String ignoreText) {
        if (stack == null || stack.isEmpty()) return List.of(WHITE);

        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return List.of(WHITE);

        List<Text> lines = lore.lines();
        LinkedHashSet<Integer> colors = new LinkedHashSet<>();

        // Manual mode: use the specific 1-indexed lore line
        if (manualLine > 0) {
            int idx = manualLine - 1;
            if (idx >= lines.size()) return List.of(WHITE);
            collectColorsAfterDot(lines.get(idx), colors);
            return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
        }

        // Auto mode — Pass 1: tier-aware, skipping lines that contain ignoreText
        boolean foundTierLine = false;
        for (Text line : lines) {
            String plain = line.getString();
            if (!plain.toLowerCase().contains("tier")) continue;
            if (!ignoreText.isEmpty() && plain.contains(ignoreText)) continue;

            foundTierLine = true;
            collectColorsAfterDot(line, colors);
        }

        if (foundTierLine) {
            return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
        }

        // Auto mode — Pass 2: fallback, skipping lines that contain ignoreText
        for (Text line : lines) {
            if (!ignoreText.isEmpty() && line.getString().contains(ignoreText)) continue;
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
