package com.github.tatercertified.craftsades.utils;

import com.github.tatercertified.craftsades.effects.CraftsadesEffects;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;

public final class ConquestHelper {
    public static boolean canConquer(ServerPlayer player) {
        return player.hasEffect(Holder.direct(CraftsadesEffects.GODS_GRACE));
    }
}
