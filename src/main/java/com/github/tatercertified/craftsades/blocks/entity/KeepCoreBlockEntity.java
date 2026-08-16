package com.github.tatercertified.craftsades.blocks.entity;

import com.github.tatercertified.craftsades.conquest.Conquest;
import com.github.tatercertified.craftsades.conquest.ConquestHelper;
import com.github.tatercertified.craftsades.conquest.ConquestManager;
import com.github.tatercertified.craftsades.kingdom.Kingdom;
import com.github.tatercertified.craftsades.storage.KeepCoreStorage;
import com.github.tatercertified.craftsades.storage.KeepNetworkRegistry;
import com.github.tatercertified.craftsades.utils.CraftsadesCodecs;
import com.github.tatercertified.craftsades.utils.StoredLocationList;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class KeepCoreBlockEntity extends BlockEntity implements BlockEntityTicker<KeepCoreBlockEntity> {
    // TODO Track kingdom ownership
    private final Kingdom kingdom;
    public final KeepCoreStorage networkStorage = new KeepCoreStorage();

    // Stores all updates that happened this tick
    private final Set<BlockPos> dirtyContainersThisTick = new HashSet<>();

    // Persisted to disk. Represents all containers owned by the network on the disk
    private final Set<BlockPos> knownContainers = new HashSet<>();

    // In-memory only. Represents containers currently loaded and accessible.
    private final Set<BlockPos> activeContainers = new HashSet<>();

    private int lifecycleTick = 0;

    private int conquestCheckTimer = 0;

    // TODO Register in BlockEntityTypes.java
    public static BlockEntityType<KeepCoreBlockEntity> KEEP_CORE;

    public KeepCoreBlockEntity(BlockPos worldPosition, BlockState blockState, Kingdom kingdom) {
        super(KEEP_CORE, worldPosition, blockState);
        this.kingdom = kingdom;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.knownContainers.clear();
        Optional<StoredLocationList> positions = input.read("containerPoses", CraftsadesCodecs.BLOCKPOS_LIST_COMPONENT_CODEC);
        positions.ifPresent(storedLocationList -> this.knownContainers.addAll(storedLocationList.positions()));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("containerPoses", CraftsadesCodecs.BLOCKPOS_LIST_COMPONENT_CODEC, new StoredLocationList(this.knownContainers.stream().toList()));
    }

    /**
     * Marks a container as being changed
     * @param containerPos The position of the container
     */
    public void markStorageDirty(BlockPos containerPos) {
        this.dirtyContainersThisTick.add(containerPos);
    }

    public Kingdom getKingdom() {
        return this.kingdom;
    }

    /**
     * Processes all changes for the tick
     */
    public void tick() {
        if (!this.dirtyContainersThisTick.isEmpty()) {
            for (BlockPos chestPos : this.dirtyContainersThisTick) {
                this.networkStorage.updateSingleStorageContainer(chestPos);
            }
            this.dirtyContainersThisTick.clear();
        }

        if (this.level == null || this.level.isClientSide()) {
            return;
        }

        // Process standard inventory modifications
        if (!this.dirtyContainersThisTick.isEmpty()) {
            for (BlockPos chestPos : this.dirtyContainersThisTick) {
                if (this.activeContainers.contains(chestPos)) {
                    // Update cache for this specific chest
                    this.networkStorage.updateSingleStorageContainer(chestPos);
                }
            }
            this.dirtyContainersThisTick.clear();
        }

        // Sync active chunks once per second
        if (this.lifecycleTick++ >= 20) {
            this.lifecycleTick = 0;
            syncChunkStates();
        }

        // Check for conquests
        if (this.conquestCheckTimer++ >= 20) {
            this.conquestCheckTimer = 0;
            checkForInvaders();
        }
    }

    private void checkForInvaders() {
        // Skip if this core is already part of an active conquest
        if (ConquestManager.isCoreUnderAttack(this.getBlockPos(), (ServerLevel) this.level)) {
            return;
        }

        // Define the 128x128 column region
        AABB detectionArea = new AABB(
                this.worldPosition.getX() - 64, level.getMinY(), this.worldPosition.getZ() - 64,
                this.worldPosition.getX() + 64, level.getMaxY(), this.worldPosition.getZ() + 64
        );

        // Look for any player holding God's Grace
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, detectionArea);
        for (ServerPlayer player : players) {
            if (ConquestHelper.canConquer(player, this.getBlockPos())) {
                triggerConquest(player);
                break;
            }
        }
    }

    private void triggerConquest(ServerPlayer player) {
        Set<BlockPos> kingdomCores = this.getKingdom().getKeepCores();
        Conquest conquest = new Conquest(kingdomCores, this.getBlockPos(), player);
        ConquestManager.startConquest(conquest);
    }

    private void syncChunkStates() {
        // Use an iterator to allow safe removal if a chest was permanently destroyed
        var iterator = this.knownContainers.iterator();

        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            boolean isChunkLoaded = this.level.isLoaded(pos);
            boolean isCurrentlyActive = this.activeContainers.contains(pos);

            if (isChunkLoaded && !isCurrentlyActive) {
                // Chest is loaded
                Storage<ItemVariant> storage = getStorageAt(pos);
                if (storage != null) {
                    this.activeContainers.add(pos);
                    this.networkStorage.addStorageToNetwork(pos, storage);
                    KeepNetworkRegistry.registerLink(pos, this.getBlockPos());
                } else {
                    iterator.remove();
                }
            }
            else if (!isChunkLoaded && isCurrentlyActive) {
                // Mark the chest as unloaded
                this.activeContainers.remove(pos);
                this.networkStorage.removeStorageFromNetwork(pos);
                KeepNetworkRegistry.unregisterLink(pos);
            }
        }
    }

    // TODO Make a way to connect storage to a Keep Core
    /**
     * Call this when a player links a new storage block to the network
     * @param containerPos The position of the storage block
     */
    public void linkNewContainer(BlockPos containerPos) {
        if (!this.knownContainers.contains(containerPos)) {
            this.knownContainers.add(containerPos);
            // Mark Keep Core to save to disk
            this.setChanged();

            // Immediately sync so the player sees it without the 1-second delay
            syncChunkStates();
        }
    }

    // TODO Make a way to unlink storage to a Keep Core
    /**
     * Call this when a player removes or unlinks a storage block in the network
     * @param containerPos The position of the storage block
     */
    public void unlinkContainer(BlockPos containerPos) {
        if (this.knownContainers.contains(containerPos)) {
            this.knownContainers.remove(containerPos);
            // Mark Keep Core to save to disk
            this.setChanged();

            // Immediately sync so the player sees it without the 1-second delay
            syncChunkStates();
        }
    }

    /**
     * Gets the amount of an item available
     * @param variant The type of item
     * @return The quantity available of that item
     */
    public long getAvailableAmount(ItemVariant variant) {
        return this.networkStorage.getAvailableAmount(variant);
    }

    /**
     * Inserts items into the network
     * @param resource Item to insert
     * @param maxAmount The requested number of items to insert
     * @param transaction TransactionContext instance
     * @return Total number of items inserted
     */
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        return this.networkStorage.insert(resource, maxAmount, transaction);
    }

    /**
     * Extracts items from the network
     * @param resource Item to extract
     * @param maxAmount The requested number of items to extract
     * @param transaction TransactionContext instance
     * @return Total number of items extracted
     */
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        return this.networkStorage.extract(resource, maxAmount, transaction);
    }

    /**
     * Helper to grab the Fabric Storage API wrapper for a block
     */
    private Storage<ItemVariant> getStorageAt(BlockPos pos) {
        return ItemStorage.SIDED.find(this.level, pos, null);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state, KeepCoreBlockEntity entity) {
        tick();
    }
}
