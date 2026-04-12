package com.lumamc.sortmod.client;

import com.lumamc.sortmod.config.SortModConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SortModClient implements ClientModInitializer {

    public static final String MOD_ID = "sortmod";

    @Override
    public void onInitializeClient() {
        AutoConfig.register(SortModConfig.class, GsonConfigSerializer::new);
    }
}
