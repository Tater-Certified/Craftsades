package com.github.tatercertified.craftsades.villager.tasks;

import com.github.tatercertified.craftsades.villager.VillagerUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

public class ButcherAnimalsBehavior extends Behavior<Villager> {
    private static final int INTERACT_DIST_SQR = 4; // Max distance from animals to interact with them
    private static final int ANIMAL_POPULATION_CAP = 15; // Maximum animals before forcefully slaughtering

    private Animal targetAnimal;
    private Animal mateAnimal;
    private boolean isSlaughtering;

    public ButcherAnimalsBehavior() {
        super(Map.of(
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
        ), 150);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        NearestVisibleLivingEntities visibleEntities = owner.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get();

        Map<EntityType<?>, List<Animal>> animalsByType = new HashMap<>();
        visibleEntities.findAll(e -> e instanceof Animal).forEach(e ->
                animalsByType.computeIfAbsent(e.getType(), _ -> new ArrayList<>()).add((Animal) e)
        );

        for (List<Animal> group : animalsByType.values()) {
            int totalPopulation = group.size();
            List<Animal> adults = group.stream().filter(a -> !a.isBaby()).toList();
            List<Animal> breedable = adults.stream().filter(Animal::canFallInLove).toList();

            // Breed if under the cap and have enough animals to do so
            if (totalPopulation < ANIMAL_POPULATION_CAP && breedable.size() >= 2) {
                this.targetAnimal = breedable.get(0);
                this.mateAnimal = breedable.get(1);
                this.isSlaughtering = false;
                return true;
            }

            // If over the cap and there are an excess number of adults, slaughter the animals
            if (adults.size() > 2) {
                // Pick an adult to slaughter. If possible, avoid slaughtering one that's ready to breed
                this.targetAnimal = adults.stream()
                        .filter(a -> !a.canFallInLove())
                        .findFirst()
                        .orElse(adults.getFirst());

                // Ensure that the villager has the food to breed the
                if (!this.consumeAnimalFood(owner, this.targetAnimal)) {
                    continue;
                }

                this.mateAnimal = null;
                this.isSlaughtering = true;
                return true;
            }
        }
        return false;
    }

    @Override
    protected void start(ServerLevel level, Villager owner, long gameTime) {
        if (this.isSlaughtering) {
            owner.setItemInHand(InteractionHand.MAIN_HAND, findBestWeapon(owner));
        } else {
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        }

        owner.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.targetAnimal, true));
        owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.targetAnimal, 0.5f, 1));
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager owner, long gameTime) {
        return this.targetAnimal != null && this.targetAnimal.isAlive() && owner.distanceToSqr(this.targetAnimal) < 150;
    }

    @Override
    protected void tick(ServerLevel level, Villager owner, long gameTime) {
        if (owner.distanceToSqr(this.targetAnimal) <= INTERACT_DIST_SQR) {
            owner.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            owner.swing(InteractionHand.MAIN_HAND);

            if (this.isSlaughtering) {
                performSlaughter(level, owner);
            } else {
                performBreeding();
            }

            // Clear target so the behavior gracefully stops on the next tick
            this.targetAnimal = null;
        }
    }

    private void performBreeding() {
        this.targetAnimal.setInLove(null);
        if (this.mateAnimal != null && this.mateAnimal.isAlive()) {
            this.mateAnimal.setInLove(null);
        }
    }

    private void performSlaughter(ServerLevel level, Villager owner) {
        ItemStack weapon = owner.getMainHandItem();
        float damage = 1.0F; // Base unarmed punch damage

        // Calculate weapon damage
        if (weapon.has(DataComponents.DAMAGE)) {
            damage =  weapon.get(DataComponents.DAMAGE).floatValue();
        }

        // Apply damage
        this.targetAnimal.hurtServer(level, level.damageSources().mobAttack(owner), damage);

        // Damage the weapon if one is being used
        if (!weapon.isEmpty()) {
            VillagerUtils.hurtAndBreakItemStack(weapon, 1, level, item ->
                    owner.onEquippedItemBroken(item, EquipmentSlot.MAINHAND));
        }

        // If the attack killed the animal, pick up the drops immediately
        if (this.targetAnimal.isDeadOrDying()) {
            // Expand bounding box slightly to catch all spawned drops
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, this.targetAnimal.getBoundingBox().inflate(1.5));

            for (ItemEntity dropEntity : drops) {
                ItemStack dropStack = dropEntity.getItem();
                ItemStack remainder = owner.getInventory().addItem(dropStack);

                if (remainder.isEmpty()) {
                    dropEntity.discard(); // Entire stack picked up
                } else {
                    dropEntity.setItem(remainder); // Inventory full, leave remainder on ground
                }
            }
        }
    }

    private ItemStack findBestWeapon(Villager owner) {
        ItemStack bestWeapon = ItemStack.EMPTY;
        float bestDamage = 0.0F;

        // Scan villager inventory for weapons
        for (int i = 0; i < owner.getInventory().getContainerSize(); i++) {
            ItemStack stack = owner.getInventory().getItem(i);
            float currentDamage = 0.0F;

            if (stack.has(DataComponents.DAMAGE)) {
                currentDamage =  stack.get(DataComponents.DAMAGE).floatValue();
            }

            if (currentDamage > bestDamage) {
                bestDamage = currentDamage;
                bestWeapon = stack;
            }
        }
        return bestWeapon;
    }

    private boolean consumeAnimalFood(Villager owner, Animal animal) {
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

    @Override
    protected void stop(ServerLevel level, Villager owner, long gameTime) {
        this.targetAnimal = null;
        this.mateAnimal = null;
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        owner.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        owner.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
    }
}
