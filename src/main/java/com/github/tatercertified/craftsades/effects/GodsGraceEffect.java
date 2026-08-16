package com.github.tatercertified.craftsades.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class GodsGraceEffect extends MobEffect {
    private static final int COLOR_GOLD = 0xFFD700;

    public GodsGraceEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR_GOLD);
    }
}
