package com.github.tatercertified.craftsades.blocks;

import com.github.tatercertified.craftsades.Craftsades;
import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class CraftsadesBlocks {
    public static void registerBlocks() {
        Identifier blockId = Identifier.fromNamespaceAndPath(Craftsades.MOD_ID, "keep_core");
        Registry.register(BuiltInRegistries.BLOCK, blockId, KeepCoreBlock.KEEP_CORE);
        Registry.register(BuiltInRegistries.ITEM, blockId, new BlockItem(KeepCoreBlock.KEEP_CORE, new Item.Properties()));
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, blockId, KeepCoreBlockEntity.KEEP_CORE);
    }
}
