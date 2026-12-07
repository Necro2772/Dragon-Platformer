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
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.ProjectileShootVisual;
import io.github.dragonplatformer.Entity.EffectManager;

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
            if (!isChargeFlap) {
                flapCharge(player, effectManager, animManager);
                isChargeFlap = true;
            }
        } else {
            if (isChargeFlap) {
                flapUse(player, effectManager, animManager);
                isChargeFlap = false;
            }
        }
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
        float maxCharge = 0.8f;
        charge = Math.min(charge, maxCharge) / maxCharge;
        chargeEffect.allowCompletion();

        Vector2 target = new Vector2(player.getTargetPos()).sub(player.getPosition());
        float radius = 2f;
        flaphit = false;

        new WindBlast(
            player.getPosition().add(new Vector2(radius + 1, 0).setAngleDeg(target.angleDeg())),
            player.getPosition(), 10 + charge * 4, radius,
            effectManager, animManager, player.getBody().getWorld()
        ).setHitEffect(() -> {
            if (flaphit) return;
            flaphit = true;
            player.input().setGlide(true);
            Vector2 dir = new Vector2(player.getTargetPos()).sub(player.getPosition()).nor();
            float angle = 180 - Math.min(360 - dir.angleDeg(), 180);
            float flapForce = 5f;
            float angleDif = dir.angleDeg(player.getBody().getLinearVelocity());
            //float windForce = flapForce;
            float scaledCharge = charge + 0.2f;

            if (angleDif < 90 || angleDif > 270) {
                Vector2 impulse = new Vector2(
                    (Math.abs(dir.x) * -player.getBody().getLinearVelocity().x) * 1.5f,
                    Math.abs(dir.y) * -player.getBody().getLinearVelocity().y
                );
                player.applyTimedImpulse(impulse, 0.1f);
            }

            player.applyTimedImpulse(
                -dir.x * flapForce,
                -dir.y * flapForce * 0.4f,
                0.1f
            );

            player.stats().setGlideCharge(1);
            player.input().setGlide(true);
            player.stats().setWindCharge(player.stats().getWindCharge() + 3f);

            new ProjectileShootVisual(
                player.getPosition().x, player.getPosition().y,
                angle, effectManager, animManager, player.getBody().getWorld()
            );
        });

        player.stats().resetEvadeCD();
        player.setState(PlayerState.FLAP);
    }

    public void flap(Player player, EffectManager effectManager, AnimationManager animManager) {
        // Windforce: [10, 30) based on current physics
        // charge: [0,1]
//        windForce /= 10;
        Vector2 dir = new Vector2(player.getTargetPos()).sub(player.getPosition()).nor();
        float angle = 180 - Math.min(360 - dir.angleDeg(), 180);
        float flapForce = 5f;
        float angleDif = dir.angleDeg(player.getBody().getLinearVelocity());
        //float windForce = flapForce;
        float scaledCharge = charge + 1f;

        if (angleDif < 90 || angleDif > 270) {
            Vector2 impulse = new Vector2(
                (Math.abs(dir.x) * -player.getBody().getLinearVelocity().x) * charge,
                Math.max(Math.abs(dir.y) * -player.getBody().getLinearVelocity().y, 0) * charge
            );
            player.applyTimedImpulse(impulse, 0.1f);
        }

        player.applyTimedImpulse(
            -dir.x * flapForce * scaledCharge,
            Math.max(-dir.y * flapForce, 0) * scaledCharge,
            0.1f
        );

        new ProjectileShootVisual(
            player.getPosition().x, player.getPosition().y,
            angle, effectManager, animManager, player.getBody().getWorld()
        );

//        Vector2 target = new Vector2(player.getTargetPos()).sub(player.getPosition());
//        if (target.angleDeg() < 90) {
//            target.setAngleDeg(Math.min(target.angleDeg(), 60));
//        } else {
//            target.setAngleDeg(Math.max(target.angleDeg(), 120));
//        }
//        float radius = 2f;
//        new WindBlast(
//            player.getPosition().add(new Vector2(radius + 1, 0).setAngleDeg(target.angleDeg())),
//            player.getPosition(), 100, radius,
//            effectManager, animManager, player.getBody().getWorld()
//        );

//        if (charge < 0.8f) { // wind blast
//            float radius = 2f;
//            new WindBlast(
//                player.getPosition().add(new Vector2(radius + 1, 0).setAngleDeg(target.angleDeg())),
//                player.getPosition(), 100, radius,
//                effectManager, animManager, player.getBody().getWorld()
//            );
//        } else {
//            if (
//                player.getState() == PlayerState.GLIDE
//                || player.getState() == PlayerState.GLIDE_DIVE_TRANSITION
//                || player.getState() == PlayerState.GLIDE_SOAR_TRANSITION
//                || player.getState() == PlayerState.SOAR
//                || player.getState() == PlayerState.SOAR_GLIDE_TRANSITION
//                || player.getState() == PlayerState.DIVE
//                || player.getState() == PlayerState.DIVE_GLIDE_TRANSITION
//            ) { // wind current
//                new WindBreathProjectile(
//                    0, 16, 60, 0.8f,
//                    8.0f, 1.0f,
//                    player.getPosition().add(new Vector2(target).setLength(1)),
//                    player.getPosition().add(target), effectManager, animManager, player.getBody().getWorld()
//                );
//            } else if (player.input().upMove) { // tornado
//                new Tornado(
//                    40f, 15f, player.getPosition(), 6f,
//                    effectManager, animManager, player.getBody().getWorld()
//                );
//            } else { // vortex
//                new WindAura(
//                    player.getPosition(), 4f, 4f, 40f,
//                    effectManager, animManager, player.getBody().getWorld()
//                );
//            }
//        }

    }

    @Override
    public void use(Player player, EffectManager effectManager, AnimationManager animManager) {
//        new WindCurrent(
//            player.getPosition(), 20f, 10f, 5f, 90f, effectManager, animManager, player.getBody().getWorld()
//        );
        player.stats().setGlideCharge(1f);
        player.stats().chargeSoar(1f);
        player.input().setGlide(true);
        player.stats().setWindCharge(player.stats().getWindCharge() + 5f);
        player.applyTimedImpulse(new Vector2(player.getTargetPos()).setLength(4f).add(0, 6f), 0.3f);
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
