package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.FireBreathProjectile;
import io.github.dragonplatformer.Entity.EffectManager;

public class DefaultBreath extends BreathUpgrade {
    public DefaultBreath(int rarity) {
        super(DragonElement.FIRE, rarity);
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        new FireBreathProjectile(1, 5, 1, 0.4f,
            getBreathStartPos(player).x, getBreathStartPos(player).y, 2,
            player.getTargetPos(), effectManager, animManager, player.getBody().getWorld());
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {}

    protected float getCD() {
        return 4f;
    }
}
