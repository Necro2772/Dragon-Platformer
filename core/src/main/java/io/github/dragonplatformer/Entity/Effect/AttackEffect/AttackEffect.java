package io.github.dragonplatformer.Entity.Effect.AttackEffect;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.Effect;
import io.github.dragonplatformer.Entity.Effect.EffectState;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class AttackEffect extends Effect {
    public final boolean isPlayer;
    private final float damage;
    private final float knockback;
    protected float lifetime;
    private final Vector2 positionOffset = new Vector2();
    private float hitCD = -1;
    private int hitGroup = -1;
    private float hitTimer = -1;
    private final Map<Fixture, Float> hitFixtures = new HashMap<>();
    private final ArrayList<Fixture> hitFixturesRemove = new ArrayList<>();
    private float hitStun = 0.1f;
    private boolean stunOnHit = true;
    public boolean friendlyFire = false;
    protected HitEffect hitEffect = () -> {};

    public AttackEffect(float x, float y, float damage, float knockback, float lifetime, float width, float height,
                        AnimationKey animKey, EffectManager effectManager, AnimationManager animManager, boolean isPlayer, World world) {
        super(x, y, width, height, animKey, effectManager, animManager, world);
        this.knockback = knockback;
        this.damage = damage;
        this.lifetime = lifetime;
        this.isPlayer = isPlayer;
    }

    public AttackEffect(float damage, float knockback, float lifetime, float width, float height,
                        AnimationKey animKey, EffectManager effectManager, AnimationManager animManager, Body body) {
        super(width, height, animKey, effectManager, animManager, body);
        this.knockback = knockback;
        this.damage = damage;
        this.lifetime = lifetime;
        this.isPlayer = body.getUserData() instanceof Player;
    }

    @Override
    public void init() {
        super.init();
    }

    public void setHitCD(float hitCD) {
        this.hitCD = hitCD;
    }

    public float getHitGroupCD() {
        return hitCD;
    }

    public void setHitGroup(int hitGroup) {
        this.hitGroup = hitGroup;
    }

    public int getHitGroup() {
        return hitGroup;
    }

    public void setHitEffect(HitEffect effect) {
        this.hitEffect = effect;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (enabled) {
            lifetime -= delta;
            if (lifetime <= 0) {
                onExpire();
                delayedDestroy();
            }
            for (int i = hitFixturesRemove.size() - 1; i >= 0; i--) {
                Fixture removeFixture = hitFixturesRemove.get(i);
                hitFixtures.remove(removeFixture);
                hitFixturesRemove.remove(removeFixture);
            }
            hitFixtures.forEach((fixture, timer) -> {
                if (timer >= 0 && timer - delta < 0) {
                    hit(fixture);
                }
            });
            hitFixtures.replaceAll((fixture, timer) -> timer - delta);
            if (hitTimer >= 0) {
                hitFixtures.replaceAll((fixture, timer) -> timer <= 0 ? hitTimer : timer);
            }
        }
    }

    public void onExpire() {
    }

    public void setPositionOffset(Vector2 posOffset) {
        positionOffset.set(posOffset);
    }

    public Vector2 getPositionOffset() {
        return new Vector2(positionOffset);
    }

    public void enableFriendlyFire() {
        friendlyFire = true;
    }

    public abstract boolean isHitboxFixture(Fixture entityFixture);

    @Override
    public Vector2 getPosition() {
        return super.getPosition().add(getPositionOffset().setAngleRad(getPositionOffset().angleRad() + getBody().getAngle()));
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        if (isHitboxFixture(entityFixture)) {
            hitFixtures.put(contactFixture, 0f);
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        if (isHitboxFixture(entityFixture)) {
            hitFixturesRemove.add(contactFixture);
        }
    }

    @Override
    protected void beginState() {
        super.beginState();
        if (this.state == EffectState.DESTROYED) {
            if (getBody().getUserData() == this) getBody().setActive(false);
        }
    }

    public boolean isSweetspot(Actor<?> hitActor) {
        return false;
    }

    public void sweetspotHitEffect() {

    }

    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getBody().getUserData() instanceof Actor) {
            Actor<?> actor = ((Actor<?>) contactFixture.getBody().getUserData());
            if (!actor.stats().getHitGroupInvul(getHitGroup())) {
                if (actor.getBody().getFixtureList().get(actor.getHitboxIndex()) == contactFixture) {
                    float damage = getDamage();
                    float hitstun = getHitStun();
                    boolean sweetspot = isSweetspot(actor);
                    if (sweetspot) {
                        damage = getSweetspotDamage();
                        hitstun = getSweetspotHitStun();
                    }
                    if (actor.damage(damage, getPosition(), getKnockback(), contactFixture, isStunOnHit())) {
                        ((Entity<?>) getBody().getUserData()).setHitStunTimer(hitstun);
                        actor.setHitStunTimer(hitstun);
                        actor.stats().addHitGroupInvul(getHitGroup(), getHitGroupCD());
                        if (sweetspot) sweetspotHitEffect();
                        hitEffect.hit();
                        return true;
                    } else return false;
                } else return false;
            }
        }
        hitEffect.hit();
        return true;
    }

    public float getDamage() {
        return damage;
    }

    public float getSweetspotDamage() {
        return damage;
    }

    public float getKnockback() {
        return knockback;
    }

    public void setHitTimer(float hitTimer) {
        this.hitTimer = hitTimer;
    }

    public float getHitStun() {
        return hitStun;
    }

    public float getSweetspotHitStun() {
        return hitStun * 1.5f;
    }

    public void setHitStun(float hitStun) {
        this.hitStun = hitStun;
    }

    @Override
    public AttackEffect setSpawnDelay(float spawnDelay) {
        super.setSpawnDelay(spawnDelay);
        return this;
    }

    public boolean isStunOnHit() {
        return stunOnHit;
    }

    public void setStunOnHit(boolean stunOnHit) {
        this.stunOnHit = stunOnHit;
    }

    public interface HitEffect {
        void hit();
    }
}
