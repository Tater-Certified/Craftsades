package com.github.tatercertified.craftsades.villager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.function.Consumer;

public final class VillagerUtils {
    public static void hurtAndBreakItemStack(ItemStack stack, final int amount, final ServerLevel level, final Consumer<Item> onBreak) {
        int newAmount = processDurabilityChange(stack, amount, level);
        if (newAmount != 0) {
            applyDamage(stack,stack.getDamageValue() + newAmount, onBreak);
        }

    }

    private static int processDurabilityChange(ItemStack stack, final int amount, final ServerLevel level) {
        if (!stack.isDamageableItem()) {
            return 0;
        } else {
            return amount > 0 ? EnchantmentHelper.processDurabilityChange(level, stack, amount) : amount;
        }
    }

    private static void applyDamage(ItemStack stack, final int newDamage, final Consumer<Item> onBreak) {
        stack.setDamageValue(newDamage);
        if (stack.isBroken()) {
            Item item = stack.getItem();
            stack.shrink(1);
            onBreak.accept(item);
        }
    }
}
