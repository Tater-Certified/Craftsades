package com.github.tatercertified.craftsades.interfaces;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.Set;

public interface KeepControlled {
    void setKeep(@Nullable BlockPos keepPos);
    BlockPos getKeep();
    default KeepCoreBlockEntity getKeepInstance(ServerLevel level) {
        if (this.hasKeepAssigned()) {
           Optional<KeepCoreBlockEntity> blockEntity = level.getBlockEntity(this.getKeep(), KeepCoreBlockEntity.KEEP_CORE);
            return blockEntity.orElse(null);
        } else {
            return null;
        }
    }
    default void removeKeep(ServerLevel level) {
        KeepCoreBlockEntity keepCore = getKeepInstance(level);
        if (keepCore != null) {
            keepCore.removeStorageBlock(this);
            this.setKeep(null);
        }
    }
    default void pushChangesToKeep(Item type, int by, ServerLevel level) {
        KeepCoreBlockEntity keepCore = getKeepInstance(level);
        if (keepCore != null) {
            keepCore.pushChanges(this, type.getDescriptionId(), by);
        }
    }
    void pushAllItemsToKeep(KeepCoreBlockEntity instance);
    Set<String> getUniqueItemTypes();
    BlockPos getStoragePosition();
    boolean hasKeepAssigned();
    default boolean isEqual(KeepControlled controlled) {
        return controlled.getStoragePosition() == this.getStoragePosition();
    }
}
