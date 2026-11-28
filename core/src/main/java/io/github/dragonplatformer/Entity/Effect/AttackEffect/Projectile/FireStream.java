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

public class FireStream extends Projectile {
    int windCurrentContact = 0;

    public FireStream(float damage, float knockback, float health, float lifetime, Vector2 position, float radius,
                      Vector2 targetPos, EffectManager effectManager, AnimationManager animManager, World world) {
        super(damage, knockback, health, lifetime, position.x, position.y, radius * 2, radius * 2, effectManager.obtainFireball(),
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        setCollisionAsCircle(radius, new Vector2());
        setReflectOnStatic();
        setPassThroughEnemies();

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
}
