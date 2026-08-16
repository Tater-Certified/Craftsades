package com.github.tatercertified.craftsades.conquest;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import com.github.tatercertified.craftsades.effects.CraftsadesEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;

public final class ConquestHelper {
    public static boolean canConquer(ServerPlayer player,  BlockPos pos) {
        KeepCoreBlockEntity keepCoreBlockEntity = (KeepCoreBlockEntity) player.level().getBlockEntity(pos);
        return !keepCoreBlockEntity.getKingdom().getKing().equals(player.getUUID()) && player.hasEffect(Holder.direct(CraftsadesEffects.GODS_GRACE));
    }
}
