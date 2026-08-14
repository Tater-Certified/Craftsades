package com.github.tatercertified.craftsades.blocks;

import com.github.tatercertified.craftsades.blocks.entity.KingdomChestBlockEntity;
import com.github.tatercertified.craftsades.interfaces.King;
import com.github.tatercertified.craftsades.kingdom.Kingdom;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class KingdomChestBlock extends BaseEntityBlock {
    public static final MapCodec<KeepCoreBlock> CODEC = simpleCodec(KeepCoreBlock::new);

    public static final Block KINGDOM_CHEST = new KingdomChestBlock(BlockBehaviour.Properties.of());

    private Kingdom kingdom;

    public KingdomChestBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new KingdomChestBlockEntity(worldPosition, blockState, this.kingdom);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getPlayer() instanceof King king) {
            this.kingdom = king.getKingdom();
        }
        return super.getStateForPlacement(context);
    }
}
