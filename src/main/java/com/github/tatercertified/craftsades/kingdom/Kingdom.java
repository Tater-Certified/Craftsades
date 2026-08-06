package com.github.tatercertified.craftsades.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Kingdom {
    private String name;
    private UUID king;
    private final Set<UUID> members = new HashSet<>();
    private final Set<Territory> territories = new HashSet<>();
    private BlockPos keepCorePos;

    public Kingdom(String name, UUID king) {
        this.name = name;
        this.king = king;
    }

    public static Kingdom of(CompoundTag tag, ServerPlayer player) {
        if (tag == null) {
            return new  Kingdom(player.getScoreboardName() + "'s Kingdom", player.getUUID());
        }

        return fromTag(tag);
    }

    public boolean exists() {
        return this.keepCorePos != null;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setKing(UUID king) {
        this.king = king;
    }

    public UUID getKing() {
        return this.king;
    }

    public void loadMembers(Set<UUID> members) {
        this.members.addAll(members);
    }

    public boolean isMember(UUID member) {
        return this.members.contains(member);
    }

    public void loadTerritories(Set<Territory> territories) {
        this.territories.addAll(territories);
    }

    public Set<Territory> getTerritories() {
        return this.territories;
    }

    public void setKeepCorePos(BlockPos keepCorePos) {
        this.keepCorePos = keepCorePos;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();

        tag.putString("name", name);

        tag.putString("king", king.toString());

        ListTag membersTag = new ListTag();
        for (UUID member : members) {
            membersTag.add(StringTag.valueOf(member.toString()));
        }
        tag.put("members", membersTag);

        ListTag territoriesTag = new ListTag();
        for (Territory territory : territories) {
            territoriesTag.add(StringTag.valueOf(territory.toString()));
        }
        tag.put("territories", territoriesTag);

        tag.putLong("keepCore", keepCorePos.asLong());

        return tag;
    }

    private static Kingdom fromTag(CompoundTag tag) {
        String name = tag.getString("name").get();

        UUID king = UUID.fromString(tag.getString("king").get());

        Kingdom kingdom = new Kingdom(name, king);

        kingdom.setKeepCorePos(BlockPos.of(tag.getLong("keepCore").get()));

        Set<UUID> members = new HashSet<>();
        ListTag membersTag = tag.getList("members").get();
        for (int i = 0; i < membersTag.size(); i++) {
            members.add(UUID.fromString(String.valueOf(membersTag.getString(i))));
        }
        kingdom.loadMembers(members);

        Set<Territory> territoriesSet = new HashSet<>();
        ListTag territoryTag = tag.getList("territories").get();
        for (int i = 0; i < territoryTag.size(); i++) {
            territoriesSet.add(Territory.fromTag(membersTag.getCompound(i).get()));
        }
        kingdom.loadTerritories(territoriesSet);

        return kingdom;
    }
}
