package com.github.tatercertified.craftsades.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Territory {
    private String name;
    private Set<UUID> members;
    private BlockPos keepCorePos;

    public Territory(String name, Set<UUID> members, BlockPos keepCorePos){
        this.name = name;
        this.members = members;
        this.keepCorePos = keepCorePos;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        ListTag membersTag = new ListTag();
        for (UUID member : members) {
            membersTag.add(StringTag.valueOf(member.toString()));
        }
        tag.put("members", membersTag);
        tag.putLong("keepCore", keepCorePos.asLong());
        return tag;
    }

    public static Territory fromTag(CompoundTag tag) {
        String name = tag.getString("name").get();

        Set<UUID> members = new HashSet<>();
        ListTag membersTag = tag.getList("members").get();
        for (int i = 0; i < membersTag.size(); i++) {
            members.add(UUID.fromString(String.valueOf(membersTag.getString(i))));
        }

        BlockPos keepCorePos = BlockPos.of(tag.getLong("keepCore").get());

        return new Territory(name, members, keepCorePos);
    }

    @Override
    public String toString() {
        return this.name;
    }
}
