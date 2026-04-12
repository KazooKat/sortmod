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
     * Returns distinct non-white RGB colors from the item's lore, in first-seen order.
     * Returns [0xFFFFFF] if no non-white colors are found or lore is absent.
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
            collectColors(line, colors);
        }

        return colors.isEmpty() ? List.of(WHITE) : List.copyOf(colors);
    }

    private static void collectColors(Text text, LinkedHashSet<Integer> colors) {
        TextColor textColor = text.getStyle().getColor();
        if (textColor != null) {
            int rgb = textColor.getRgb();
            if (rgb != WHITE) {
                colors.add(rgb);
            }
        }
        for (Text sibling : text.getSiblings()) {
            collectColors(sibling, colors);
        }
    }
}
