package com.github.tatercertified.craftsades.mixin;

import com.github.tatercertified.craftsades.villager.tasks.ButcherAnimalsBehavior;
import com.github.tatercertified.craftsades.villager.tasks.ShepherdSheepBehavior;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(VillagerGoalPackages.class)
public class VillagerGoalPackagesMixin {
    @Inject(method = "getWorkPackage", at = @At("RETURN"), cancellable = true)
    private static void onGetWorkPackage(Holder<VillagerProfession> profession, float speedModifier, CallbackInfoReturnable<ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>> cir) {

        if (profession.is(VillagerProfession.BUTCHER)) {
            // Thanks Mojang for making this list immutable >:(
            List<Pair<Integer, ? extends BehaviorControl<? super Villager>>> mutableList = new ArrayList<>(cir.getReturnValue());
            mutableList.add(Pair.of(3, new ButcherAnimalsBehavior()));

            cir.setReturnValue(ImmutableList.copyOf(mutableList));
        } else if (profession.is(VillagerProfession.SHEPHERD)) {
            // Thanks Mojang for making this list immutable >:(
            List<Pair<Integer, ? extends BehaviorControl<? super Villager>>> mutableList = new ArrayList<>(cir.getReturnValue());
            mutableList.add(Pair.of(3, new ShepherdSheepBehavior()));

            cir.setReturnValue(ImmutableList.copyOf(mutableList));
        }
    }
}
