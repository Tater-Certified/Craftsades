package com.github.tatercertified.craftsades.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Kingdom {
    private String name;
    private UUID king;
    private final Set<UUID> members = new HashSet<>();
    private final Set<BlockPos> keepCores = new HashSet<>();
    private boolean isBeingConquered = false;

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
        return !this.keepCores.isEmpty();
    }

    public boolean isBeingConquered() {
        return this.isBeingConquered;
    }

    public void setBeingConquered(boolean beingConquered) {
        this.isBeingConquered = beingConquered;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void disbandKingdom() {
        this.isBeingConquered = false;
        this.keepCores.clear();
        this.members.clear();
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

    public void loadKeepCores(Set<BlockPos> keepCores) {
        this.keepCores.addAll(keepCores);
    }

    public Set<BlockPos> getKeepCores() {
        return this.keepCores;
    }

    public void addKeepCore(BlockPos pos) {
        this.keepCores.add(pos);
    }

    public void removeKeepCore(BlockPos pos) {
        this.keepCores.remove(pos);
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();

        tag.putString("name", this.name);

        tag.putString("king", this.king.toString());

        ListTag membersTag = new ListTag();
        for (UUID member : this.members) {
            membersTag.add(StringTag.valueOf(member.toString()));
        }
        tag.put("members", membersTag);

        ListTag keepCoresTag = new ListTag();
        for (BlockPos keepCore : this.keepCores) {
            keepCoresTag.add(LongTag.valueOf(keepCore.asLong()));
        }
        tag.put("keepCores", keepCoresTag);
        return tag;
    }

    private static Kingdom fromTag(CompoundTag tag) {
        String name = tag.getString("name").get();

        UUID king = UUID.fromString(tag.getString("king").get());

        Kingdom kingdom = new Kingdom(name, king);

        Set<UUID> members = new HashSet<>();
        ListTag membersTag = tag.getList("members").get();
        for (int i = 0; i < membersTag.size(); i++) {
            members.add(UUID.fromString(String.valueOf(membersTag.getString(i))));
        }
        kingdom.loadMembers(members);

        Set<BlockPos> keepCores = new HashSet<>();
        ListTag keepCoresTag = tag.getList("keepCores").get();
        for (net.minecraft.nbt.Tag value : keepCoresTag) {
            keepCores.add(BlockPos.of(value.asLong().get()));
        }
        kingdom.loadKeepCores(keepCores);

        return kingdom;
    }
}
