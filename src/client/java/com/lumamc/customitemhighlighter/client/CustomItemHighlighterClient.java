package com.lumamc.customitemhighlighter.client;

import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CustomItemHighlighterClient implements ClientModInitializer {

    public static final String MOD_ID = "custom-item-highlighter";

    @Override
    public void onInitializeClient() {
        AutoConfig.register(CustomItemHighlighterConfig.class, GsonConfigSerializer::new);
    }
}
