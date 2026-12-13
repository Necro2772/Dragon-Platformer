package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.ShieldingBubble;
import io.github.dragonplatformer.Entity.EffectManager;

public class WaterMelee extends MeleeUpgrade {
    private ShieldingBubble attack;
    public WaterMelee() {
        super();
    }

    @Override
    public void useElementalMelee(Player player, EffectManager effectManager, AnimationManager animManager) {
        super.useElementalMelee(player, effectManager, animManager);
        if (attack != null && !attack.isDestroyed()) attack.delayedDestroy();
        int level = player.stats().glideLevel;
        attack = new ShieldingBubble(
            player.getPosition(), player.getBody().getPosition(),
            1, 15, 3f * level, 2f + 2 * level, 3f + 0.5f * level,
            effectManager, animManager, player.getBody().getWorld()
        );
    }

    @Override
    public float getElementalMeleeCost(Player player) {
        return 60;
    }
}
