package com.github.tatercertified.craftsades.blocks;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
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

public class KeepCoreBlock extends BaseEntityBlock {
    public static final MapCodec<KeepCoreBlock> CODEC = simpleCodec(KeepCoreBlock::new);

    public static final Block KEEP_CORE = new KeepCoreBlock(BlockBehaviour.Properties.of());

    private Kingdom kingdom;

    public KeepCoreBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new KeepCoreBlockEntity(worldPosition, blockState, this.kingdom);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
        // TODO Do raid mechanics
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getPlayer() instanceof King king) {
            this.kingdom = king.getKingdom();
        }
        return super.getStateForPlacement(context);
    }
}
