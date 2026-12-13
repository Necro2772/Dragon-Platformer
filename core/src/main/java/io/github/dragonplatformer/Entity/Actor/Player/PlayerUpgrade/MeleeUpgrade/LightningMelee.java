package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.LightningDash;
import io.github.dragonplatformer.Entity.EffectManager;

public class LightningMelee extends MeleeUpgrade {
    float dashDuration = 0.1f;
    float dashTimer = 0;
    public LightningMelee() {
        super();
    }

    @Override
    public void act(float delta, Player player, EffectManager effectManager, AnimationManager animManager) {
        super.act(delta, player, effectManager, animManager);
        if (dashTimer > 0) {
            dashTimer -= delta;
            if (dashTimer <= 0) {
                player.applyWeightedImpulse(new Vector2(player.getBody().getLinearVelocity()).scl(-0.8f));
            }
        }
    }

    @Override
    public void useElementalMelee(Player player, EffectManager effectManager, AnimationManager animManager) {
        super.useElementalMelee(player, effectManager, animManager);
        cancelMelee();
        new LightningDash(
            1, 10, 0.1f, 1.5f, effectManager, animManager, player.getBody()
        );
        float impulse = 30 + 20 * player.stats().glideLevel;
        player.applyWeightedImpulse(new Vector2(player.getBody().getLinearVelocity()).setLength(impulse));
        dashTimer = dashDuration;
    }

    @Override
    public float getElementalMeleeCost(Player player) {
        return 40;
    }
}
