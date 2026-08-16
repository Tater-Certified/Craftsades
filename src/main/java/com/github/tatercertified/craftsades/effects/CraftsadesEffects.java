package com.github.tatercertified.craftsades.effects;

import com.github.tatercertified.craftsades.Craftsades;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public class CraftsadesEffects {
    public static final MobEffect GODS_GRACE = new GodsGraceEffect();

    public static void registerEffects() {
        Registry.register(
                BuiltInRegistries.MOB_EFFECT,
                Identifier.fromNamespaceAndPath(Craftsades.MOD_ID, "gods_grace"),
                GODS_GRACE
        );
    }
}
