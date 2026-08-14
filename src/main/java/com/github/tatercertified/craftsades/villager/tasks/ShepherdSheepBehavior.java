package com.github.tatercertified.craftsades.villager.tasks;

import com.github.tatercertified.craftsades.villager.VillagerUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShepherdSheepBehavior extends Behavior<Villager> {
    private static final int INTERACT_DIST_SQR = 4;
    private static final int SHEEP_POPULATION_CAP = 15; // Prevents entity lag from infinite breeding

    private Sheep targetSheep;
    private Sheep mateSheep;
    private boolean isShearing;
    private ItemStack activeShears = ItemStack.EMPTY;

    public ShepherdSheepBehavior() {
        super(Map.of(
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
        ), 150);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        NearestVisibleLivingEntities visibleEntities = owner.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get();

        // Filter visible entities directly to Sheep
        List<Sheep> visibleSheep = new ArrayList<>();
        for (Object element : visibleEntities.findAll(e -> e instanceof Sheep)) {
            if (element instanceof Sheep sheep) {
                visibleSheep.add(sheep);
            }
        }

        if (visibleSheep.isEmpty()) {
            return false;
        }

        int totalPopulation = visibleSheep.size();
        List<Sheep> adults = visibleSheep.stream().filter(s -> !s.isBaby()).toList();
        List<Sheep> breedable = adults.stream().filter(Sheep::canFallInLove).toList();

        // Attempt breeding
        if (totalPopulation < SHEEP_POPULATION_CAP && breedable.size() >= 2) {
            this.targetSheep = breedable.getFirst();
            // Ensure that there is food available
            if (VillagerUtils.consumeAnimalFood(owner, this.targetSheep)) {
                this.mateSheep = breedable.get(1);
                this.isShearing = false;
                return true;
            }
        }

        // Attempt shearing if there are shears in the villager inventory
        ItemStack shears = findShears(owner);
        if (!shears.isEmpty()) {
            List<Sheep> shearable = adults.stream().filter(Sheep::readyForShearing).toList();
            if (!shearable.isEmpty()) {
                this.targetSheep = shearable.getFirst();
                this.mateSheep = null;
                this.isShearing = true;
                this.activeShears = shears;
                return true;
            }
        }

        return false;
    }

    private ItemStack findShears(Villager owner) {
        for (int i = 0; i < owner.getInventory().getContainerSize(); i++) {
            ItemStack stack = owner.getInventory().getItem(i);
            if (stack.is(Items.SHEARS)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected void start(ServerLevel level, Villager owner, long gameTime) {
        if (this.isShearing) {
            owner.setItemInHand(InteractionHand.MAIN_HAND, this.activeShears);
        } else {
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        }

        owner.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.targetSheep, true));
        owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.targetSheep, 0.5f, 1));
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager owner, long gameTime) {
        return this.targetSheep != null && this.targetSheep.isAlive() && owner.distanceToSqr(this.targetSheep) < 150;
    }

    @Override
    protected void tick(ServerLevel level, Villager owner, long gameTime) {
        if (owner.distanceToSqr(this.targetSheep) <= INTERACT_DIST_SQR) {
            owner.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            owner.swing(InteractionHand.MAIN_HAND);

            if (this.isShearing) {
                performShearing(level, owner);
            } else {
                performBreeding();
            }

            this.targetSheep = null;
        }
    }

    private void performBreeding() {
        this.targetSheep.setInLove(null);
        if (this.mateSheep != null && this.mateSheep.isAlive()) {
            this.mateSheep.setInLove(null);
        }
    }

    private void performShearing(ServerLevel level, Villager owner) {
        if (this.targetSheep.readyForShearing()) {
            // Trigger standard shearing logic
            this.targetSheep.shear(level, SoundSource.NEUTRAL, this.activeShears);

            // Damage the shears in the villager's inventory
            VillagerUtils.hurtAndBreakItemStack(this.activeShears, 1, level, item ->
                    owner.onEquippedItemBroken(item, EquipmentSlot.MAINHAND)
            );

            // Collect the wool drops that spawned
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, this.targetSheep.getBoundingBox().inflate(1.5));
            for (ItemEntity dropEntity : drops) {
                ItemStack dropStack = dropEntity.getItem();
                ItemStack remainder = owner.getInventory().addItem(dropStack);

                if (remainder.isEmpty()) {
                    dropEntity.discard();
                } else {
                    dropEntity.setItem(remainder); // Inventory is full, drop the rest on the ground
                }
            }
        }
        this.activeShears = ItemStack.EMPTY;
    }

    @Override
    protected void stop(ServerLevel level, Villager owner, long gameTime) {
        this.targetSheep = null;
        this.mateSheep = null;
        this.activeShears = ItemStack.EMPTY;
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        owner.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        owner.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
    }
}