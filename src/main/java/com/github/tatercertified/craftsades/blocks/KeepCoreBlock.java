package com.github.tatercertified.craftsades.blocks;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class KeepCoreBlock extends BaseEntityBlock {
    public static final MapCodec<KeepCoreBlock> CODEC = simpleCodec(KeepCoreBlock::new);

    public static final Block KEEP_CORE = new KeepCoreBlock(BlockBehaviour.Properties.of());

    public KeepCoreBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new KeepCoreBlockEntity(worldPosition, blockState);
    }
}
