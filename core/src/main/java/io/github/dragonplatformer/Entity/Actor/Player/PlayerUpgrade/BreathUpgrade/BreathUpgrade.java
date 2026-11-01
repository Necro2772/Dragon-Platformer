package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.PlayerUpgrade;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.ExplosiveFireball;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.ProjectileShootVisual;
import io.github.dragonplatformer.Entity.EffectManager;

public abstract class BreathUpgrade extends PlayerUpgrade {
    ParticleEffect cdEffect;
    public BreathUpgrade(DragonElement element, int rarity) {
        super(element, rarity);
    }

    public Vector2 getBreathStartPos(Player player) {
        return new Vector2(
            player.getBody().getPosition().x + player.getSpriteDirection() * 2,
            player.getBody().getPosition().y - 0.25f
        );
    }

    @Override
    public void act(float delta, Player player, EffectManager effectManager, AnimationManager animManager) {
        super.act(delta, player, effectManager, animManager);
        if (player.input.getProjectileCharge() < getCD()) {
            Vector2 pos = getBreathStartPos(player);
            //float angle = new Vector2(player.getTargetPos()).sub(player.getPosition()).angleDeg();
            if (cdEffect == null) {
                cdEffect = getCDParticle(effectManager);
                if (cdEffect == null) return;
                cdEffect.setPosition(pos.x, pos.y);
                cdEffect.start();
            }
            cdEffect.setPosition(pos.x, pos.y);
//            for (ParticleEmitter emitter : cdEffect.getEmitters()) {
//                emitter.getAngle().setHigh(angle);
//            }
        } else {
            if (cdEffect != null) {
                cdEffect.allowCompletion();
                cdEffect = null;
            }
        }
    }

    @Override
    public void use(Player player, EffectManager effectManager, AnimationManager animManager) {
        Vector2 pos = new Vector2(
            player.getBody().getPosition().x + player.getSpriteDirection() * 2,
            player.getBody().getPosition().y - 0.25f
        );
        float charge = player.input().getProjectileCharge();
        if (charge > getCD()) {
            useCharged(player, effectManager, animManager);
            player.applyWeightedImpulse(player.getPosition().sub(player.getTargetPos())
                .setLength(getRecoil(player)));
            new ProjectileShootVisual(pos.x - player.getSpriteDirection(), pos.y,
                player.getPosition().sub(player.getTargetPos()).angleDeg(),
                effectManager, animManager, player.getBody().getWorld());
            //player.stats().resetProjectileCD();
            player.input().resetProjectileCharge();
        } else {
            useUncharged(charge, player, effectManager, animManager);
        }
    }

    protected abstract void useCharged(Player player, EffectManager effectManager, AnimationManager animManager);

    protected abstract void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager);

    protected abstract float getRecoil(Player player);

    protected abstract float getCD();

    protected ParticleEffect getCDParticle(EffectManager effectManager) {
        return null;
    }
}
