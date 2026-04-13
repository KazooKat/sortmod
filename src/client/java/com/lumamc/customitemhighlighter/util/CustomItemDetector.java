package com.lumamc.customitemhighlighter.util;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;

public final class CustomItemDetector {

    private CustomItemDetector() {}

    public static boolean isCustomItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        CustomItemHighlighterConfig config = AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();

        if (!config.enabled) {
            return false;
        }

        if (config.detectByCustomName && stack.get(DataComponentTypes.CUSTOM_NAME) != null) {
            return true;
        }

        if (config.detectByCustomData) {
            NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
            if (customData != null && !customData.isEmpty()) {
                return true;
            }
        }

        return false;
    }
}
