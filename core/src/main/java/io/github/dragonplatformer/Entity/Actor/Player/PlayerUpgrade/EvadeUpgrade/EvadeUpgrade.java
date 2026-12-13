package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.EvadeUpgrade;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerState;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.PlayerUpgrade;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WindAura;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WindBlast;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WindCurrent;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WingFlap;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.ProjectileShootVisual;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Utils.Utils;

public abstract class EvadeUpgrade extends PlayerUpgrade {
    private WindAura windAura;
    private ParticleEffect chargeEffect;
    private float charge;
    private boolean isChargeFlap = false;
    private boolean flaphit = false;
    public EvadeUpgrade(DragonElement element, int rarity) {
        super(element, rarity);
    }

    @Override
    public void act(float delta, Player player, EffectManager effectManager, AnimationManager animManager) {
        charge += delta;
        if (player.input.flap) {
            flapUse(player, effectManager, animManager);
            charge = 0;
            player.input.setFlap(false);
            if (!isChargeFlap) {
//                flapCharge(player, effectManager, animManager);
                isChargeFlap = true;
            }
        }
//        else {
//            if (isChargeFlap) {
//                flapUse(player, effectManager, animManager);
//                isChargeFlap = false;
//            }
//        }
        if (chargeEffect != null && !chargeEffect.isComplete()) {
            chargeEffect.setPosition(player.getPosition().x, player.getPosition().y);
        }
        super.act(delta, player, effectManager, animManager);
    }

    public void flapCharge(Player player, EffectManager effectManager, AnimationManager animManager) {
        //new WindAura(10, new Vector2(), effectManager, animManager, player.getBody());
        player.stats().setEvading(true);
        charge = 0;
        chargeEffect = effectManager.obtainGlideCharge();
        chargeEffect.reset();
        chargeEffect.start();
    }

    public void flapUse(Player player, EffectManager effectManager, AnimationManager animManager) {
        player.stats().setEvading(false);
        float maxCharge = 1.0f;
        charge = Math.min(charge, maxCharge) / maxCharge;
        if (chargeEffect != null) chargeEffect.allowCompletion();

        Vector2 target = new Vector2(player.getTargetPos()).sub(player.getPosition());
//        if (charge < 1) {
            float radius = 1.5f + charge;
            flaphit = false;

            if (charge > 0.3f) {
                new WingFlap(
                    new Vector2(radius + 1, 0).setAngleDeg(target.angleDeg()),
                    8 + charge * 6, radius,
                    effectManager, animManager, player.getBody()
                );
//                .setHitEffect(() -> {
//                    if (flaphit) return;
//                    flaphit = true;
//                });
            }
            flap(player, effectManager, animManager);
//        } else {
//            new WindBlast(
//                player.getPosition().add(new Vector2(2, 0).setAngleDeg(target.angleDeg())),
//                player.getPosition(), 16, 2,
//                effectManager, animManager, player.getBody().getWorld()
//            );
//            flap(player, effectManager, animManager);
//        }

        player.stats().resetEvadeCD();
        player.setState(PlayerState.FLAP);
    }

    public void flap(Player player, EffectManager effectManager, AnimationManager animManager) {
        player.input().setGlide(true);
        Vector2 dir = new Vector2(player.getTargetPos()).sub(player.getPosition()).nor();
        float angle = 180 - Math.min(360 - dir.angleDeg(), 180);
        float angleDif = dir.angleDeg(player.getBody().getLinearVelocity());
        //float windForce = flapForce;
        float scaledCharge = Math.max(charge - 0.5f, 0) * 2;
        float flapForce = 10f * scaledCharge;

        if (angleDif < 90 || angleDif > 270) {
            Vector2 impulse = new Vector2(
                (Math.abs(dir.x) * -player.getBody().getLinearVelocity().x) * 1.5f,
                Math.abs(dir.y) * -player.getBody().getLinearVelocity().y
            ).scl(scaledCharge);
            player.applyTimedImpulse(impulse, 0.1f);
        }

        player.applyTimedImpulse(
            -dir.x * flapForce,
            -dir.y * flapForce * 0.8f,
            0.1f
        );

        if (charge > 0.75f) {
            player.stats().setGlideCharge(1);
            player.input().setGlide(true);
            player.stats().setWindCharge(player.stats().getWindCharge() + 2f);

            new ProjectileShootVisual(
                player.getPosition().x, player.getPosition().y,
                angle, effectManager, animManager, player.getBody().getWorld()
            );
        }

    }

    @Override
    public void use(Player player, EffectManager effectManager, AnimationManager animManager) {
//        new WindCurrent(
//            player.getPosition(), 20f, 10f, 5f, 90f, effectManager, animManager, player.getBody().getWorld()
//        );
        ParticleEffect effect = effectManager.obtainProjectileShoot();
        effect.setPosition(player.getPosition().x, player.getPosition().y);
        Utils.rotateParticleEffect(effect, player.getBody().getLinearVelocity().angleDeg(), 1);
        effect.reset();
        effect.start();
        player.stats().setGlideCharge(1f);
        player.stats().chargeSoar(0.3f);
        player.input().setGlide(true);
        player.stats().setWindCharge(player.stats().getWindCharge() + 4f);
        player.applyTimedImpulse(new Vector2(player.getTargetPos()).setLength(4f), 0.3f);
//        switch (player.getState()) {
//            case EVADE_HORIZONTAL:
//                new ProjectileShootVisual(player.getPosition().x, player.getPosition().y, effectManager, animManager, player.getBody().getWorld());
//                int dir = player.input().getInputDirection();
//                if (dir == 0) dir = player.getSpriteDirection();
//                player.applyTimedImpulse(player.stats().evadeImpulse * dir, 0, 0.1f);
//                player.input().setGlide(true);
//                player.stats().chargeGlide(0.5f);
//                player.stats().chargeSoar(0.5f);
//                break;
//            case EVADE_UP:
//                new ProjectileShootVisual(player.getPosition().x, player.getPosition().y, effectManager, animManager, player.getBody().getWorld());
//                player.applyTimedImpulse(0, player.stats().evadeImpulse, 0.1f);
//                player.input().setGlide(true);
//                player.stats().chargeGlide(0.5f);
//                player.stats().chargeSoar(0.5f);
//                break;
//            case EVADE_DOWN:
//                new ProjectileShootVisual(player.getPosition().x, player.getPosition().y, effectManager, animManager, player.getBody().getWorld());
//                player.applyTimedImpulse(0, -player.stats().evadeImpulse, 0.1f);
//                player.input().setGlide(true);
//                player.stats().chargeGlide(0.5f);
//                player.stats().chargeSoar(0.5f);
//                break;
//        }
    }
}
