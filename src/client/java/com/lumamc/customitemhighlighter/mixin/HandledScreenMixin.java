package com.lumamc.customitemhighlighter.mixin;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import com.lumamc.customitemhighlighter.util.CustomItemDetector;
import com.lumamc.customitemhighlighter.util.LoreColorExtractor;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void onExtractSlot(GuiGraphicsExtractor guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!CustomItemDetector.isCustomItem(slot.getItem())) {
            return;
        }

        CustomItemHighlighterConfig config = AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();

        int alpha = Math.round(config.borderAlpha / 100.0f * 255) << 24;

        int color;
        if (config.loreColorHighlight) {
            List<Integer> loreColors = LoreColorExtractor.getColors(slot.getItem());
            long cycleMs = Math.max(1, config.colorCycleMs);
            int N = loreColors.size();
            long tAbs = System.currentTimeMillis() % ((long) cycleMs * N);
            int idx = (int) (tAbs / cycleMs);
            float lerp = (tAbs % cycleMs) / (float) cycleMs;
            int rgb = lerpRgb(loreColors.get(idx), loreColors.get((idx + 1) % N), lerp);
            color = alpha | (rgb & 0x00FFFFFF);
        } else {
            color = alpha | (config.highlightColor & 0x00FFFFFF);
        }

        int x = slot.x;
        int y = slot.y;
        int bw = config.borderThickness;
        guiGraphics.fill(x,           y,            x + 16, y + bw,       color); // top
        guiGraphics.fill(x,           y + 16 - bw,  x + 16, y + 16,       color); // bottom
        guiGraphics.fill(x,           y + bw,        x + bw, y + 16 - bw, color); // left
        guiGraphics.fill(x + 16 - bw, y + bw,        x + 16, y + 16 - bw, color); // right
    }

    private static int lerpRgb(int c1, int c2, float t) {
        int r = (int) (((c1 >> 16) & 0xFF) + t * (((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)));
        int g = (int) (((c1 >>  8) & 0xFF) + t * (((c2 >>  8) & 0xFF) - ((c1 >>  8) & 0xFF)));
        int b = (int) ((c1        & 0xFF)  + t * ((c2        & 0xFF)  - (c1        & 0xFF)));
        return (r << 16) | (g << 8) | b;
    }
}
