package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.ChainLightning;
import io.github.dragonplatformer.Entity.EffectManager;

public class LightningBreath extends BreathUpgrade {
    public LightningBreath() {
        super();
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        new ChainLightning(
            getBreathStartPos(player), 5f, 2, 0.5f, 5f,
            effectManager, animManager, player.getBody().getWorld()
        );
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    @Override
    protected float getChargeCost() {
        return 50f;
    }
}
