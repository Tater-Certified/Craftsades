package com.github.tatercertified.craftsades.mixin;

import com.github.tatercertified.craftsades.interfaces.King;
import com.github.tatercertified.craftsades.kingdom.Kingdom;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements King {
    private Kingdom kingdom;

    public ServerPlayerMixin(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @Override
    public Kingdom getKingdom() {
        return this.kingdom;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void craftsades$loadCustomData(ValueInput input, CallbackInfo ci){
        CompoundTag kingdomTag = input.read("kingdom", CompoundTag.CODEC).orElse(null);
        this.kingdom = Kingdom.of(kingdomTag, (ServerPlayer) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void craftsades$saveCustomData(ValueOutput output, CallbackInfo ci){
        output.store("kingdom", CompoundTag.CODEC, this.kingdom.toTag());
    }
}