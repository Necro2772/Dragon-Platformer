package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WindCurrent;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class FireBreathProjectile extends Projectile {
    float explosionDamage;
    float explosionKnockback;
    int windCurrentContact = 0;

    public FireBreathProjectile(float damage, float knockback, float health, float lifetime, Vector2 position, float radius,
                                Vector2 targetPos, EffectManager effectManager, AnimationManager animationManager, World world) {
        super(damage, knockback, health, lifetime, position.x, position.y, radius, effectManager.obtainFirespread(),
            AnimationKey.EFFECT_EMPTY, effectManager, animationManager, true, world);
//        this.explosionDamage = damage;
//        this.explosionKnockback = knockback;
        setTargetPos(new Vector2(targetPos));
        setAutoMove(true);
        setMovementType(MovementType.LINE);
        setSpeed(30);
        setAcceleration(10);
        setMass(0.4f);
        init();
    }

    @Override
    public void act(float delta) {
        if (windCurrentContact > 0) lifetime += delta * 0.6f;
        super.act(delta);
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        super.beginContact(entityFixture, contactFixture);
        if (contactFixture.getUserData() instanceof WindCurrent
            || contactFixture.getUserData() instanceof Tornado) {
            windCurrentContact++;
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        super.endContact(entityFixture, contactFixture);
        if (contactFixture.getUserData() instanceof WindCurrent
            || contactFixture.getUserData() instanceof Tornado) {
            windCurrentContact--;
        }
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        boolean result = super.hit(contactFixture);
        if (result) {
            ParticleEffect destroyEffect = effectManager.obtainFireballHit();
            destroyEffect.setPosition(getPosition().x, getPosition().y);
            destroyEffect.start();
        }
        return result;
    }

    //    @Override
//    public boolean hit(Fixture contactFixture) {
//        new FireballExplosion(getBody().getPosition(), explosionDamage, explosionKnockback,
//            new Vector2(0, 0), effectManager, animManager, getIsPlayer(), getBody().getWorld());
//        return super.hit(contactFixture);
//    }
}
