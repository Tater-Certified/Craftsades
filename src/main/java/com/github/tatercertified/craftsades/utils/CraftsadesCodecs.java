package com.github.tatercertified.craftsades.utils;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

public class CraftsadesCodecs {
    public static final Codec<StoredLocationList> BLOCKPOS_LIST_COMPONENT_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockPos.CODEC.listOf().fieldOf("positions").forGetter(StoredLocationList::positions)
            ).apply(instance, StoredLocationList::new)
    );

    public static final StreamCodec<io.netty.buffer.ByteBuf, List<BlockPos>> BLOCKPOS_LIST_STREAM_CODEC =
            ByteBufCodecs.collection(ArrayList::new, BlockPos.STREAM_CODEC);
}
