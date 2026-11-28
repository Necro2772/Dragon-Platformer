package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.BoltBreathProjectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.ConduitBreathProjectile;
import io.github.dragonplatformer.Entity.EffectManager;

public class ConduitBreath extends BreathUpgrade {
    public ConduitBreath() {
        super();
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        new ConduitBreathProjectile(
            1, 3, 15, 0.5f, getBreathStartPos(player), player.getBody().getPosition(),
            player.getTargetPos(), effectManager, animManager, player.getBody().getWorld()
        );
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    @Override
    protected float getChargeCost() {
        return 60f;
    }
}
