package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.ParticleEmitter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Projectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.WindBreathProjectile;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;

import java.util.ArrayList;

public class WindCurrent extends StaticAttack {
    private final float windForce;
    private final ArrayList<ParticleEffect> effects = new ArrayList<>();
    private final ArrayList<Float> lifetimeArray = new ArrayList<>();
    private final Vector2 lastChainPos = new Vector2();
    private final float maxLifetime;

    public WindCurrent(Vector2 pos, float windforce, float lifetime, float size, float rotationDeg,
                       EffectManager effectManager, AnimationManager animManager, World world) {
        super(pos.x, pos.y, 0, 0, lifetime, size, size, AnimationKey.EFFECT_EMPTY, effectManager,
            animManager, true, world);
        this.windForce = windforce;
        setRotation(rotationDeg);
        enableFriendlyFire();
        if (lifetime > 0) {
            getEffect(getPosition(), rotationDeg);
            lastChainPos.set(pos);
            lifetimeArray.add(lifetime);
        }
        maxLifetime = lifetime;
        setHitTimer(0);
        init(size, size, new Vector2());
    }

    @Override
    public void act(float delta) {
        if (enabled) {
            lifetimeArray.replaceAll((Float lifetime) -> lifetime - delta);
            while (!lifetimeArray.isEmpty() && lifetimeArray.get(0) <= 0) {
                lifetimeArray.remove(0);
                effects.get(0).allowCompletion();
                effects.remove(0);
                getBody().destroyFixture(getHitboxFixtures().get(0));
                getHitboxFixtures().remove(0);
            }
        }
        super.act(delta);
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Projectile || contactFixture.getUserData() instanceof Actor) {
            if (contactFixture.getUserData() instanceof WindBreathProjectile) return false;
            Entity<?> e = (Entity<?>) contactFixture.getUserData();
            float windMult = 1;
            if (e instanceof Projectile) windMult = 2 / ((Projectile) e).mass;
            float perpendicularDst = Math.max(Math.min(
                e.getPosition().sub(getPosition()).dot(new Vector2(1, 0).setAngleDeg(getRotation() + 90)) / getHeight(),
                1), -1);
            float verticalMult = (float) Math.sin(Math.acos(perpendicularDst));
            if (perpendicularDst < 0) verticalMult *= -1;

            e.applyWeightedForce(
                new Vector2(windForce * windMult, 0).setAngleDeg(getRotation())
                    .add(new Vector2(0, verticalMult * windForce * 0.5f).setAngleDeg(getRotation() + 90))
            );
            if (contactFixture.getUserData() instanceof Player) {
                Player p = (Player) contactFixture.getUserData();
                p.stats().setGlideCharge(p.stats().glideChargeMax);
            }
        }
        return false;
    }

    public void addChain(Vector2 pos) {
        if (lifetime <= 0) return;
        Vector2 center = new Vector2(pos).add(lastChainPos).scl(0.5f);
        float rotation = new Vector2(pos).sub(lastChainPos).angleDeg();
        addHitboxFixture(
            lastChainPos.dst(pos), getHeight(), center, rotation
        );
        getEffect(center, rotation);
        lastChainPos.set(pos);
        lifetimeArray.add(maxLifetime);
        lifetime = maxLifetime;
    }

    public void getEffect(Vector2 position, float rotation) {
        ParticleEffect effect = effectManager.obtainWindCurrent();
        effect.setPosition(position.x, position.y);
        for (ParticleEmitter emitter : effect.getEmitters()) {
            if (emitter.getSpawnShape().getShape() == ParticleEmitter.SpawnShape.line) {
                Vector2 offsetVec = new Vector2(-2, -1);
                offsetVec.rotateDeg(rotation);
                emitter.getXOffsetValue().setLow(offsetVec.x);
                emitter.getYOffsetValue().setLow(offsetVec.y);
                Vector2 spawnVec = new Vector2(emitter.getSpawnWidth().getHighMin(), emitter.getSpawnHeight().getHighMin());
                spawnVec.setAngleDeg(rotation + 90);
                emitter.getSpawnWidth().setHigh(spawnVec.x);
                emitter.getSpawnHeight().setHigh(spawnVec.y);
                emitter.getAngle().setHigh(rotation + 180);
            }
        }
        effect.reset();
        effect.start();
        effects.add(effect);
    }
}
