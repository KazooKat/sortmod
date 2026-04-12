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
     * Returns distinct non-white RGB colors from lore text that appears after the
     * middle-dot separator (·, U+00B7) on each lore line, in first-seen order.
     * Returns [0xFFFFFF] if no such colors are found or lore is absent.
     */
    public static List<Integer> getColors(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return List.of(WHITE);
        }

        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) {
            return List.of(WHITE);
        }

        LinkedHashSet<Integer> colors = new LinkedHashSet<>();
        for (Text line : lore.lines()) {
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
