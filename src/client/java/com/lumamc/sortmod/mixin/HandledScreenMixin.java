package com.lumamc.sortmod.mixin;

import com.lumamc.sortmod.config.SortModConfig;
import com.lumamc.sortmod.util.CustomItemDetector;
import com.lumamc.sortmod.util.LoreColorExtractor;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

    @Inject(method = "drawSlot", at = @At("RETURN"))
    private void onDrawSlot(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!CustomItemDetector.isCustomItem(slot.getStack())) {
            return;
        }

        SortModConfig config = AutoConfig.getConfigHolder(SortModConfig.class).getConfig();

        int color;
        if (config.loreColorHighlight) {
            List<Integer> loreColors = LoreColorExtractor.getColors(slot.getStack());
            int alpha = config.highlightColor & 0xFF000000;
            long cycleMs = Math.max(1, config.colorCycleMs);
            int N = loreColors.size();
            long tAbs = System.currentTimeMillis() % ((long) cycleMs * N);
            int idx = (int) (tAbs / cycleMs);
            float t = (tAbs % cycleMs) / (float) cycleMs;
            int rgb = lerpRgb(loreColors.get(idx), loreColors.get((idx + 1) % N), t);
            color = alpha | (rgb & 0x00FFFFFF);
        } else {
            color = config.highlightColor;
        }

        int x = slot.x;
        int y = slot.y;
        context.fill(x,      y,      x + 16, y + 2,  color); // top
        context.fill(x,      y + 14, x + 16, y + 16, color); // bottom
        context.fill(x,      y + 2,  x + 2,  y + 14, color); // left
        context.fill(x + 14, y + 2,  x + 16, y + 14, color); // right
    }

    private static int lerpRgb(int c1, int c2, float t) {
        int r = (int) (((c1 >> 16) & 0xFF) + t * (((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)));
        int g = (int) (((c1 >>  8) & 0xFF) + t * (((c2 >>  8) & 0xFF) - ((c1 >>  8) & 0xFF)));
        int b = (int) ((c1        & 0xFF)  + t * ((c2        & 0xFF)  - (c1        & 0xFF)));
        return (r << 16) | (g << 8) | b;
    }
}
