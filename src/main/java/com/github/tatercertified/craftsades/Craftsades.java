package com.github.tatercertified.craftsades;

import com.github.tatercertified.craftsades.blocks.CraftsadesBlocks;
import com.github.tatercertified.craftsades.conquest.ConquestManager;
import com.github.tatercertified.craftsades.effects.CraftsadesEffects;
import com.github.tatercertified.craftsades.items.CraftsadesItems;
import net.fabricmc.api.ModInitializer;

public class Craftsades implements ModInitializer {
    public static final String MOD_ID = "craftsades";

    @Override
    public void onInitialize() {
        CraftsadesBlocks.registerBlocks();
        CraftsadesItems.registerItems();
        CraftsadesEffects.registerEffects();
        ConquestManager.initialize();
    }
}
