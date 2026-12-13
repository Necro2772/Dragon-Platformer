package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerState;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Meteor;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.FireballExplosion;
import io.github.dragonplatformer.Entity.EffectManager;

public class FireMelee extends MeleeUpgrade {
    public FireMelee() {
        super();
    }

    public FireMelee(int rarity) {
        super(DragonElement.FIRE, rarity);
    }

    @Override
    public void useElementalMelee(Player player, EffectManager effectManager, AnimationManager animManager) {
        super.useElementalMelee(player, effectManager, animManager);
        //player.stats().glideLevel: [1,3]
        int meteorCount = player.stats().glideLevel;
        float playerAngle = player.getBody().getLinearVelocity().angleDeg();
        for (int i = 0; i < meteorCount; i++) {
            int side = (Math.random() > 0.5) ? 1 : -1;
            float startAngle = playerAngle + side * (45 + 90 * (float) Math.random());
            Vector2 target = player.getPosition().add(new Vector2(15, 0).setAngleDeg(player.getBody().getLinearVelocity().angleDeg()));
            new Meteor(
                player.getPosition(), target, startAngle, 1, 10, 3, 2.0f,
                1.5f, effectManager, animManager, player.getBody().getWorld()
            );
        }
    }

    @Override
    public float getElementalMeleeCost(Player player) {
        return 40;
    }

    @Override
    public ParticleEffect getMeleeEffect(EffectManager effectManager) {
        return effectManager.obtainFireMelee();
    }
}
