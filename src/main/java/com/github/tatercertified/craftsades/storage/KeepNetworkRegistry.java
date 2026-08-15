package com.github.tatercertified.craftsades.storage;

import net.minecraft.core.BlockPos;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KeepNetworkRegistry {
    // Maps container position to keep core position
    private static final Map<BlockPos, BlockPos> CONTAINER_TO_CORE_MAP = new ConcurrentHashMap<>();

    /**
     * Registers a connection between a storage container and a Keep Core.
     * INTERNAL USE ONLY
     * @param containerPos Storage container pos
     * @param corePos Keep Core pos
     */
    public static void registerLink(BlockPos containerPos, BlockPos corePos) {
        CONTAINER_TO_CORE_MAP.put(containerPos, corePos);

    }

    /**
     * Removes a connection between a storage container and a Keep Core.
     * INTERNAL USE ONLY
     * @param containerPos Storage container pos
     */
    public static void unregisterLink(BlockPos containerPos) {
        CONTAINER_TO_CORE_MAP.remove(containerPos);
    }

    /**
     * Gets the Keep Core from a Storage container
     * @param containerPos Storage container pos
     * @return Position of the Keep Core
     */
    public static BlockPos getCoreForContainer(BlockPos containerPos) {
        return CONTAINER_TO_CORE_MAP.get(containerPos);
    }
}
