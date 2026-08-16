package com.github.tatercertified.craftsades.items;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import static com.github.tatercertified.craftsades.Craftsades.MOD_ID;

public class CraftsadesItems {
    public static final Item PAPAL_DECREE_OF_WAR = registerItem("papal_decree_of_war",
            new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));

    private static Item registerItem(String name, Item item) {
        return Registry.register(
                BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, name),
                item
        );
    }

    public static void registerModItems() {}
}
