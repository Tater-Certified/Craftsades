package com.github.tatercertified.craftsades.items;

import com.github.tatercertified.craftsades.effects.CraftsadesEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class PapalDecreeOfWar extends Item {

    public PapalDecreeOfWar(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.getItemInHand(hand).shrink(1);
        // Add the Gods Grace effect for 10 minutes
        player.addEffect(new MobEffectInstance(Holder.direct(CraftsadesEffects.GODS_GRACE), 12000));
        return super.use(level, player, hand);
    }
}
