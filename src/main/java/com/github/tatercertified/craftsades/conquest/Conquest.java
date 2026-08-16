package com.github.tatercertified.craftsades.conquest;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import com.github.tatercertified.craftsades.effects.CraftsadesEffects;
import com.github.tatercertified.craftsades.kingdom.Kingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Conquest {
    private final ServerBossEvent bossBar;
    private final Set<BlockPos> remainingCores;
    private final int totalCores;
    private final BlockPos centerPos;
    private final Kingdom kingdom;

    private boolean isFinished = false;

    public Conquest(Set<BlockPos> kingdomCores, BlockPos triggerPos, ServerPlayer player) {
        this.remainingCores = new HashSet<>(kingdomCores);
        this.totalCores = kingdomCores.size();
        this.centerPos = triggerPos;

        KeepCoreBlockEntity keepCoreBlockEntity = (KeepCoreBlockEntity) player.level().getBlockEntity(this.centerPos);
        this.kingdom = keepCoreBlockEntity.getKingdom();
        this.kingdom.setBeingConquered(true);

        player.removeEffect(Holder.direct(CraftsadesEffects.GODS_GRACE));

        // Initialize the boss bar
        this.bossBar = new ServerBossEvent(
                UUID.randomUUID(), // Idk if this is right
                getBossBarTitle(),
                BossEvent.BossBarColor.RED,
                BossEvent.BossBarOverlay.NOTCHED_10
        );
    }

    /**
     * Called by a global ticking manager or level ticker.
     */
    public void tick(ServerLevel level) {
        if (this.isFinished) {
            return;
        }

        if (this.remainingCores.isEmpty()) {
            winConquest();
            return;
        }

        // Update boss bar visibility for nearby players (128x128x256 area around the conquest center)
        AABB conquestArea = new AABB(
                centerPos.getX() - 64, level.getMinY(), centerPos.getZ() - 64,
                centerPos.getX() + 64, level.getMaxY(), centerPos.getZ() + 64
        );

        List<ServerPlayer> nearbyPlayers = level.getEntitiesOfClass(ServerPlayer.class, conquestArea);

        // Add new players to the boss bar
        for (ServerPlayer player : nearbyPlayers) {
            if (!this.bossBar.getPlayers().contains(player)) {
                this.bossBar.addPlayer(player);
            }
        }

        // Remove players who left the area
        Set<ServerPlayer> toRemove = new HashSet<>();
        for (ServerPlayer activePlayer : this.bossBar.getPlayers()) {
            if (!nearbyPlayers.contains(activePlayer)) {
                toRemove.add(activePlayer);
            }
        }
        toRemove.forEach(this.bossBar::removePlayer);
    }

    /**
     * Called when a Keep Core is broken.
     */
    public void onCoreDestroyed(BlockPos corePos) {
        if (this.remainingCores.remove(corePos)) {
            updateBossBar();
        }
    }

    private void updateBossBar() {
        this.bossBar.setProgress((float) this.remainingCores.size() / this.totalCores);
        this.bossBar.setName(getBossBarTitle());
    }

    private Component getBossBarTitle() {
        return Component.literal("Kingdom Conquest - " + this.remainingCores.size() + " Cores Remaining");
    }

    private void winConquest() {
        this.isFinished = true;
        this.bossBar.setName(Component.literal("Conquest Victorious!"));
        this.bossBar.setColor(BossEvent.BossBarColor.YELLOW);
        this.bossBar.setProgress(1.0f);
        this.bossBar.removeAllPlayers();
        this.kingdom.disbandKingdom();
    }

    public boolean isFinished() {
        return this.isFinished;
    }
}
