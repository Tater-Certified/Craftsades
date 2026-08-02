package com.github.tatercertified.craftsades;

import com.github.tatercertified.craftsades.blocks.CraftsadesBlocks;
import net.fabricmc.api.ModInitializer;

public class Craftsades implements ModInitializer {
    public static final String MOD_ID = "craftsades";

    @Override
    public void onInitialize() {
        CraftsadesBlocks.registerBlocks();
    }
}
