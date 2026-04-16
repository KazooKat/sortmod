package com.lumamc.customitemhighlighter.util;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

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

        if (config.detectByCustomName && stack.get(DataComponents.CUSTOM_NAME) != null) {
            return true;
        }

        if (config.detectByCustomData) {
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData != null && !customData.isEmpty()) {
                return true;
            }
        }

        return false;
    }
}
