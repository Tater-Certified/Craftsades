package com.github.tatercertified.craftsades.villager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.villager.Villager;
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

    public static boolean consumeAnimalFood(Villager owner, Animal animal) {
        ItemStack firstFoodStack = null;
        for (int i = 0; i < owner.getInventory().getContainerSize(); i++) {
            ItemStack stack = owner.getInventory().getItem(i);
            if (animal.isFood(stack)) {
                if (firstFoodStack == null) {
                    // Check if this stack has enough
                    if (stack.count() >= 2) {
                        stack.shrink(2);
                        return true;
                    } else {
                        firstFoodStack = stack;
                    }
                } else {
                    // Found enough in both
                    firstFoodStack.shrink(1);
                    stack.shrink(1);
                    return true;
                }
            }
        }
        return false;
    }
}
