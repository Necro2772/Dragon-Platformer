package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.PlayerUpgrade;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.ProjectileShootVisual;
import io.github.dragonplatformer.Entity.EffectManager;

public abstract class BreathUpgrade extends PlayerUpgrade {
    ParticleEffect cdEffect;
    float autoFireCD = 0f;
    public float currentAutoFireCD = 0f;

    public BreathUpgrade() {
        super();
    }
    public BreathUpgrade(DragonElement element, int rarity) {
        super(element, rarity);
    }

    public Vector2 getBreathStartPos(Player player) {
        return new Vector2(
            player.getBody().getPosition().x + player.getSpriteDirection(),
            player.getBody().getPosition().y - 0.25f
        );
    }

    @Override
    public void act(float delta, Player player, EffectManager effectManager, AnimationManager animManager) {
        super.act(delta, player, effectManager, animManager);
        Vector2 pos = getBreathStartPos(player);
        currentAutoFireCD -= delta;
        if (cdEffect != null) {
            cdEffect.setPosition(pos.x, pos.y);
            if (player.input.getProjectileCharge() >= getChargeCost()) {
                cdEffect.allowCompletion();
            }
        }
    }

    @Override
    public void use(Player player, EffectManager effectManager, AnimationManager animManager) {
        Vector2 pos = getBreathStartPos(player);
        float charge = player.input().getProjectileCharge();
        if (charge >= getChargeCost()) {
            player.input().useProjectileCharge(getChargeCost());
            if (autoFireCD == 0 || player.input.getProjectileCharge() < getChargeCost()) {
                player.input().setUseProjectile(false);
                player.input().setUseProjectile2(false);
            }
            currentAutoFireCD = autoFireCD;
            useCharged(player, effectManager, animManager);
//            if (cdEffect != null) cdEffect.allowCompletion();
//            cdEffect = getCDParticle(effectManager);
//            cdEffect.setPosition(pos.x, pos.y);
//            cdEffect.start();

            player.applyWeightedImpulse(player.getPosition().sub(player.getTargetPos())
                .setLength(getRecoil(player)));
            if (getRecoil(player) > 1f) {
                new ProjectileShootVisual(pos.x - player.getSpriteDirection(), pos.y,
                    player.getPosition().sub(player.getTargetPos()).angleDeg(),
                    effectManager, animManager, player.getBody().getWorld());
            }
            //player.stats().resetProjectileCD();
        } else {
            useUncharged(charge, player, effectManager, animManager);
        }
    }

    protected ParticleEffect getCDParticle(EffectManager effectManager) {
        return effectManager.obtainPlayerSmoke();
    }

    protected float getRecoil(Player player) {
        return player.stats().fireballLargeRecoil;
    }

    protected abstract void useCharged(Player player, EffectManager effectManager, AnimationManager animManager);

    protected abstract void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager);

    protected abstract float getChargeCost();
}
