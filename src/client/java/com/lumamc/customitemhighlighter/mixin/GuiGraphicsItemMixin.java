package com.lumamc.customitemhighlighter.mixin;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig.OutlineMode;
import com.lumamc.customitemhighlighter.render.SilhouettePipeline;
import com.lumamc.customitemhighlighter.util.CustomItemDetector;
import com.lumamc.customitemhighlighter.util.LoreColorExtractor;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsItemMixin {

    private static final RandomSource cih$RANDOM = RandomSource.create();
    private static final ThreadLocal<ItemStackRenderState> cih$STATE =
            ThreadLocal.withInitial(ItemStackRenderState::new);

    @Inject(
        method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
        at = @At("HEAD")
    )
    private void cih$onItem(LivingEntity entity, Level level, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        if (!CustomItemDetector.isCustomItem(stack)) {
            return;
        }

        CustomItemHighlighterConfig config = AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();
        int color = cih$color(stack, config);
        int thickness = config.borderThickness;
        GuiGraphicsExtractor gfx = (GuiGraphicsExtractor) (Object) this;

        if (config.outlineMode == OutlineMode.SILHOUETTE) {
            cih$silhouette(gfx, stack, x, y, color, thickness);
        } else {
            cih$rectangle(gfx, x, y, color, thickness);
        }
    }

    private static int cih$color(ItemStack stack, CustomItemHighlighterConfig config) {
        int alpha = Math.round(config.borderAlpha / 100.0f * 255) << 24;
        if (config.loreColorHighlight) {
            List<Integer> loreColors = LoreColorExtractor.getColors(stack);
            long cycleMs = Math.max(1, config.colorCycleMs);
            int n = loreColors.size();
            long tAbs = System.currentTimeMillis() % ((long) cycleMs * n);
            int idx = (int) (tAbs / cycleMs);
            float lerp = (tAbs % cycleMs) / (float) cycleMs;
            int rgb = lerpRgb(loreColors.get(idx), loreColors.get((idx + 1) % n), lerp);
            return alpha | (rgb & 0x00FFFFFF);
        }
        return alpha | (config.highlightColor & 0x00FFFFFF);
    }

    private static void cih$rectangle(GuiGraphicsExtractor gfx, int x, int y, int color, int t) {
        gfx.fill(x,          y,          x + 16,     y + t,      color);
        gfx.fill(x,          y + 16 - t, x + 16,     y + 16,     color);
        gfx.fill(x,          y + t,      x + t,      y + 16 - t, color);
        gfx.fill(x + 16 - t, y + t,      x + 16,     y + 16 - t, color);
    }

    private static void cih$silhouette(GuiGraphicsExtractor gfx, ItemStack stack, int x, int y, int color, int t) {
        TextureAtlasSprite sprite = cih$getSprite(stack);
        if (sprite == null) {
            cih$rectangle(gfx, x, y, color, t);
            return;
        }
        int[][] offs = {
            {-t,  0}, { t,  0}, { 0, -t}, { 0,  t},
            {-t, -t}, { t, -t}, {-t,  t}, { t,  t},
        };
        for (int[] o : offs) {
            gfx.blitSprite(SilhouettePipeline.PIPELINE, sprite, x + o[0], y + o[1], 16, 16, color);
        }
    }

    private static TextureAtlasSprite cih$getSprite(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        ItemStackRenderState state = cih$STATE.get();
        state.clear();
        mc.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, null, 0);
        Material.Baked material = state.pickParticleMaterial(cih$RANDOM);
        return material != null ? material.sprite() : null;
    }

    private static int lerpRgb(int c1, int c2, float t) {
        int r = (int) (((c1 >> 16) & 0xFF) + t * (((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)));
        int g = (int) (((c1 >>  8) & 0xFF) + t * (((c2 >>  8) & 0xFF) - ((c1 >>  8) & 0xFF)));
        int b = (int) ((c1        & 0xFF)  + t * ((c2        & 0xFF)  - (c1        & 0xFF)));
        return (r << 16) | (g << 8) | b;
    }
}
