package com.github.tatercertified.craftsades.conquest;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

public class ConquestManager {
    private static final List<Conquest> ACTIVE_CONQUESTS = new ArrayList<>();

    public static void initialize() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            ACTIVE_CONQUESTS.removeIf(Conquest::isFinished);
            for (Conquest conquest : ACTIVE_CONQUESTS) {
                conquest.tick(level);
            }
        });
    }

    public static void startConquest(Conquest conquest) {
        ACTIVE_CONQUESTS.add(conquest);
    }

    public static void notifyCoreDestroyed(BlockPos pos) {
        for (Conquest conquest : ACTIVE_CONQUESTS) {
            conquest.onCoreDestroyed(pos);
        }
    }

    public static boolean isCoreUnderAttack(BlockPos pos, ServerLevel level) {
        KeepCoreBlockEntity keepCoreBlockEntity = (KeepCoreBlockEntity) level.getBlockEntity(pos);
        return keepCoreBlockEntity.getKingdom().isBeingConquered();
    }
}
