package com.github.tatercertified.craftsades.blocks.entity;


import com.github.tatercertified.craftsades.interfaces.KeepControlled;
import com.github.tatercertified.craftsades.kingdom.Kingdom;
import com.github.tatercertified.craftsades.storage.KeepEntry;
import com.github.tatercertified.craftsades.storage.KingdomChestEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class KingdomChestBlockEntity extends BlockEntity {
    private final HashMap<String, ArrayList<KingdomChestEntry>> STORAGE = new HashMap<>();
    private final Set<KeepControlled> TRACKED_STORAGE = new HashSet<>();
    private final Kingdom kingdom;

    // TODO Register in BlockEntityTypes.java
    public static BlockEntityType<KingdomChestBlockEntity> KINGDOM_CHEST;

    public KingdomChestBlockEntity(BlockPos worldPosition, BlockState blockState, Kingdom kingdom) {
        super(KINGDOM_CHEST, worldPosition, blockState);
        this.kingdom = kingdom;
    }


}
