package com.lumamc.customitemhighlighter.mixin;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import com.lumamc.customitemhighlighter.util.CustomItemDetector;
import com.lumamc.customitemhighlighter.util.LoreColorExtractor;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DrawContext.class)
public abstract class DrawContextItemMixin {

    @Inject(
        method = "drawItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;III)V",
        at = @At("HEAD")
    )
    private void cih$onDrawItem(LivingEntity entity, World world, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        if (!CustomItemDetector.isCustomItem(stack)) {
            return;
        }

        CustomItemHighlighterConfig config = AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();

        int alpha = Math.round(config.borderAlpha / 100.0f * 255) << 24;

        int color;
        if (config.loreColorHighlight) {
            List<Integer> loreColors = LoreColorExtractor.getColors(stack);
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

        int t = config.borderThickness;
        DrawContext ctx = (DrawContext) (Object) this;
        ctx.fill(x,         y,          x + 16,     y + t,      color); // top
        ctx.fill(x,         y + 16 - t, x + 16,     y + 16,     color); // bottom
        ctx.fill(x,         y + t,      x + t,      y + 16 - t, color); // left
        ctx.fill(x + 16 - t, y + t,     x + 16,     y + 16 - t, color); // right
    }

    private static int lerpRgb(int c1, int c2, float t) {
        int r = (int) (((c1 >> 16) & 0xFF) + t * (((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)));
        int g = (int) (((c1 >>  8) & 0xFF) + t * (((c2 >>  8) & 0xFF) - ((c1 >>  8) & 0xFF)));
        int b = (int) ((c1        & 0xFF)  + t * ((c2        & 0xFF)  - (c1        & 0xFF)));
        return (r << 16) | (g << 8) | b;
    }
}
