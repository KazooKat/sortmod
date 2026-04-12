package com.lumamc.sortmod.util;

import com.lumamc.sortmod.config.SortModConfig;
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

        SortModConfig config = AutoConfig.getConfigHolder(SortModConfig.class).getConfig();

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
