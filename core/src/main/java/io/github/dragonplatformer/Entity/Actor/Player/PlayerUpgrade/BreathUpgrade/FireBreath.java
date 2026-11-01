package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.ExplosiveFireball;
import io.github.dragonplatformer.Entity.EffectManager;

public class FireBreath extends BreathUpgrade {
    public FireBreath(int rarity) {
        super(DragonElement.FIRE, rarity);
    }

    @Override
    protected ParticleEffect getCDParticle(EffectManager effectManager) {
        return effectManager.obtainChargeFirePlayer();
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        new ExplosiveFireball(1, 5, 5, getBreathStartPos(player).x, getBreathStartPos(player).y, 1,
            player.getTargetPos(), effectManager, animManager, true, player.getBody().getWorld());
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {}

    protected float getRecoil(Player player) {
        return player.stats().fireballLargeRecoil;
    }

    protected float getCD() {
        return 2f;
    }
}
