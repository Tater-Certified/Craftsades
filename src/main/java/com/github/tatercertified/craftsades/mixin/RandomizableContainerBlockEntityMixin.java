package com.github.tatercertified.craftsades.mixin;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import com.github.tatercertified.craftsades.storage.KeepNetworkRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RandomizableContainerBlockEntity.class)
public abstract class RandomizableContainerBlockEntityMixin extends BaseContainerBlockEntity {

    protected RandomizableContainerBlockEntityMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public void setChanged() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockPos corePos = KeepNetworkRegistry.getCoreForContainer(this.worldPosition);
            if (corePos != null) {
                BlockEntity coreEntity = this.level.getBlockEntity(corePos);
                if (coreEntity instanceof KeepCoreBlockEntity keepCore) {
                    // Queue the chest for a recalculation
                    keepCore.markStorageDirty(this.worldPosition);
                }
            }
        }
        super.setChanged();
    }
}
