package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.ExplosiveCrystal;
import io.github.dragonplatformer.Entity.EffectManager;

public class EarthBreath extends BreathUpgrade {
    public EarthBreath() {
        super();
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        new ExplosiveCrystal(
            getBreathStartPos(player), player.getTargetPos(), 1, 10, 3, 10f, effectManager, animManager,
            player.getBody().getWorld()
        );
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    @Override
    protected float getChargeCost() {
        return 70;
    }
}
