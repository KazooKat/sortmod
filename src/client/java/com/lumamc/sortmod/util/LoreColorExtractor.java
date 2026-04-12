package com.lumamc.sortmod.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.util.ArrayList;
import java.util.List;

public final class LoreColorExtractor {

    private static final int WHITE = 0xFFFFFF;

    private LoreColorExtractor() {}

    /**
     * Returns distinct non-white RGB colors from the item's lore, in first-seen order.
     * Returns [0xFFFFFF] if no non-white colors are found or lore is absent.
     */
    public static List<Integer> getColors(ItemStack stack) {
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) {
            return List.of(WHITE);
        }

        List<Integer> colors = new ArrayList<>();
        for (Text line : lore.lines()) {
            collectColors(line, colors);
        }

        return colors.isEmpty() ? List.of(WHITE) : colors;
    }

    private static void collectColors(Text text, List<Integer> colors) {
        TextColor textColor = text.getStyle().getColor();
        if (textColor != null) {
            int rgb = textColor.getRgb();
            if (rgb != WHITE && !colors.contains(rgb)) {
                colors.add(rgb);
            }
        }
        for (Text sibling : text.getSiblings()) {
            collectColors(sibling, colors);
        }
    }
}
