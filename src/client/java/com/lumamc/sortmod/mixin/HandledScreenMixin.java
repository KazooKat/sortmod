package com.lumamc.sortmod.mixin;

import com.lumamc.sortmod.config.SortModConfig;
import com.lumamc.sortmod.util.CustomItemDetector;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

    @Shadow
    protected int x;

    @Shadow
    protected int y;

    @Inject(method = "drawSlot", at = @At("RETURN"))
    private void onDrawSlot(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!CustomItemDetector.isCustomItem(slot.getStack())) {
            return;
        }

        SortModConfig config = AutoConfig.getConfigHolder(SortModConfig.class).getConfig();
        int slotX = this.x + slot.x;
        int slotY = this.y + slot.y;
        context.fill(slotX, slotY, slotX + 16, slotY + 16, config.highlightColor);
    }
}
