package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.WindBreathProjectile;
import io.github.dragonplatformer.Entity.EffectManager;

public class WindBreath extends BreathUpgrade {
    public WindBreath() {
        super(DragonElement.WIND, 1);
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        new WindBreathProjectile(
            0, 5, 60, 0.5f, 3f, 0.5f, getBreathStartPos(player),
            player.getTargetPos(), effectManager, animManager, player.getBody().getWorld()
        );
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    @Override
    protected float getChargeCost() {
        return 30;
    }
}
